// File: ui/swing/CustomerDashboardFrame.java
package ui.swing;

import model.Customer;
import model.ServiceRequest;
import model.Vehicle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * CustomerDashboardFrame — JPanel embedded in LoginFrame's CardLayout.
 *
 * Console equivalent:
 *   1. Add Vehicle
 *   2. View My Vehicles
 *   3. Create Service Request
 *   4. Track My Requests
 *   5. Pay for Service
 *   6. Logout   ← implemented via "Logout" button → switchTo(CARD_MAIN)
 *
 * loadCustomer() is called each login to refresh state.
 */
public class CustomerDashboardFrame extends JPanel {

    private final LoginFrame app;
    private Customer customer;

    // Header label updated on each login
    private JLabel welcomeLabel;

    // Tab references so we can refresh them
    private DefaultTableModel vehicleModel;
    private DefaultTableModel requestModel;

    public CustomerDashboardFrame(LoginFrame app) {
        this.app = app;
        buildUI();
    }

    /** Called by LoginFrame after successful login */
    public void loadCustomer(Customer customer) {
        this.customer = customer;
        welcomeLabel.setText("  Welcome, " + customer.getName() + "  |  Customer ID: " + customer.getCustomerId());
        refreshVehicles();
        refreshRequests();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ── Top bar ──────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(28, 40, 60));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        welcomeLabel = new JLabel("Customer Dashboard");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topBar.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout → Main Menu");
        LoginFrame.styleBtn(logoutBtn, new Color(190, 50, 50), Color.WHITE);
        logoutBtn.addActionListener(e -> {
            customer = null;
            app.switchTo(LoginFrame.CARD_MAIN);
        });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── Tabbed content ────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("🚗  My Vehicles",     buildVehiclesTab());
        tabs.addTab("📋  Book Service",    buildBookServiceTab());
        tabs.addTab("🔍  Track Requests",  buildTrackTab());
        tabs.addTab("💳  Pay for Service", buildPayTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── TAB 1: My Vehicles ───────────────────────────────────────────
    private JPanel buildVehiclesTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Table
        String[] cols = {"Vehicle ID", "Vehicle Number", "Type", "Brand", "Model"};
        vehicleModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(vehicleModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Add Vehicle form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add New Vehicle"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Vehicle Number:"), g);
        JTextField numField = new JTextField(10);
        g.gridx = 1; form.add(numField, g);

