import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Local file-backed storage for community incident reports. */
public final class ReportStore {

    private static final File FILE = new File(System.getProperty("user.dir"), "reports.txt");
    private static final List<Report> reports = new ArrayList<>();

    public static final class Report {
        public String reference;
        public String username;
        public String reporterName;
        public String category;
        public String location;
        public String incidentWhen;
        public String description;
        public String evidence;
        public String status;
        public String remarks;
        public String submittedAt;
    }

    static {
        load();
        if (reports.isEmpty()) {
            seedSamples();
        }
    }

    private ReportStore() {
    }

    public static synchronized void submit(Report report) {
        report.reference = nextId();
        report.status = "Submitted";
        report.remarks = "";
        report.submittedAt = LegalAidStore.now();
        reports.add(report);
        save();
    }

    public static synchronized void updateStatus(Report report, String status, String remarks) {
        if (report == null) {
            return;
        }
        report.status = status;
        if (remarks != null && !remarks.isBlank()) {
            report.remarks = remarks.trim();
        }
        save();
    }

    public static synchronized void deleteReport(Report report) {
        if (report == null) {
            return;
        }
        reports.remove(report);
        save();
    }

    public static synchronized List<Report> allReports() {
        return new ArrayList<>(reports);
    }

    public static synchronized List<Report> reportsFor(String username) {
        List<Report> list = new ArrayList<>();
        if (username == null) {
            return list;
        }
        for (Report r : reports) {
            if (username.equalsIgnoreCase(r.username)) {
                list.add(r);
            }
        }
        return list;
    }

    public static synchronized int countStatus(String status) {
        int count = 0;
        for (Report r : reports) {
            if (status.equals(r.status)) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int pendingCount() {
        int count = 0;
        for (Report r : reports) {
            if ("Submitted".equals(r.status) || "Under Review".equals(r.status)) {
                count++;
            }
        }
        return count;
    }

    private static String nextId() {
        int max = 1000;
        for (Report r : reports) {
            if (r.reference != null && r.reference.startsWith("RP-")) {
                try {
                    max = Math.max(max, Integer.parseInt(r.reference.substring(3)));
                } catch (NumberFormatException ignored) {
                    // skip malformed id
                }
            }
        }
        return "RP-" + (max + 1);
    }

    private static void seedSamples() {
        addSeed("RP-1001", "demo", "Juan Dela Cruz", "Public Disturbance", "Brgy. San Jose",
                "2026-11-28 22:30", "Loud karaoke past curfew near the basketball court.",
                "Under Review", "Barangay tanod assigned to check the area.", "2026-11-29 08:15");
        addSeed("RP-1002", "demo", "Anonymous", "Traffic / Accident", "Rizal Ave. cor. Mabini St.",
                "2026-11-30 14:10", "Broken streetlight causing traffic slowdown at night.",
                "Action Taken", "Reported to city engineering for lamp replacement.", "2026-11-30 15:00");
        addSeed("RP-1003", "demo", "Maria Santos", "Neighborhood Dispute", "Brgy. Poblacion",
                "2026-12-01 09:00", "Blocked drainage canal between two residential lots.",
                "Resolved", "Settled amicably through barangay mediation.", "2026-12-01 10:20");
        save();
    }

    private static void addSeed(String ref, String user, String name, String cat, String loc,
            String when, String desc, String status, String remarks, String submittedAt) {
        Report r = new Report();
        r.reference = ref;
        r.username = user;
        r.reporterName = name;
        r.category = cat;
        r.location = loc;
        r.incidentWhen = when;
        r.description = desc;
        r.evidence = "";
        r.status = status;
        r.remarks = remarks;
        r.submittedAt = submittedAt;
        reports.add(r);
    }

    private static void load() {
        if (!FILE.exists()) {
            return;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\u001F", -1);
                if (p.length < 11) {
                    continue;
                }
                Report r = new Report();
                r.reference = p[0];
                r.username = p[1];
                r.reporterName = p[2];
                r.category = p[3];
                r.location = p[4];
                r.incidentWhen = p[5];
                r.description = p[6];
                r.evidence = p[7];
                r.status = p[8];
                r.remarks = p[9];
                r.submittedAt = p[10];
                reports.add(r);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static void save() {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(FILE))) {
            for (Report r : reports) {
                out.write(join(r.reference, r.username, r.reporterName, r.category, r.location,
                        r.incidentWhen, r.description, r.evidence, r.status, r.remarks, r.submittedAt));
                out.newLine();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static String join(String... values) {
        String[] clean = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            clean[i] = values[i] == null ? ""
                    : values[i].replace('\u001F', ' ').replace('\n', ' ').replace('\r', ' ').trim();
        }
        return String.join("\u001F", clean);
    }
}
