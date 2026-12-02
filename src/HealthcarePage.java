import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Hospitals in the city saved on the user's account.
 * Same barangay is listed first.
 */
public class HealthcarePage extends JFrame {

    private static final Color DARK_NAVY = new Color(26, 35, 80);
    private static final Color CREAM_BG = new Color(237, 234, 225);
    private static final Color FIELD_FG = new Color(30, 30, 50);

    private static final String[][] HOSPITALS = {
            { "Dampol Health Center", "Dampol", "Plaridel" },
            { "Plaridel District Hospital", "Banga 1st", "Plaridel" },
            { "Tabang Community Clinic", "Tabang", "Plaridel" },
            { "Bulacan Medical Center", "Mojon", "Malolos" },
            { "Malolos Community Clinic", "Mapagmahaltocuh", "Malolos" },
            { "Sacred Heart Hospital", "Sto. Rosario", "Malolos" },
            { "Meycauayan District Hospital", "Calvario", "Meycauayan" },
            { "Bancal Rural Health Unit", "Bancal", "Meycauayan" },
            { "San Jose del Monte General Hospital", "Tungkong Mangga", "San Jose del Monte" },
            { "Sapang Palay Community Hospital", "Sapang Palay", "San Jose del Monte" },
            { "Muzon Health Center", "Muzon", "San Jose del Monte" },
            { "Angat Rural Health Unit", "San Roque", "Angat" },
            { "Santa Cruz Community Clinic", "Santa Cruz", "Angat" },
            { "Balagtas Rural Health Unit", "Wawa", "Balagtas" },
            { "Borol Community Clinic", "Borol 1st", "Balagtas" },
            { "Baliuag District Hospital", "Sabang", "Baliuag" },
            { "Baliuag Rural Health Unit", "Poblacion", "Baliuag" },
            { "Bocaue Rural Health Unit", "Binang 1st", "Bocaue" },
            { "Lolomboy Community Clinic", "Lolomboy", "Bocaue" },
            { "Bulakan Rural Health Unit", "San Jose", "Bulakan" },
            { "Matungao Health Center", "Matungao", "Bulakan" },
            { "Bustos Rural Health Unit", "Poblacion", "Bustos" },
            { "Bonga Mayor Community Clinic", "Bonga Mayor", "Bustos" },
            { "Calumpit District Hospital", "Balungao", "Calumpit" },
            { "Calumpit Rural Health Unit", "Poblacion", "Calumpit" },
            { "DRT Rural Health Unit", "Pulong Sampaloc", "Dona Remedios Trinidad" },
            { "Sapang Bulak Health Center", "Sapang Bulak", "Dona Remedios Trinidad" },
            { "Guiguinto Rural Health Unit", "Tabe", "Guiguinto" },
            { "Malis Community Clinic", "Malis", "Guiguinto" },
            { "Hagonoy Rural Health Unit", "San Sebastian", "Hagonoy" },
            { "Santo Nino Community Clinic", "Santo Nino", "Hagonoy" },
            { "Marilao Rural Health Unit", "Prenza I", "Marilao" },
            { "Lias Community Clinic", "Lias", "Marilao" },
            { "Norzagaray Rural Health Unit", "Poblacion", "Norzagaray" },
            { "Tigbe Health Center", "Tigbe", "Norzagaray" },
            { "Obando Rural Health Unit", "Paco", "Obando" },
            { "Pag-asa Community Clinic", "Pag-asa", "Obando" },
            { "Pandi Rural Health Unit", "Poblacion", "Pandi" },
            { "Bagong Barrio Health Center", "Bagong Barrio", "Pandi" },
            { "Paombong Rural Health Unit", "Santo Rosario", "Paombong" },
            { "San Roque Community Clinic", "San Roque", "Paombong" },
            { "Pulilan Rural Health Unit", "Poblacion", "Pulilan" },
            { "Longos Community Clinic", "Longos", "Pulilan" },
            { "San Ildefonso Rural Health Unit", "Poblacion", "San Ildefonso" },
            { "Anyatam Health Center", "Anyatam", "San Ildefonso" },
            { "San Miguel District Hospital", "San Jose", "San Miguel" },
            { "Sibul Community Clinic", "Sibul", "San Miguel" },
            { "San Rafael Rural Health Unit", "Cruz na Daan", "San Rafael" },
            { "San Roque Health Center", "San Roque", "San Rafael" },
            { "Santa Maria Rural Health Unit", "Poblacion", "Santa Maria" },
            { "Pulong Buhangin Community Hospital", "Pulong Buhangin", "Santa Maria" },
            { "Bagbaguin Health Center", "Bagbaguin", "Santa Maria" }
    };

