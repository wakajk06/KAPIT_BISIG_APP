import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves created accounts so login only works for a real account.
 */
public final class AccountStore {

    private static final File FILE = new File(System.getProperty("user.dir"), "accounts.txt");
    private static final List<Account> accounts = new ArrayList<>();

    public static final class Account {
        public final String fullName;
        public final String username;
        public final String email;
        public final String mobile;
        public final String password;
        public final String street;
        public final String barangay;
        public final String city;

        public Account(String fullName, String username, String email, String mobile,
                       String password, String street, String barangay, String city) {
            this.fullName = fullName;
            this.username = username;
            this.email = email;
            this.mobile = mobile;
            this.password = password;
            this.street = street;
            this.barangay = barangay;
            this.city = city;
        }
    }

    static {
        load();
    }

    private AccountStore() {
    }

    public static synchronized boolean usernameExists(String username) {
        String name = username.trim();
        for (Account account : accounts) {
            if (account.username.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized Account login(String username, String password) {
        String name = username.trim();
        for (Account account : accounts) {
            if (account.username.equalsIgnoreCase(name) && account.password.equals(password)) {
                return account;
            }
        }
        return null;
    }

    public static synchronized void add(Account account) {
        accounts.add(account);
        save();
    }

    private static void load() {
        if (!FILE.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\u001F", -1);
                if (parts.length < 8) {
                    continue;
                }
                accounts.add(new Account(parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6], parts[7]));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static void save() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE))) {
            for (Account account : accounts) {
                writer.write(String.join("\u001F",
                        account.fullName, account.username, account.email, account.mobile,
                        account.password, account.street, account.barangay, account.city));
                writer.newLine();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
