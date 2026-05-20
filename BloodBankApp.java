import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class BloodBankApp extends JFrame {
    private JTabbedPane tabbedPane;
    private JTable bloodStockTable; // Reference to the blood stock table for refreshing

    // Color palette
    private final Color BACKGROUND_COLOR = new Color(0xe6, 0xf2, 0xff); // #e6f2ff
    private final Color PANEL_COLOR = new Color(0xf2, 0xf8, 0xff); // #f2f8ff
    private final Color BUTTON_COLOR = new Color(0x66, 0xb3, 0xff); // #66b3ff
    private final Color BUTTON_HOVER_COLOR = new Color(0x33, 0x99, 0xff); // #3399ff
    private final Color TEXT_COLOR = new Color(0x00, 0x33, 0x66); // #003366
    private final Color TABLE_HEADER_COLOR = new Color(0x87, 0xce, 0xeb); // sky blue
    private final Color TABLE_ALT_ROW_COLOR = new Color(0xf2, 0xf8, 0xff); // #f2f8ff
    private final Font DEFAULT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public BloodBankApp() {
        setTitle("Blood Bank Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(PANEL_COLOR);
        tabbedPane.setFont(DEFAULT_FONT);

        // Add tabs
        tabbedPane.addTab("Donor Registration", createDonorRegistrationPanel());
        tabbedPane.addTab("Blood Stock Viewer", createBloodStockViewerPanel());
        tabbedPane.addTab("Hospital Request", createHospitalRequestPanel());
        tabbedPane.addTab("Donation Entry", createDonationEntryPanel());
        tabbedPane.addTab("View Reports", createViewReportsPanel());

        add(tabbedPane);
    }

    private JPanel createDonorRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField nameField = createStyledTextField(20);
        JComboBox<String> bloodGroupCombo = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        bloodGroupCombo.setFont(DEFAULT_FONT);
        bloodGroupCombo.setBackground(Color.WHITE);
        JTextField ageField = createStyledTextField(20);
        JTextField contactField = createStyledTextField(20);
        JTextField addressField = createStyledTextField(20);
        JButton addButton = createStyledButton("Add Donor");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(createStyledLabel("Name:"), gbc);
        gbc.gridx = 1; panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(createStyledLabel("Blood Group:"), gbc);
        gbc.gridx = 1; panel.add(bloodGroupCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(createStyledLabel("Age:"), gbc);
        gbc.gridx = 1; panel.add(ageField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(createStyledLabel("Contact:"), gbc);
        gbc.gridx = 1; panel.add(contactField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(createStyledLabel("Address:"), gbc);
        gbc.gridx = 1; panel.add(addressField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; panel.add(addButton, gbc);

        addButton.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Donor (Name, Blood_Group, Age, Contact, Address) VALUES (?, ?, ?, ?, ?)")) {
                stmt.setString(1, nameField.getText());
                stmt.setString(2, (String) bloodGroupCombo.getSelectedItem());
                stmt.setInt(3, Integer.parseInt(ageField.getText()));
                stmt.setString(4, contactField.getText());
                stmt.setString(5, addressField.getText());
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Donor added successfully!");
                nameField.setText("");
                ageField.setText("");
                contactField.setText("");
                addressField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding donor: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createBloodStockViewerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        bloodStockTable = new JTable(); // Store reference for refreshing
        styleTable(bloodStockTable);
        JScrollPane scrollPane = new JScrollPane(bloodStockTable);
        scrollPane.setBackground(PANEL_COLOR);
        JButton refreshButton = createStyledButton("Refresh");

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshButton, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadBloodStockData());

        loadBloodStockData(); // Load initially

        return panel;
    }

    private void loadBloodStockData() {
        if (bloodStockTable != null) {
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM Blood_Stock")) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                String[] columnNames = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    columnNames[i] = metaData.getColumnName(i + 1);
                }
                DefaultTableModel model = new DefaultTableModel(columnNames, 0);
                while (rs.next()) {
                    Object[] row = new Object[columnCount];
                    for (int i = 0; i < columnCount; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    model.addRow(row);
                }
                bloodStockTable.setModel(model);
                styleTable(bloodStockTable);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error loading blood stock: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadBloodStock(JTable table) {
        loadBloodStockData();
    }

    private void styleTable(JTable table) {
        table.setFont(DEFAULT_FONT);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(0x87, 0xce, 0xeb));
        table.setSelectionBackground(new Color(0xb3, 0xd9, 0xff));

        JTableHeader header = table.getTableHeader();
        header.setFont(DEFAULT_FONT);
        header.setBackground(TABLE_HEADER_COLOR);
        header.setForeground(Color.WHITE);

        // Alternate row colors
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW_COLOR);
                }
                return c;
            }
        });
    }

    private JPanel createHospitalRequestPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField hospitalIdField = createStyledTextField(20);
        JComboBox<String> bloodGroupCombo = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        bloodGroupCombo.setFont(DEFAULT_FONT);
        bloodGroupCombo.setBackground(Color.WHITE);
        JTextField unitsField = createStyledTextField(20);
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "Approved", "Rejected"});
        statusCombo.setFont(DEFAULT_FONT);
        statusCombo.setBackground(Color.WHITE);
        JButton addButton = createStyledButton("Add Request");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(createStyledLabel("Hospital ID:"), gbc);
        gbc.gridx = 1; panel.add(hospitalIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(createStyledLabel("Blood Group:"), gbc);
        gbc.gridx = 1; panel.add(bloodGroupCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(createStyledLabel("Units Required:"), gbc);
        gbc.gridx = 1; panel.add(unitsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(createStyledLabel("Status:"), gbc);
        gbc.gridx = 1; panel.add(statusCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; panel.add(addButton, gbc);

        addButton.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Request (Hospital_ID, Blood_Group, Units_Required, Status) VALUES (?, ?, ?, ?)")) {
                stmt.setInt(1, Integer.parseInt(hospitalIdField.getText()));
                stmt.setString(2, (String) bloodGroupCombo.getSelectedItem());
                stmt.setInt(3, Integer.parseInt(unitsField.getText()));
                stmt.setString(4, (String) statusCombo.getSelectedItem());
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Request added successfully!");

                // Refresh blood stock data if status is 'Approved'
                if ("Approved".equals((String) statusCombo.getSelectedItem())) {
                    loadBloodStockData();
                }

                hospitalIdField.setText("");
                unitsField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding request: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createDonationEntryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField donorIdField = createStyledTextField(20);
        JTextField bloodIdField = createStyledTextField(20);
        JTextField dateField = createStyledTextField(20);
        JButton recordButton = createStyledButton("Record Donation");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(createStyledLabel("Donor ID:"), gbc);
        gbc.gridx = 1; panel.add(donorIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(createStyledLabel("Blood ID:"), gbc);
        gbc.gridx = 1; panel.add(bloodIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(createStyledLabel("Donation Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; panel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; panel.add(recordButton, gbc);

        recordButton.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Donation (Donor_ID, Blood_ID, Donation_Date) VALUES (?, ?, ?)")) {
                stmt.setInt(1, Integer.parseInt(donorIdField.getText()));
                stmt.setInt(2, Integer.parseInt(bloodIdField.getText()));
                stmt.setDate(3, Date.valueOf(dateField.getText()));
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Donation recorded successfully!");
                donorIdField.setText("");
                bloodIdField.setText("");
                dateField.setText("");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error recording donation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createViewReportsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JButton donorsButton = createStyledButton("View All Donors");
        JButton hospitalsButton = createStyledButton("View All Hospitals");
        JButton requestsButton = createStyledButton("View All Requests");
        JButton stockButton = createStyledButton("View Available Stock");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(donorsButton, gbc);
        gbc.gridy = 1; panel.add(hospitalsButton, gbc);
        gbc.gridy = 2; panel.add(requestsButton, gbc);
        gbc.gridy = 3; panel.add(stockButton, gbc);

        donorsButton.addActionListener(e -> showReport("SELECT * FROM Donor", "All Donors"));
        hospitalsButton.addActionListener(e -> showReport("SELECT * FROM Hospital", "All Hospitals"));
        requestsButton.addActionListener(e -> showReport("SELECT * FROM Request", "All Requests"));
        stockButton.addActionListener(e -> showReport("SELECT * FROM Available_Stock", "Available Blood Stock"));

        return panel;
    }

    private void showReport(String query, String title) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            String[] columnNames = new String[columnCount];
            for (int i = 0; i < columnCount; i++) {
                columnNames[i] = metaData.getColumnName(i + 1);
            }
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
            JTable table = new JTable(model);
            styleTable(table);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setBackground(PANEL_COLOR);
            JOptionPane.showMessageDialog(this, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(DEFAULT_FONT);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x87, 0xce, 0xeb), 1),
            BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        return field;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(DEFAULT_FONT);
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_HOVER_COLOR);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_COLOR);
            }
        });
        return button;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(DEFAULT_FONT);
        label.setForeground(TEXT_COLOR);
        return label;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BloodBankApp().setVisible(true);
        });
    }
}