    private final String street;
    private final String barangay;
    private final String city;

    public HealthcarePage(String street, String barangay, String city) {
        this.street = street == null ? "" : street.trim();
        this.barangay = barangay == null ? "" : barangay.trim();
        this.city = city == null ? "" : city.trim();
        build();
        setTitle("KAPITBISIG - Healthcare");
        setSize(400, 844);
        setResizable(false);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        WindowChrome.makeBorderless(this);
        setLocationRelativeTo(null);
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CREAM_BG);

        JPanel header = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(DARK_NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(400, 70));
        JLabel back = new JLabel("\u2190");
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Arial", Font.BOLD, 22));
        back.setBounds(14, 20, 36, 30);
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));
        back.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
            }
        });
        header.add(back);
        JLabel title = new JLabel("Healthcare");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 17));
        title.setBounds(54, 20, 300, 30);
        header.add(title);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(CREAM_BG);
        String place = city.isEmpty() ? "your city" : city;
        if (!street.isEmpty()) {
            place = street + ", " + place;
        }
        list.add(text("Hospitals near " + place, 14, Font.PLAIN));

        List<String[]> matches = hospitalsFor(city, barangay);
        if (matches.isEmpty()) {
            list.add(text("No hospitals were found for your city.", 14, Font.PLAIN));
        } else {
            for (String[] hospital : matches) {
                list.add(row(hospital[0], hospital[1] + ", " + hospital[2]));
            }
        }

        JScrollPane scroll = new JScrollPane(list,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(CREAM_BG);
        WindowChrome.hideScrollbar(scroll);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private static JLabel text(String value, int size, int style) {
        JLabel label = new JLabel(value);
        label.setForeground(FIELD_FG);
        label.setFont(new Font("Arial", style, size));
        label.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JPanel row(String name, String place) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(360, 70));
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(FIELD_FG);
        JLabel placeLabel = new JLabel(place);
        placeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        placeLabel.setForeground(new Color(80, 80, 100));
        panel.add(nameLabel);
        panel.add(placeLabel);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CREAM_BG);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 16, 10, 16));
        wrap.add(panel, BorderLayout.CENTER);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.setMaximumSize(new Dimension(400, 80));
        return wrap;
    }

    private static List<String[]> hospitalsFor(String userCity, String userBarangay) {
        List<String[]> sameBarangay = new ArrayList<>();
        List<String[]> sameCity = new ArrayList<>();
        for (String[] hospital : HOSPITALS) {
            if (!samePlace(userCity, hospital[2])) {
                continue;
            }
            if (samePlace(userBarangay, hospital[1])) {
                sameBarangay.add(hospital);
            } else {
                sameCity.add(hospital);
            }
        }
        sameBarangay.addAll(sameCity);
        return sameBarangay;
    }

    private static boolean samePlace(String userValue, String hospitalValue) {
        String user = normalize(userValue);
        String hospital = normalize(hospitalValue);
        if (user.isEmpty() || hospital.isEmpty()) {
            return false;
        }
        return user.equals(hospital) || user.contains(hospital) || hospital.contains(user);
    }

    private static String normalize(String value) {
        String text = value == null ? "" : value.trim().toLowerCase();
        text = text.replace("city of", "");
        text = text.replace(",", " ");
        return text.replaceAll("\\s+", " ").trim();
    }
}

