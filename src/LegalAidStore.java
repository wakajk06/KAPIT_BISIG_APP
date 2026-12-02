import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Legal aid records, stored the same way as accounts.txt.
 * This project has no SQL database, so each list is its own file.
 */
public final class LegalAidStore {

    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "kapitbisig";

    private static final File DIR = new File(System.getProperty("user.dir"));
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final List<Application> applications = new ArrayList<>();
    private static final List<Provider> providers = new ArrayList<>();
    private static final List<Consultation> consultations = new ArrayList<>();
    private static final List<Notice> notices = new ArrayList<>();

    public static final class Application {
        public String reference;
        public String username;
        public String fullName;
        public String age;
        public String gender;
        public String address;
        public String contact;
        public String employment;
        public String income;
        public String household;
        public String dependents;
        public String concern;
        public String description;
        public String documents;
        public String status;
        public String remarks;
        public String provider;
        public String submittedAt;
    }

    public static final class Provider {
        public String id;
        public String name;
        public String specialization;
        public String contact;
        public String availability;
        public String status;
    }

    public static final class Consultation {
        public String id;
        public String reference;
        public String username;
        public String date;
        public String time;
        public String mode;
        public String provider;
        public String status;
    }

    public static final class Notice {
        public String id;
        public String username;
        public String reference;
        public String message;
        public String time;
    }

    static {
        load(new File(DIR, "legal_aid_applications.txt"), applications, LegalAidStore::readApp);
        load(new File(DIR, "legal_aid_providers.txt"), providers, LegalAidStore::readProvider);
        load(new File(DIR, "legal_aid_consultations.txt"), consultations, LegalAidStore::readConsult);
        load(new File(DIR, "legal_aid_notifications.txt"), notices, LegalAidStore::readNotice);
        if (providers.isEmpty()) {
            seedProviders();
        }
    }

    private LegalAidStore() {
    }

    public static boolean isAdmin(String user, String password) {
        return ADMIN_USER.equals(user == null ? "" : user.trim())
                && ADMIN_PASS.equals(password == null ? "" : password);
    }

    public static String now() {
        return LocalDateTime.now().format(WHEN);
    }

    public static synchronized void submit(Application app) {
        app.reference = nextId("LA-", applications, a -> a.reference);
        app.status = "Submitted";
        app.remarks = "";
        app.provider = "";
        app.submittedAt = now();
        applications.add(app);
        notify(app.username, app.reference, "Your legal aid application was submitted. Reference " + app.reference + ".");
        saveApps();
    }

    public static synchronized void setStatus(Application app, String status, String remarks, String notice) {
        app.status = status;
        if (remarks != null && !remarks.isBlank()) {
            app.remarks = remarks.trim();
        }
        if ("Declined".equals(status)) {
            for (Consultation item : consultations) {
                if (app.reference.equals(item.reference) && !"Cancelled".equals(item.status)) {
                    item.status = "Declined";
                }
            }
            saveConsults();
        }
        notify(app.username, app.reference, notice);
        saveApps();
    }

    public static synchronized void assignProvider(Application app, String providerName) {
        app.provider = providerName;
        if (!"Consultation Scheduled".equals(app.status)) {
            app.status = "Lawyer Assigned";
        }
        for (Consultation item : consultations) {
            if (app.reference.equals(item.reference) && !"Cancelled".equals(item.status)) {
                item.provider = providerName;
            }
        }
        saveConsults();
        notify(app.username, app.reference, "A sample legal aid provider was assigned: " + providerName + ".");
        saveApps();
    }

    public static synchronized Application findApp(String reference) {
        for (Application app : applications) {
            if (app.reference.equals(reference)) {
                return app;
            }
        }
        return null;
    }

    public static synchronized List<Application> allApps() {
        return new ArrayList<>(applications);
    }

    public static synchronized List<Application> appsFor(String username) {
        List<Application> list = new ArrayList<>();
        for (Application app : applications) {
            if (app.username.equalsIgnoreCase(username)) {
                list.add(app);
            }
        }
        return list;
    }

    public static synchronized Application openApp(String username) {
        Application found = null;
        for (Application app : applications) {
            if (app.username.equalsIgnoreCase(username) && !"Completed".equals(app.status) && !"Declined".equals(app.status)) {
                found = app;
            }
        }
        return found;
    }

