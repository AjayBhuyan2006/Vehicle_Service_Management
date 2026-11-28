// File: ui/swing/AdminDashboardFrame.java
package ui.swing;

import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * AdminDashboardFrame — JPanel embedded in LoginFrame's CardLayout.
 *
 * Console equivalent features:
 *   1. Add Mechanic
 *   2. View Customers
 *   3. View Vehicles
 *   4. View Service Requests
 *   5. Assign Mechanic to Service
 *   6. Set Estimated Cost
 *   7. View Service History       ← extension feature
 *   8. Logout → Main Menu
 *
 * loadAdmin() is called each login to refresh state.
 */
public class AdminDashboardFrame extends JPanel {

    private final LoginFrame app;
    private Admin admin;

    private JLabel welcomeLabel;

    // Table models referenced across methods for refresh
    private DefaultTableModel customerModel;
    private DefaultTableModel vehicleModel;
    private DefaultTableModel requestModel;
    private DefaultTableModel mechanicModel;
    private DefaultTableModel historyModel;

    public AdminDashboardFrame(LoginFrame app) {
        this.app = app;
        buildUI();
    }

    /** Called by LoginFrame after admin login */
    public void loadAdmin(Admin admin) {
        this.admin = admin;
        welcomeLabel.setText("  Admin: " + admin.getName());
        refreshAll();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ── Top bar ──────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(28, 40, 60));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        welcomeLabel = new JLabel("Admin Dashboard");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topBar.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout → Main Menu");
        LoginFrame.styleBtn(logoutBtn, new Color(190, 50, 50), Color.WHITE);
        logoutBtn.addActionListener(e -> {
            admin = null;
            app.switchTo(LoginFrame.CARD_MAIN);
        });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── Tabs ──────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("👥  Customers",         buildCustomersTab());
        tabs.addTab("🚗  Vehicles",          buildVehiclesTab());
        tabs.addTab("📋  Service Requests",  buildServiceRequestsTab());
        tabs.addTab("🔧  Mechanics",         buildMechanicsTab());
        tabs.addTab("📜  Service History",   buildHistoryTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── TAB 1: Customers ─────────────────────────────────────────────
    private JPanel buildCustomersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Customer ID", "Name", "Mobile", "Email", "Address", "Registered At"};
        customerModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(customerModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refreshBtn);
        panel.add(south, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshCustomers());
        return panel;
    }

