// File: ui/swing/MechanicDashboardFrame.java
package ui.swing;

import model.Mechanic;
import model.ServiceRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * MechanicDashboardFrame — JPanel embedded in LoginFrame's CardLayout.
 *
 * Console equivalent:
 *   1. View Assigned Jobs
 *   2. Start Service    (→ IN_PROGRESS)
 *   3. Complete Service (→ COMPLETED)
 *   4. Add Final Cost
 *   5. Logout           → switchTo(CARD_MAIN)
 *
 * loadMechanic() is called each login to refresh state.
 */
public class MechanicDashboardFrame extends JPanel {

    private final LoginFrame app;
    private Mechanic mechanic;

    private JLabel welcomeLabel;
    private DefaultTableModel jobsModel;

    public MechanicDashboardFrame(LoginFrame app) {
        this.app = app;
        buildUI();
    }

    /** Called by LoginFrame after mechanic login */
    public void loadMechanic(Mechanic mechanic) {
        this.mechanic = mechanic;
        welcomeLabel.setText("  Mechanic: " + mechanic.getName()
                + "  |  ID: " + mechanic.getMechanicId()
                + "  |  Specialization: " + mechanic.getSpecialization());
        refreshJobs();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ── Top bar ──────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(28, 40, 60));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        welcomeLabel = new JLabel("Mechanic Dashboard");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout → Main Menu");
        LoginFrame.styleBtn(logoutBtn, new Color(190, 50, 50), Color.WHITE);
        logoutBtn.addActionListener(e -> {
            mechanic = null;
            app.switchTo(LoginFrame.CARD_MAIN);
        });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ── Tabs ──────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("📋  Assigned Jobs",  buildJobsTab());
        tabs.addTab("▶  Update Status",   buildStatusTab());
        tabs.addTab("💰  Add Final Cost", buildCostTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ── TAB 1: Assigned Jobs ─────────────────────────────────────────
    private JPanel buildJobsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel tip = new JLabel("  All jobs assigned to you — use Service ID in other tabs to update.");
        tip.setForeground(Color.GRAY);
        tip.setFont(new Font("Arial", Font.ITALIC, 12));
        panel.add(tip, BorderLayout.NORTH);

        String[] cols = {"Service ID", "Vehicle ID", "Service Type", "Problem Description",
                "Status", "Est. Cost (₹)", "Final Cost (₹)", "Requested At", "Completed At"};
        jobsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(jobsModel);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Jobs");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refreshBtn);
        panel.add(south, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshJobs());
        return panel;
    }

    // ── TAB 2: Update Status ─────────────────────────────────────────
    private JPanel buildStatusTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(245, 247, 250));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 10, 12, 10); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        JLabel title = new JLabel("Update Service Status", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 17));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; form.add(title, g);
        g.gridy = 1; form.add(new JSeparator(), g);

        JLabel sub = new JLabel("Status flow:  ASSIGNED  →  IN_PROGRESS  →  COMPLETED", SwingConstants.CENTER);
        sub.setForeground(new Color(80, 80, 80)); sub.setFont(new Font("Arial", Font.ITALIC, 12));
        g.gridy = 2; form.add(sub, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Service ID:"), g);
        JTextField serviceIdField = new JTextField();
        g.gridx = 1; form.add(serviceIdField, g);

        // Start button
        JButton startBtn = new JButton("▶  Start Service  →  IN_PROGRESS");
        LoginFrame.styleBtn(startBtn, new Color(40, 100, 180), Color.WHITE);
        startBtn.setFont(new Font("Arial", Font.BOLD, 13));
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; form.add(startBtn, g);

        // Complete button
        JButton completeBtn = new JButton("✔  Complete Service  →  COMPLETED");
        LoginFrame.styleBtn(completeBtn, new Color(34, 139, 34), Color.WHITE);
        completeBtn.setFont(new Font("Arial", Font.BOLD, 13));
        g.gridy = 5; form.add(completeBtn, g);

        outer.add(form);

        startBtn.addActionListener(e -> {
            if (mechanic == null) return;
            try {
                int serviceId = Integer.parseInt(serviceIdField.getText().trim());
                app.serviceRequestService.startService(serviceId, mechanic.getMechanicId());
                app.success("Service " + serviceId + " is now IN_PROGRESS!");
                serviceIdField.setText("");
                refreshJobs();
            } catch (NumberFormatException ex) {
                app.warn("Please enter a valid numeric Service ID.");
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        completeBtn.addActionListener(e -> {
            if (mechanic == null) return;
            try {
                int serviceId = Integer.parseInt(serviceIdField.getText().trim());
                app.serviceRequestService.completeService(serviceId, mechanic.getMechanicId());
                app.success("Service " + serviceId + " marked as COMPLETED!\nThe customer can now make payment.");
                serviceIdField.setText("");
                refreshJobs();
            } catch (NumberFormatException ex) {
                app.warn("Please enter a valid numeric Service ID.");
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        return outer;
    }

    // ── TAB 3: Add Final Cost ────────────────────────────────────────
    private JPanel buildCostTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(245, 247, 250));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12, 10, 12, 10); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        JLabel title = new JLabel("Add Final Service Cost", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 17));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; form.add(title, g);
        g.gridy = 1; form.add(new JSeparator(), g);

        JLabel hint = new JLabel("Enter final cost before or after completing service.", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY); hint.setFont(new Font("Arial", Font.ITALIC, 12));
        g.gridy = 2; form.add(hint, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Service ID:"), g);
        JTextField serviceIdField = new JTextField();
        g.gridx = 1; form.add(serviceIdField, g);

        g.gridx = 0; g.gridy = 4; form.add(new JLabel("Final Cost (₹):"), g);
        JTextField costField = new JTextField();
        g.gridx = 1; form.add(costField, g);

        JButton submitBtn = new JButton("Save Final Cost");
        LoginFrame.styleBtn(submitBtn, new Color(28, 40, 60), Color.WHITE);
        submitBtn.setFont(new Font("Arial", Font.BOLD, 13));
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; form.add(submitBtn, g);

        outer.add(form);

        submitBtn.addActionListener(e -> {
            if (mechanic == null) return;
            try {
                int serviceId   = Integer.parseInt(serviceIdField.getText().trim());
                BigDecimal cost = new BigDecimal(costField.getText().trim());
                app.serviceRequestService.addFinalCost(serviceId, mechanic.getMechanicId(), cost);
                app.success("Final cost saved for Service " + serviceId + "!");
                serviceIdField.setText(""); costField.setText("");
                refreshJobs();
            } catch (NumberFormatException ex) {
                app.warn("Please enter valid numeric values.");
            } catch (Exception ex) { app.error(ex.getMessage()); }
        });

        return outer;
    }

    // ── Refresh helpers ───────────────────────────────────────────────
    public void refreshJobs() {
        if (mechanic == null || jobsModel == null) return;
        jobsModel.setRowCount(0);
        List<ServiceRequest> jobs = app.serviceRequestService.getMechanicJobs(mechanic.getMechanicId());
        for (ServiceRequest sr : jobs) {
            jobsModel.addRow(new Object[]{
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