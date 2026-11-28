// File: ui/swing/LoginFrame.java
package ui.swing;

import dao.AdminDao;
import dao.impl.*;
import model.Admin;
import model.Customer;
import model.Mechanic;
import service.*;
import service.impl.*;

import javax.swing.*;
import java.awt.*;

/**
 * LoginFrame — Single JFrame hosting ALL screens via CardLayout.
 *
 * This mirrors the console's main loop:
 *   Main Menu → Login → Dashboard → Logout → Main Menu
 *
 * switchTo(CARD_NAME) = like typing "7. Logout" in the console.
 * Every panel gets a reference to this frame so it can navigate.
 */
public class LoginFrame extends JFrame {

    // ── Card names ────────────────────────────────────────────────────
    public static final String CARD_MAIN     = "MAIN";
    public static final String CARD_REGISTER = "REGISTER";
    public static final String CARD_CUSTOMER = "CUSTOMER";
    public static final String CARD_ADMIN    = "ADMIN";
    public static final String CARD_MECHANIC = "MECHANIC";

    // ── Navigation engine ─────────────────────────────────────────────
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     cardPanel  = new JPanel(cardLayout);

    // ── Services shared across all panels ─────────────────────────────
    public final CustomerService       customerService;
    public final VehicleService        vehicleService;
    public final MechanicService       mechanicService;
    public final ServiceRequestService serviceRequestService;
    public final PaymentService        paymentService;
    public final ServiceHistoryService serviceHistoryService;
    public final AdminDao              adminDao;

    // ── Dashboard panels (built once, loaded on each login) ──────────
    private CustomerDashboardFrame customerPanel;
    private AdminDashboardFrame    adminPanel;
    private MechanicDashboardFrame mechanicPanel;

    public LoginFrame() {
        // Wire all DAOs
        CustomerDaoImpl       customerDao       = new CustomerDaoImpl();
        VehicleDaoImpl        vehicleDao        = new VehicleDaoImpl();
        MechanicDaoImpl       mechanicDao       = new MechanicDaoImpl();
        ServiceRequestDaoImpl serviceRequestDao = new ServiceRequestDaoImpl();
        PaymentDaoImpl        paymentDao        = new PaymentDaoImpl();
        ServiceHistoryDaoImpl historyDao        = new ServiceHistoryDaoImpl();
        adminDao = new AdminDaoImpl();

        // Wire all services
        customerService       = new CustomerServiceImpl(customerDao);
        vehicleService        = new VehicleServiceImpl(vehicleDao);
        mechanicService       = new MechanicServiceImpl(mechanicDao);
        serviceRequestService = new ServiceRequestServiceImpl(serviceRequestDao, vehicleDao);
        paymentService        = new PaymentServiceImpl(paymentDao, serviceRequestDao);
        serviceHistoryService = new ServiceHistoryServiceImpl(historyDao);

        buildFrame();
    }

