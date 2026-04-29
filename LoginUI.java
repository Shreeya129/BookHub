package ui;

import model.User;
import service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Login and Registration screen.
 */
public class LoginUI extends JFrame {

    // ── Colors ────────────────────────────────────────────────────
    private static final Color BG       = new Color(15, 20, 40);
    private static final Color CARD     = new Color(25, 32, 60);
    private static final Color ACCENT   = new Color(99, 179, 237);
    private static final Color ACCENT2  = new Color(154, 230, 180);
    private static final Color TEXT     = new Color(226, 232, 240);
    private static final Color SUBTEXT  = new Color(113, 128, 150);
    private static final Color FIELD_BG = new Color(45, 55, 72);
    private static final Color BORDER   = new Color(74, 85, 104);
    private static final Color ERR      = new Color(252, 129, 129);

    private final UserService userService = new UserService();

    // Login panel components
    private JTextField     loginEmail;
    private JPasswordField loginPassword;
    private JLabel         loginMsg;

    // Register panel components
    private JTextField     regName, regEmail;
    private JPasswordField regPassword;
    private JLabel         regMsg;

    // Tab state
    private JPanel loginPanel, registerPanel;
    private JButton tabLogin, tabRegister;

    public LoginUI() {
        setTitle("BookHub — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 560);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(40, 50, 40, 50));

        root.add(buildHeader(),   BorderLayout.NORTH);
        root.add(buildTabArea(),  BorderLayout.CENTER);

        setContentPane(root);
        showLogin();
        setVisible(true);
    }

    // ── Header ────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("📚 BookHub");
        logo.setFont(new Font("Georgia", Font.BOLD, 30));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Your personal book store");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(SUBTEXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(logo);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(28));
        return p;
    }

    // ── Tab area ──────────────────────────────────────────────────
    private JPanel buildTabArea() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        // Tab buttons
        JPanel tabs = new JPanel(new GridLayout(1, 2, 0, 0));
        tabs.setOpaque(false);

        tabLogin    = makeTabBtn("Sign In");
        tabRegister = makeTabBtn("Register");
        tabs.add(tabLogin);
        tabs.add(tabRegister);

        tabLogin.addActionListener(e -> showLogin());
        tabRegister.addActionListener(e -> showRegister());

        // Card panels
        loginPanel    = buildLoginPanel();
        registerPanel = buildRegisterPanel();

        JPanel cardHolder = new JPanel(new CardLayout());
        cardHolder.setOpaque(false);
        cardHolder.add(loginPanel,    "login");
        cardHolder.add(registerPanel, "register");

        wrapper.add(tabs,       BorderLayout.NORTH);
        wrapper.add(cardHolder, BorderLayout.CENTER);

        // Store reference for CardLayout switching
        this.loginPanel    = loginPanel;
        this.registerPanel = registerPanel;

        return wrapper;
    }

    private JButton makeTabBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showLogin() {
        styleActiveTab(tabLogin);
        styleInactiveTab(tabRegister);
        loginPanel.setVisible(true);
        registerPanel.setVisible(false);
        if (loginMsg != null) loginMsg.setText(" ");
    }

    private void showRegister() {
        styleActiveTab(tabRegister);
        styleInactiveTab(tabLogin);
        loginPanel.setVisible(false);
        registerPanel.setVisible(true);
        if (regMsg != null) regMsg.setText(" ");
    }

    private void styleActiveTab(JButton b) {
        b.setBackground(ACCENT);
        b.setForeground(BG);
    }

    private void styleInactiveTab(JButton b) {
        b.setBackground(CARD);
        b.setForeground(SUBTEXT);
    }

    // ── Login Panel ───────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel p = styledCard();

        loginEmail    = styledField("Email address");
        loginPassword = styledPass("Password");
        loginMsg      = msgLabel();

        JButton btn = accentButton("Sign In", ACCENT);
        btn.addActionListener(e -> doLogin());

        p.add(fieldGroup("Email", loginEmail));
        p.add(Box.createVerticalStrut(14));
        p.add(fieldGroup("Password", loginPassword));
        p.add(Box.createVerticalStrut(6));
        p.add(loginMsg);
        p.add(Box.createVerticalStrut(16));
        p.add(btn);
        return p;
    }

    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pass  = new String(loginPassword.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            loginMsg.setForeground(ERR);
            loginMsg.setText("Please fill in all fields.");
            return;
        }

        User user = userService.login(email, pass);
        if (user == null) {
            loginMsg.setForeground(ERR);
            loginMsg.setText("Invalid email or password.");
        } else {
            dispose();
            new DashboardUI(user);
        }
    }

    // ── Register Panel ────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel p = styledCard();

        regName     = styledField("Full name");
        regEmail    = styledField("Email address");
        regPassword = styledPass("Password (min 4 chars)");
        regMsg      = msgLabel();

        JButton btn = accentButton("Create Account", ACCENT2);
        btn.setForeground(BG);
        btn.addActionListener(e -> doRegister());

        p.add(fieldGroup("Name", regName));
        p.add(Box.createVerticalStrut(10));
        p.add(fieldGroup("Email", regEmail));
        p.add(Box.createVerticalStrut(10));
        p.add(fieldGroup("Password", regPassword));
        p.add(Box.createVerticalStrut(6));
        p.add(regMsg);
        p.add(Box.createVerticalStrut(12));
        p.add(btn);
        return p;
    }

    private void doRegister() {
        String name  = regName.getText().trim();
        String email = regEmail.getText().trim();
        String pass  = new String(regPassword.getPassword());

        boolean ok = userService.register(name, email, pass);
        if (ok) {
            regMsg.setForeground(ACCENT2);
            regMsg.setText("Account created! Please sign in.");
            regName.setText(""); regEmail.setText(""); regPassword.setText("");
            Timer t = new Timer(1500, e -> showLogin());
            t.setRepeats(false);
            t.start();
        } else {
            regMsg.setForeground(ERR);
            regMsg.setText("Registration failed. Email may be taken.");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private JPanel styledCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(24, 24, 24, 24)
        ));
        return p;
    }

    private JPanel fieldGroup(String label, JComponent field) {
        JPanel g = new JPanel(new BorderLayout(0, 4));
        g.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setForeground(SUBTEXT);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.add(lbl,   BorderLayout.NORTH);
        g.add(field, BorderLayout.CENTER);
        return g;
    }

    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField(placeholder) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() || getText().equals(placeholder)) {
                    g.setColor(SUBTEXT);
                    g.drawString(placeholder, 10, 20);
                }
            }
        };
        f.setText("");
        styleInputComponent(f);
        return f;
    }

    private JPasswordField styledPass(String hint) {
        JPasswordField f = new JPasswordField();
        styleInputComponent(f);
        return f;
    }

    private void styleInputComponent(JComponent c) {
        c.setBackground(FIELD_BG);
        c.setForeground(TEXT);
        c.setCaretColor(ACCENT);
        c.setFont(new Font("SansSerif", Font.PLAIN, 14));
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        c.setPreferredSize(new Dimension(0, 40));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private JButton accentButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    private JLabel msgLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