    public static synchronized boolean canConsult(Application app) {
        return app != null && ("Approved".equals(app.status) || "Lawyer Assigned".equals(app.status)
                || "Consultation Scheduled".equals(app.status));
    }

    public static synchronized Consultation requestConsult(Application app, String date, String time, String mode) {
        Consultation item = new Consultation();
        item.id = nextId("CN-", consultations, c -> c.id);
        item.reference = app.reference;
        item.username = app.username;
        item.date = date;
        item.time = time;
        item.mode = mode;
        item.provider = app.provider == null ? "" : app.provider;
        item.status = "Requested";
        consultations.add(item);
        notify(app.username, app.reference, "Consultation request sent for " + date + " " + time + " (" + mode + ").");
        saveConsults();
        return item;
    }

    public static synchronized void updateConsult(Consultation item, String status, String date, String time, String provider) {
        item.status = status;
        if (date != null && !date.isBlank()) {
            item.date = date.trim();
        }
        if (time != null && !time.isBlank()) {
            item.time = time.trim();
        }
        if (provider != null && !provider.isBlank()) {
            item.provider = provider.trim();
        }
        Application app = findApp(item.reference);
        if (app != null) {
            if ("Confirmed".equals(status) || "Rescheduled".equals(status)) {
                app.status = "Consultation Scheduled";
                if (item.provider != null && !item.provider.isBlank()) {
                    app.provider = item.provider;
                }
                saveApps();
            }
            String action = "Confirmed".equals(status) ? "confirmed" : "Rescheduled".equals(status) ? "rescheduled" : "cancelled";
            notify(app.username, app.reference, "Your consultation was " + action + ": " + item.date + " " + item.time + " (" + item.mode + ").");
        }
        saveConsults();
    }

    public static synchronized List<Consultation> allConsults() {
        return new ArrayList<>(consultations);
    }

    public static synchronized List<Consultation> consultsFor(String username) {
        List<Consultation> list = new ArrayList<>();
        for (Consultation item : consultations) {
            if (item.username.equalsIgnoreCase(username)) {
                list.add(item);
            }
        }
        return list;
    }

    public static synchronized void saveProvider(Provider provider, boolean isNew) {
        if (isNew) {
            provider.id = nextId("PR-", providers, p -> p.id);
            providers.add(provider);
        }
        saveProviders();
    }

    public static synchronized void deleteProvider(Provider provider) {
        providers.remove(provider);
        saveProviders();
    }

    public static synchronized void deleteApplication(Application app) {
        if (app == null) {
            return;
        }
        applications.remove(app);
        saveApps();
        if (consultations.removeIf(item -> app.reference.equals(item.reference))) {
            saveConsults();
        }
        if (notices.removeIf(notice -> app.reference.equals(notice.reference))) {
            saveNotices();
        }
    }

    public static synchronized List<Provider> allProviders() {
        return new ArrayList<>(providers);
    }

    public static synchronized List<Notice> noticesFor(String username) {
        List<Notice> list = new ArrayList<>();
        for (Notice notice : notices) {
            if (notice.username.equalsIgnoreCase(username)) {
                list.add(notice);
            }
        }
        return list;
    }