    private void buildFrame() {
        setTitle("VSMS — Vehicle Service Management System");
        setSize(980, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Build all panels and add to card deck
        cardPanel.add(buildMainMenu(),               CARD_MAIN);
        cardPanel.add(new RegisterCustomerFrame(this), CARD_REGISTER);

        customerPanel = new CustomerDashboardFrame(this);
        adminPanel    = new AdminDashboardFrame(this);
        mechanicPanel = new MechanicDashboardFrame(this);

        cardPanel.add(customerPanel, CARD_CUSTOMER);
        cardPanel.add(adminPanel,    CARD_ADMIN);
        cardPanel.add(mechanicPanel, CARD_MECHANIC);

        add(cardPanel);
        cardLayout.show(cardPanel, CARD_MAIN);
    }

    /** Navigate to any card — the equivalent of "Logout" / "Back to menu" */
    public void switchTo(String card) {
        cardLayout.show(cardPanel, card);
    }

    /** Login as customer: inject customer data then show their panel */
    public void loginAsCustomer(Customer customer) {
        customerPanel.loadCustomer(customer);
        switchTo(CARD_CUSTOMER);
    }

    /** Login as admin: inject admin data then show admin panel */
    public void loginAsAdmin(Admin admin) {
        adminPanel.loadAdmin(admin);
        switchTo(CARD_ADMIN);
    }

    /** Login as mechanic: inject mechanic data then show mechanic panel */
    public void loginAsMechanic(Mechanic mechanic) {
        mechanicPanel.loadMechanic(mechanic);
        switchTo(CARD_MECHANIC);
    }

    // ─────────────────────────────────────────────────────────────────
    //  MAIN MENU PANEL
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildMainMenu() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(28, 40, 60));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(40, 55, 35, 55)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(7, 8, 7, 8);
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        // Header
        JLabel heading = new JLabel("Vehicle Service Management System", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(new Color(28, 40, 60));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(heading, g);

        JLabel sub = new JLabel("Please login to continue", SwingConstants.CENTER);
        sub.setForeground(Color.GRAY);
        g.gridy = 1;
        card.add(sub, g);

        g.gridy = 2; card.add(new JSeparator(), g);

        // Role selector
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 3; card.add(new JLabel("Login As:"), g);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Customer", "Admin", "Mechanic"});
        g.gridx = 1; card.add(roleBox, g);

        // Credential field (label changes per role)
        JLabel credLabel = new JLabel("Email:");
        g.gridx = 0; g.gridy = 4; card.add(credLabel, g);
        JTextField credField = new JTextField(20);
        g.gridx = 1; card.add(credField, g);

        // Password field (hidden for Mechanic)
        JLabel passLabel = new JLabel("Password:");
        g.gridx = 0; g.gridy = 5; card.add(passLabel, g);
        JPasswordField passField = new JPasswordField(20);
        g.gridx = 1; card.add(passField, g);

        // Update labels when role changes — same logic as console's menu switch
        roleBox.addActionListener(e -> {
            boolean isMechanic = "Mechanic".equals(roleBox.getSelectedItem());
            credLabel.setText(isMechanic ? "Mobile Number:" : "Email:");
            passLabel.setVisible(!isMechanic);
            passField.setVisible(!isMechanic);
        });

        // Login button
        JButton loginBtn = new JButton("  Login  ");
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        styleBtn(loginBtn, new Color(28, 40, 60), Color.WHITE);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        card.add(loginBtn, g);

        // Register link
        JButton regLink = new JButton("New Customer? Register Here");
        regLink.setForeground(new Color(0, 90, 200));
        regLink.setBorderPainted(false);
        regLink.setContentAreaFilled(false);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        g.gridy = 7;
        card.add(regLink, g);

        outer.add(card);

        // ── Actions ─────────────────────────────────────────────────
        loginBtn.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            String cred = credField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            if (cred.isEmpty()) {
                warn("Please enter your " + ("Mechanic".equals(role) ? "mobile number." : "email."));
                return;
            }
            try {
                switch (role) {
                    case "Customer" -> {
                        Customer c = customerService.login(cred, pass);
                        credField.setText(""); passField.setText("");
                        loginAsCustomer(c);
                    }
                    case "Admin" -> {
                        Admin a = adminDao.findByEmail(cred);
                        if (a == null || !a.getPassword().equals(pass))
                            throw new IllegalArgumentException("Invalid admin credentials.");
                        credField.setText(""); passField.setText("");
                        loginAsAdmin(a);
                    }
                    case "Mechanic" -> {
                        Mechanic m = mechanicService.loginByMobile(cred);
                        credField.setText("");
                        loginAsMechanic(m);
                    }
                }
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        regLink.addActionListener(e -> switchTo(CARD_REGISTER));

        return outer;
    }

    // ── Static helpers used by all panels ────────────────────────────
    public static void styleBtn(JButton b, Color bg, Color fg) {
        b.setBackground(bg); b.setForeground(fg);
        b.setOpaque(true); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void success(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}