        g.gridx = 2; form.add(new JLabel("Type (Car/Bike/Truck):"), g);
        JTextField typeField = new JTextField(10);
        g.gridx = 3; form.add(typeField, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Brand:"), g);
        JTextField brandField = new JTextField(10);
        g.gridx = 1; form.add(brandField, g);

        g.gridx = 2; form.add(new JLabel("Model:"), g);
        JTextField modelField = new JTextField(10);
        g.gridx = 3; form.add(modelField, g);

        JButton addBtn     = new JButton("Add Vehicle");
        JButton refreshBtn = new JButton("Refresh List");
        LoginFrame.styleBtn(addBtn, new Color(28, 40, 60), Color.WHITE);
        LoginFrame.styleBtn(refreshBtn, new Color(80, 80, 80), Color.WHITE);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.add(refreshBtn); btnRow.add(addBtn);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; form.add(btnRow, g);

        panel.add(form, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            if (customer == null) return;
            try {
                app.vehicleService.addVehicle(
                        customer.getCustomerId(),
                        numField.getText().trim(),
                        typeField.getText().trim(),
                        brandField.getText().trim(),
                        modelField.getText().trim()
                );
                app.success("Vehicle added successfully!");
                numField.setText(""); typeField.setText(""); brandField.setText(""); modelField.setText("");
                refreshVehicles();
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        refreshBtn.addActionListener(e -> refreshVehicles());
        return panel;
    }

    // ── TAB 2: Book Service ──────────────────────────────────────────
    private JPanel buildBookServiceTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(245, 247, 250));
        outer.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 8, 9, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        JLabel title = new JLabel("Create Service Request", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; form.add(title, g);

        g.gridy = 1; form.add(new JSeparator(), g);
        g.gridwidth = 1;

        // Vehicle selector — dropdown of customer's vehicles
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Select Vehicle:"), g);
        JComboBox<String> vehicleBox = new JComboBox<>();
        vehicleBox.setFont(new Font("Arial", Font.PLAIN, 13));
        g.gridx = 1; form.add(vehicleBox, g);

        JButton refreshVehBtn = new JButton("↺ Refresh Vehicles");
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; form.add(refreshVehBtn, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 4; form.add(new JLabel("Service Type:"), g);
        JTextField serviceTypeField = new JTextField();
        serviceTypeField.setToolTipText("e.g. Oil Change, Tyre Repair, Engine Check");
        g.gridx = 1; form.add(serviceTypeField, g);

        g.gridx = 0; g.gridy = 5; form.add(new JLabel("Problem Description:"), g);
        JTextArea problemArea = new JTextArea(3, 20);
        problemArea.setLineWrap(true); problemArea.setWrapStyleWord(true);
        g.gridx = 1; form.add(new JScrollPane(problemArea), g);

        JButton submitBtn = new JButton("Submit Service Request");
        LoginFrame.styleBtn(submitBtn, new Color(28, 40, 60), Color.WHITE);
        submitBtn.setFont(new Font("Arial", Font.BOLD, 13));
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2; form.add(submitBtn, g);

        outer.add(form);

        // Populate vehicle dropdown
        Runnable fillVehicles = () -> {
            vehicleBox.removeAllItems();
            if (customer == null) return;
            List<Vehicle> list = app.vehicleService.getMyVehicles(customer.getCustomerId());
            if (list.isEmpty()) {
                vehicleBox.addItem("No vehicles — add one in 'My Vehicles' tab");
            } else {
                for (Vehicle v : list)
                    vehicleBox.addItem(v.getVehicleId() + " | " + v.getVehicleNumber()
                            + " — " + v.getVehicleBrand() + " " + v.getVehicleModel());
            }
        };

        refreshVehBtn.addActionListener(e -> fillVehicles.run());

        submitBtn.addActionListener(e -> {
            if (customer == null) return;
            String selected = (String) vehicleBox.getSelectedItem();
            if (selected == null || selected.startsWith("No vehicles")) {
                app.warn("Please add a vehicle first in the 'My Vehicles' tab.");
                return;
            }
            try {
                int vehicleId = Integer.parseInt(selected.split("\\|")[0].trim());
                String serviceType = serviceTypeField.getText().trim();
                String problem     = problemArea.getText().trim();

                if (serviceType.isEmpty()) { app.warn("Service Type is required."); return; }

                app.serviceRequestService.createRequest(
                        customer.getCustomerId(), vehicleId, serviceType, problem);
                app.success("Service request submitted! Check 'Track Requests' for status.");
                serviceTypeField.setText(""); problemArea.setText("");
                refreshRequests();
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        // Refresh vehicles when this tab is shown
        // Triggered via loadCustomer, but also when user clicks refresh
        Runnable[] holder = new Runnable[]{fillVehicles};
        // expose for loadCustomer to call
        outer.putClientProperty("refreshVehicles", holder[0]);
        fillVehicles.run();

        return outer;
    }

    // ── TAB 3: Track Requests ────────────────────────────────────────
    private JPanel buildTrackTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel info = new JLabel("Your service requests — latest first. Refresh to see status changes.");
        info.setForeground(Color.GRAY);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Service ID", "Vehicle ID", "Service Type", "Problem", "Status",
                "Est. Cost (₹)", "Final Cost (₹)", "Requested At", "Completed At"};
        requestModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(requestModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refreshBtn);
        panel.add(south, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshRequests());
        return panel;
    }

    // ── TAB 4: Pay for Service ───────────────────────────────────────
    private JPanel buildPayTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(245, 247, 250));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 8, 10, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        JLabel title = new JLabel("Pay for Completed Service", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; form.add(title, g);
        g.gridy = 1; form.add(new JSeparator(), g);
        g.gridwidth = 1;

        JLabel hint = new JLabel("(Only COMPLETED services can be paid. Get Service ID from 'Track Requests' tab.)");
        hint.setForeground(Color.GRAY); hint.setFont(new Font("Arial", Font.ITALIC, 11));
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; form.add(hint, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Service ID:"), g);
        JTextField serviceIdField = new JTextField();
        g.gridx = 1; form.add(serviceIdField, g);

        g.gridx = 0; g.gridy = 4; form.add(new JLabel("Payment Method:"), g);
        JComboBox<String> methodBox = new JComboBox<>(new String[]{"Cash", "Card", "UPI"});
        g.gridx = 1; form.add(methodBox, g);

        JButton payBtn = new JButton("Make Payment");
        LoginFrame.styleBtn(payBtn, new Color(34, 139, 34), Color.WHITE);
        payBtn.setFont(new Font("Arial", Font.BOLD, 14));
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; form.add(payBtn, g);

        outer.add(form);

        payBtn.addActionListener(e -> {
            if (customer == null) return;
            try {
                int serviceId = Integer.parseInt(serviceIdField.getText().trim());
                String method = (String) methodBox.getSelectedItem();
                app.paymentService.makePayment(serviceId, customer.getCustomerId(), method);
                app.success("  Payment successful! Thank you.\nYour service history has been recorded.");
                serviceIdField.setText("");
                refreshRequests();
            } catch (NumberFormatException ex) {
                app.warn("Please enter a valid numeric Service ID.");
            } catch (Exception ex) {
                app.error(ex.getMessage());
            }
        });

        return outer;
    }

    // ── Refresh helpers ───────────────────────────────────────────────
    public void refreshVehicles() {
        if (customer == null || vehicleModel == null) return;
        vehicleModel.setRowCount(0);
        for (Vehicle v : app.vehicleService.getMyVehicles(customer.getCustomerId())) {
            vehicleModel.addRow(new Object[]{
                    v.getVehicleId(), v.getVehicleNumber(),
                    v.getVehicleType(), v.getVehicleBrand(), v.getVehicleModel()
            });
        }
    }

    public void refreshRequests() {
        if (customer == null || requestModel == null) return;
        requestModel.setRowCount(0);
        for (ServiceRequest sr : app.serviceRequestService.getMyRequests(customer.getCustomerId())) {
            requestModel.addRow(new Object[]{
                    sr.getServiceId(), sr.getVehicleId(), sr.getServiceType(),
                    sr.getProblemDesc(), sr.getStatus(),
                    sr.getEstimatedCost() != null ? sr.getEstimatedCost() : "—",
                    sr.getFinalCost()     != null ? sr.getFinalCost()     : "—",
                    sr.getRequestedAt(),
                    sr.getCompletedAt()  != null ? sr.getCompletedAt()   : "—"
            });
        }
    }
}