    public static synchronized int countStatus(String status) {
        int count = 0;
        for (Application app : applications) {
            if (status.equals(app.status)) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int pendingCount() {
        int count = 0;
        for (Application app : applications) {
            if ("Submitted".equals(app.status) || "Under Review".equals(app.status)
                    || "Additional Documents Required".equals(app.status)) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int approvedCount() {
        int count = 0;
        for (Application app : applications) {
            if ("Approved".equals(app.status) || "Lawyer Assigned".equals(app.status)
                    || "Consultation Scheduled".equals(app.status) || "Completed".equals(app.status)) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int scheduledCount() {
        int count = 0;
        for (Consultation item : consultations) {
            if ("Confirmed".equals(item.status) || "Rescheduled".equals(item.status) || "Requested".equals(item.status)) {
                count++;
            }
        }
        return count;
    }

    private static void notify(String username, String reference, String message) {
        Notice notice = new Notice();
        notice.id = nextId("NT-", notices, n -> n.id);
        notice.username = username;
        notice.reference = reference;
        notice.message = message;
        notice.time = now();
        notices.add(notice);
        saveNotices();
    }

    private static void seedProviders() {
        addSeed("Atty. Ana Reyes", "Family Law", "09170001001", "Mon-Fri 9:00-4:00", "Available");
        addSeed("Atty. Luis Cruz", "Labor and Employment", "09170001002", "Tue-Sat 10:00-5:00", "Available");
        addSeed("Atty. Maya Santos", "Property and Land", "09170001003", "Mon-Thu 8:00-3:00", "Available");
        addSeed("Atty. Paolo Diaz", "Criminal and Civil", "09170001004", "Wed-Fri 1:00-6:00", "Unavailable");
        saveProviders();
    }

    private static void addSeed(String name, String spec, String contact, String availability, String status) {
        Provider provider = new Provider();
        provider.id = nextId("PR-", providers, p -> p.id);
        provider.name = name;
        provider.specialization = spec;
        provider.contact = contact;
        provider.availability = availability;
        provider.status = status;
        providers.add(provider);
    }

    private interface Reader<T> {
        T read(String[] parts);
    }

    private interface IdOf<T> {
        String id(T item);
    }

    private static <T> String nextId(String prefix, List<T> list, IdOf<T> idOf) {
        int max = 1000;
        for (T item : list) {
            String id = idOf.id(item);
            if (id != null && id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // skip a damaged id
                }
            }
        }
        return prefix + (max + 1);
    }

    private static <T> void load(File file, List<T> target, Reader<T> reader) {
        if (!file.exists()) {
            return;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                T item = reader.read(line.split("\u001F", -1));
                if (item != null) {
                    target.add(item);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static Application readApp(String[] p) {
        if (p.length < 18) {
            return null;
        }
        Application app = new Application();
        app.reference = p[0];
        app.username = p[1];
        app.fullName = p[2];
        app.age = p[3];
        app.gender = p[4];
        app.address = p[5];
        app.contact = p[6];
        app.employment = p[7];
        app.income = p[8];
        app.household = p[9];
        app.dependents = p[10];
        app.concern = p[11];
        app.description = p[12];
        app.documents = p[13];
        app.status = p[14];
        app.remarks = p[15];
        app.provider = p[16];
        app.submittedAt = p[17];
        return app;
    }

    private static Provider readProvider(String[] p) {
        if (p.length < 6) {
            return null;
        }
        Provider provider = new Provider();
        provider.id = p[0];
        provider.name = p[1];
        provider.specialization = p[2];
        provider.contact = p[3];
        provider.availability = p[4];
        provider.status = p[5];
        return provider;
    }

    private static Consultation readConsult(String[] p) {
        if (p.length < 8) {
            return null;
        }
        Consultation item = new Consultation();
        item.id = p[0];
        item.reference = p[1];
        item.username = p[2];
        item.date = p[3];
        item.time = p[4];
        item.mode = p[5];
        item.provider = p[6];
        item.status = p[7];
        return item;
    }

    private static Notice readNotice(String[] p) {
        if (p.length < 5) {
            return null;
        }
        Notice notice = new Notice();
        notice.id = p[0];
        notice.username = p[1];
        notice.reference = p[2];
        notice.message = p[3];
        notice.time = p[4];
        return notice;
    }

    private static void saveApps() {
        save(new File(DIR, "legal_aid_applications.txt"), applications, app -> join(
                app.reference, app.username, app.fullName, app.age, app.gender, app.address, app.contact,
                app.employment, app.income, app.household, app.dependents, app.concern, app.description,
                app.documents, app.status, app.remarks, app.provider, app.submittedAt));
    }

    private static void saveProviders() {
        save(new File(DIR, "legal_aid_providers.txt"), providers, p -> join(
                p.id, p.name, p.specialization, p.contact, p.availability, p.status));
    }

    private static void saveConsults() {
        save(new File(DIR, "legal_aid_consultations.txt"), consultations, c -> join(
                c.id, c.reference, c.username, c.date, c.time, c.mode, c.provider, c.status));
    }

    private static void saveNotices() {
        save(new File(DIR, "legal_aid_notifications.txt"), notices, n -> join(
                n.id, n.username, n.reference, n.message, n.time));
    }

    private interface Line<T> {
        String line(T item);
    }

    private static <T> void save(File file, List<T> items, Line<T> line) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            for (T item : items) {
                out.write(line.line(item));
                out.newLine();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static String join(String... values) {
        String[] clean = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            clean[i] = values[i] == null ? "" : values[i].replace('\u001F', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        }
        return String.join("\u001F", clean);
    }
}