    // ── TAB 2: Vehicles ──────────────────────────────────────────────
    private JPanel buildVehiclesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Vehicle ID", "Customer ID", "Number", "Type", "Brand", "Model", "Added At"};
        vehicleModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(vehicleModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refreshBtn);
        panel.add(south, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshVehicles());
        return panel;
    }

    // ── TAB 3: Service Requests ──────────────────────────────────────
    private JPanel buildServiceRequestsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Service ID", "Customer ID", "Vehicle ID", "Mechanic ID",
                "Type", "Status", "Est. Cost (₹)", "Final Cost (₹)", "Requested At"};
        requestModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(requestModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ── Actions panel ─────────────────────────────────────────────
        JPanel actions = new JPanel(new GridBagLayout());
        actions.setBorder(BorderFactory.createTitledBorder("Admin Actions"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        // Assign Mechanic
        g.gridx = 0; g.gridy = 0; actions.add(new JLabel("Service ID:"), g);
        JTextField svcIdField = new JTextField(8);
        g.gridx = 1; actions.add(svcIdField, g);

        g.gridx = 2; actions.add(new JLabel("Mechanic ID:"), g);
        JTextField mechIdField = new JTextField(8);
        g.gridx = 3; actions.add(mechIdField, g);

        JButton assignBtn = new JButton("Assign Mechanic");
        LoginFrame.styleBtn(assignBtn, new Color(28, 40, 60), Color.WHITE);
        g.gridx = 4; actions.add(assignBtn, g);

        // Set Estimated Cost
        g.gridx = 0; g.gridy = 1; actions.add(new JLabel("Service ID:"), g);
        JTextField costSvcField = new JTextField(8);
        g.gridx = 1; actions.add(costSvcField, g);

        g.gridx = 2; actions.add(new JLabel("Estimated Cost (₹):"), g);
        JTextField costField = new JTextField(8);
        g.gridx = 3; actions.add(costField, g);

        JButton costBtn = new JButton("Set Estimated Cost");
        LoginFrame.styleBtn(costBtn, new Color(34, 100, 34), Color.WHITE);
        g.gridx = 4; actions.add(costBtn, g);

        // Refresh
        JButton refreshBtn = new JButton("Refresh List");
        LoginFrame.styleBtn(refreshBtn, new Color(80, 80, 80), Color.WHITE);
        g.gridx = 4; g.gridy = 2; actions.add(refreshBtn, g);

        panel.add(actions, BorderLayout.SOUTH);

        // ── Wiring ───────────────────────────────────────────────────
        refreshBtn.addActionListener(e -> refreshRequests());

        assignBtn.addActionListener(e -> {
            try {
                int serviceId  = Integer.parseInt(svcIdField.getText().trim());
                int mechanicId = Integer.parseInt(mechIdField.getText().trim());
                app.serviceRequestService.assignMechanic(serviceId, mechanicId);
                app.success("Mechanic " + mechanicId + " assigned to Service " + serviceId + "!");
                svcIdField.setText(""); mechIdField.setText("");
                refreshRequests();
            } catch (NumberFormatException ex) {
                app.warn("Service ID and Mechanic ID must be numbers.");
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        costBtn.addActionListener(e -> {
            try {
                int serviceId    = Integer.parseInt(costSvcField.getText().trim());
                BigDecimal cost  = new BigDecimal(costField.getText().trim());
                app.serviceRequestService.setEstimatedCost(serviceId, cost);
                app.success("Estimated cost updated for Service " + serviceId + "!");
                costSvcField.setText(""); costField.setText("");
                refreshRequests();
            } catch (NumberFormatException ex) {
                app.warn("Please enter valid numeric values.");
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        return panel;
    }

    // ── TAB 4: Mechanics ─────────────────────────────────────────────
    private JPanel buildMechanicsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Mechanic ID", "Name", "Mobile", "Specialization", "Added At"};
        mechanicModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(mechanicModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Add Mechanic form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add New Mechanic"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Name:"), g);
        JTextField nameField = new JTextField(12);
        g.gridx = 1; form.add(nameField, g);

        g.gridx = 2; form.add(new JLabel("Mobile:"), g);
        JTextField mobileField = new JTextField(12);
        g.gridx = 3; form.add(mobileField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Specialization:"), g);
        JTextField specField = new JTextField(12);
        g.gridx = 1; form.add(specField, g);

        JButton addBtn = new JButton("Add Mechanic");
        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(addBtn, new Color(28, 40, 60), Color.WHITE);
        LoginFrame.styleBtn(refreshBtn, new Color(80, 80, 80), Color.WHITE);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.add(refreshBtn); btnRow.add(addBtn);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; form.add(btnRow, g);

        panel.add(form, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            try {
                app.mechanicService.addMechanic(
                        nameField.getText().trim(),
                        mobileField.getText().trim(),
                        specField.getText().trim()
                );
                app.success("Mechanic added successfully!");
                nameField.setText(""); mobileField.setText(""); specField.setText("");
                refreshMechanics();
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        refreshBtn.addActionListener(e -> refreshMechanics());
        return panel;
    }

    // ── TAB 5: Service History ───────────────────────────────────────
    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel info = new JLabel("  Auto-populated when a customer pays. Each row = one completed & paid service.");
        info.setForeground(new Color(50, 100, 50));
        info.setFont(new Font("Arial", Font.ITALIC, 12));
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"#", "Customer", "Mobile", "Vehicle", "Mechanic",
                "Requested At", "Completed At", "Paid At", "Amount (₹)"};
        historyModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(historyModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel countLabel = new JLabel("Total: 0 records");
        countLabel.setForeground(Color.GRAY);
        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);

        JPanel south = new JPanel(new BorderLayout());
        south.add(countLabel, BorderLayout.WEST);
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnP.add(refreshBtn);
        south.add(btnP, BorderLayout.EAST);
        panel.add(south, BorderLayout.SOUTH);

        Runnable load = () -> {
            historyModel.setRowCount(0);
            var list = app.serviceHistoryService.getAllHistory();
            for (var h : list) {
                historyModel.addRow(new Object[]{
                        h.getHistoryId(), h.getCustomerName(), h.getCustomerMobile(),
                        h.getVehicleName(), h.getMechanicName() != null ? h.getMechanicName() : "N/A",
                        h.getServiceRequestTime(), h.getServiceCompletedTime(),
                        h.getPaymentTime(), h.getTotalAmount()
                });
            }
            countLabel.setText("Total: " + list.size() + " records");
        };
        load.run();
        refreshBtn.addActionListener(e -> load.run());
        return panel;
    }

    // ── Refresh helpers ───────────────────────────────────────────────
    private void refreshAll() {
        refreshCustomers(); refreshVehicles(); refreshRequests(); refreshMechanics(); refreshHistory();
    }

    private void refreshCustomers() {
        if (customerModel == null) return;
        customerModel.setRowCount(0);
        for (Customer c : app.customerService.getAllCustomers())
            customerModel.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getMobile(), c.getEmail(), c.getAddress(), c.getCreatedAt()});
    }

    private void refreshVehicles() {
        if (vehicleModel == null) return;
        vehicleModel.setRowCount(0);
        for (Vehicle v : app.vehicleService.getAllVehicles())
            vehicleModel.addRow(new Object[]{v.getVehicleId(), v.getCustomerId(), v.getVehicleNumber(), v.getVehicleType(), v.getVehicleBrand(), v.getVehicleModel(), v.getCreatedAt()});
    }

    private void refreshRequests() {
        if (requestModel == null) return;
        requestModel.setRowCount(0);
        for (ServiceRequest sr : app.serviceRequestService.getAllRequests())
            requestModel.addRow(new Object[]{
                    sr.getServiceId(), sr.getCustomerId(), sr.getVehicleId(),
                    sr.getMechanicId() == 0 ? "—" : sr.getMechanicId(),
                    sr.getServiceType(), sr.getStatus(),
                    sr.getEstimatedCost() != null ? sr.getEstimatedCost() : "—",
                    sr.getFinalCost()     != null ? sr.getFinalCost()     : "—",
                    sr.getRequestedAt()
            });
    }

    private void refreshMechanics() {
        if (mechanicModel == null) return;
        mechanicModel.setRowCount(0);
        for (Mechanic m : app.mechanicService.getAllMechanics())
            mechanicModel.addRow(new Object[]{m.getMechanicId(), m.getName(), m.getMobile(), m.getSpecialization(), m.getCreatedAt()});
    }

    private void refreshHistory() {
        // History tab loads lazily via its own refresh button
    }
}