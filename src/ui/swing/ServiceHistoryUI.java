// File: ui/swing/ServiceHistoryUI.java
package ui.swing;

import model.ServiceHistory;
import service.ServiceHistoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ServiceHistoryUI — Optional standalone window for service history.
 * The Admin Dashboard tab already shows this data inline.
 * This class can be opened separately if needed.
 */
public class ServiceHistoryUI extends JFrame {

    private final ServiceHistoryService serviceHistoryService;

    public ServiceHistoryUI(ServiceHistoryService serviceHistoryService) {
        this.serviceHistoryService = serviceHistoryService;
        buildUI();
    }

    private void buildUI() {
        setTitle("VSMS — Full Service History");
        setSize(1050, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("  Complete Service History  (auto-filled when customer pays)", SwingConstants.LEFT);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setOpaque(true);
        title.setBackground(new Color(28, 40, 60));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 10));
        add(title, BorderLayout.NORTH);

        String[] cols = {"#", "Customer", "Mobile", "Vehicle", "Mechanic",
                "Requested At", "Completed At", "Paid At", "Amount (₹)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel countLabel = new JLabel("Total: 0 records");
        countLabel.setForeground(Color.GRAY);
        JButton refreshBtn = new JButton("Refresh");
        LoginFrame.styleBtn(refreshBtn, new Color(28, 40, 60), Color.WHITE);

        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        south.add(countLabel, BorderLayout.WEST);
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnP.add(refreshBtn);
        south.add(btnP, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        Runnable load = () -> {
            model.setRowCount(0);
            List<ServiceHistory> list = serviceHistoryService.getAllHistory();
            for (ServiceHistory h : list) {
                model.addRow(new Object[]{
                        h.getHistoryId(), h.getCustomerName(), h.getCustomerMobile(),
                        h.getVehicleName(),
                        h.getMechanicName() != null ? h.getMechanicName() : "N/A",
                        h.getServiceRequestTime(), h.getServiceCompletedTime(),
                        h.getPaymentTime(), h.getTotalAmount()
                });
            }
            countLabel.setText("Total: " + list.size() + " records");
        };
        load.run();
        refreshBtn.addActionListener(e -> load.run());
    }
}