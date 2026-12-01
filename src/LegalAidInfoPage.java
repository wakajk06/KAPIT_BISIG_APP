import java.awt.Font;
import javax.swing.*;

/** Short school-demo notes. This is not legal advice. */
public class LegalAidInfoPage extends JFrame {

    public LegalAidInfoPage() {
        LegalAidChrome.prepare(this, "Know Your Rights");
        JPanel root = LegalAidChrome.root();
        root.add(LegalAidChrome.header(this, "Know Your Rights"));
        JTextArea body = new JTextArea(TEXT);
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setFont(new Font("Arial", Font.PLAIN, 13));
        body.setBackground(LegalAidChrome.CREAM_BG);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBounds(16, 86, 368, 620);
        scroll.setBorder(null);
        root.add(scroll);
        setContentPane(root);
    }

    private static final String TEXT = """
            This is sample information for a school demonstration. It is not legal advice and it is not connected to a real court or lawyer.

            LABOR AND EMPLOYEE RIGHTS
            A worker should receive the pay that was agreed. Overtime pay applies when the law says it does. A worker should not be dismissed without a lawful reason and process.

            WOMEN'S AND CHILDREN'S RIGHTS
            Harm against women and children is against the law. A person can ask for protection and should not be blamed for reporting abuse.

            FAMILY-RELATED INFORMATION
            Questions about child custody and child support are decided through the proper process. Family problems can still be brought to legal aid.

            PROPERTY RIGHTS
            Arguments about land or inheritance should go through the proper office or court. A person should not be forced out of a home without a legal process.

            BASIC LEGAL PROCEDURES
            1. Write down what happened.
            2. Keep any papers you have.
            3. Submit a legal aid application.
            4. Wait for staff to review it.
            5. Check your status and notices.

            FREQUENTLY ASKED QUESTIONS
            Is the application free? Yes. A provider is assigned only after staff review.
            What if I have no documents? You can still submit. Staff may ask for papers later.
            Will I automatically get a lawyer? No. Staff decide each application.
            """;
}

