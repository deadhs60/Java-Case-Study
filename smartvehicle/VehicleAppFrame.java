package smartvehicle;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleAppFrame extends JFrame {

    private final VehicleFleetManager manager;
    private final DefaultTableModel tableModel;
    private final JTable vehicleTable;

    private JTextField txtId;
    private JTextField txtModel;
    private JTextField txtType;
    private JComboBox<String> cmbPowertrain;
    private JTextField txtMileage;
    private JTextField txtServiceInterval;
    private JTextField txtEnergy;
    private JComboBox<String> cmbStatus;
    private JTextField txtSearch;

    private JLabel lblTotalVehicles;
    private JLabel lblActiveVehicles;
    private JLabel lblAlertsCount;

    public VehicleAppFrame(VehicleFleetManager manager) {
        this.manager = manager;
        setTitle("Smart Vehicle Management System - Case Study 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 610);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        String[] columns = {
                "Vehicle ID", "Model Name", "Type", "Powertrain",
                "Mileage (km)", "Energy Level", "Status", "Smart Alert"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new JTable(tableModel);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        vehicleTable.setRowHeight(24);
        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildSplitPane(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        refreshTable(manager.getAllVehicles());
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setBorder(new EmptyBorder(14, 18, 4, 18));

        JLabel title = new JLabel("Smart Vehicle Management System");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        Font statFont = new Font("SansSerif", Font.BOLD, 13);

        lblTotalVehicles = new JLabel("Total Vehicles: 0");
        lblActiveVehicles = new JLabel("Active: 0");
        lblAlertsCount = new JLabel("Smart Alerts: 0");

        lblTotalVehicles.setFont(statFont);
        lblActiveVehicles.setFont(statFont);
        lblAlertsCount.setFont(statFont);

        stats.add(lblTotalVehicles);
        stats.add(lblActiveVehicles);
        stats.add(lblAlertsCount);

        header.add(title, BorderLayout.WEST);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JSplitPane buildSplitPane() {
        // Left: Search + Table
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBorder(new EmptyBorder(6, 18, 6, 8));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(new JLabel("Search (ID / Model / Type / Alert):"), BorderLayout.WEST);

        txtSearch = new JTextField();
        txtSearch.addActionListener(e -> handleSearch());

        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> handleSearch());

        JButton btnShowAll = new JButton("Show All");
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable(manager.getAllVehicles());
        });

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.add(btnSearch);
        searchBtns.add(btnShowAll);

        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);

        leftPanel.add(searchBar, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        // Right: Vehicle Object Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(6, 8, 6, 18),
                BorderFactory.createTitledBorder("Vehicle Object Details")
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtId = new JTextField();
        txtModel = new JTextField();
        txtType = new JTextField();
        cmbPowertrain = new JComboBox<>(new String[]{"Electric", "Fuel"});
        txtMileage = new JTextField();
        txtServiceInterval = new JTextField("15000");
        txtEnergy = new JTextField("100");
        cmbStatus = new JComboBox<>(new String[]{"Active", "Maintenance", "Inactive"});

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Vehicle ID (e.g., VEH106):"), gbc);
        gbc.gridy = ++row; formPanel.add(txtId, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Model Name:"), gbc);
        gbc.gridy = ++row; formPanel.add(txtModel, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Vehicle Type (SUV / Sedan / Truck):"), gbc);
        gbc.gridy = ++row; formPanel.add(txtType, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Powertrain:"), gbc);
        gbc.gridy = ++row; formPanel.add(cmbPowertrain, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Current Mileage (km):"), gbc);
        gbc.gridy = ++row; formPanel.add(txtMileage, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Service Interval (km):"), gbc);
        gbc.gridy = ++row; formPanel.add(txtServiceInterval, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Battery / Fuel Level (%):"), gbc);
        gbc.gridy = ++row; formPanel.add(txtEnergy, gbc);

        gbc.gridy = ++row; formPanel.add(new JLabel("Operational Status:"), gbc);
        gbc.gridy = ++row; formPanel.add(cmbStatus, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, formPanel);
        splitPane.setDividerLocation(590);
        return splitPane;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBorder(new EmptyBorder(0, 18, 10, 18));

        JButton btnClear = new JButton("Clear Form");
        btnClear.addActionListener(e -> clearForm());

        JButton btnLogTrip = new JButton("Simulate Trip");
        btnLogTrip.addActionListener(e -> handleSimulateTrip());

        JButton btnAdd = new JButton("Add Vehicle");
        btnAdd.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAdd.addActionListener(e -> handleAddVehicle());

        JButton btnUpdate = new JButton("Update Selected");
        btnUpdate.addActionListener(e -> handleUpdateVehicle());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.addActionListener(e -> handleDeleteVehicle());

        footer.add(btnClear);
        footer.add(btnLogTrip);
        footer.add(btnAdd);
        footer.add(btnUpdate);
        footer.add(btnDelete);
        return footer;
    }

    private Vehicle buildVehicleFromForm() {
        String id = txtId.getText();
        String model = txtModel.getText();
        String type = txtType.getText();
        boolean isElectric = "Electric".equals(cmbPowertrain.getSelectedItem());
        String status = (String) cmbStatus.getSelectedItem();

        double mileage;
        double serviceInterval;
        double energy;

        try {
            mileage = Double.parseDouble(txtMileage.getText().trim());
            serviceInterval = Double.parseDouble(txtServiceInterval.getText().trim());
            energy = Double.parseDouble(txtEnergy.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Mileage, service interval, and energy level must be valid numbers.");
        }

        if (isElectric) {
            return new ElectricVehicle(id, model, type, mileage, serviceInterval, status, energy);
        } else {
            return new FuelVehicle(id, model, type, mileage, serviceInterval, status, energy);
        }
    }

    private void handleAddVehicle() {
        try {
            Vehicle v = buildVehicleFromForm();
            if (!manager.addVehicle(v)) {
                JOptionPane.showMessageDialog(
                        this,
                        "A vehicle with ID '" + v.getVehicleId() + "' already exists.",
                        "Duplicate Vehicle ID",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            refreshTable(manager.getAllVehicles());
            clearForm();
            JOptionPane.showMessageDialog(this, "Vehicle added to fleet.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateVehicle() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a vehicle row or enter an ID to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Vehicle temp = buildVehicleFromForm();
            boolean isElectric = temp instanceof ElectricVehicle;
            double energy = isElectric
                    ? ((ElectricVehicle) temp).getBatteryPercent()
                    : ((FuelVehicle) temp).getFuelPercent();

            boolean updated = manager.updateVehicle(
                    temp.getVehicleId(),
                    temp.getModelName(),
                    temp.getVehicleType(),
                    temp.getMileageKm(),
                    temp.getServiceIntervalKm(),
                    temp.getStatus(),
                    isElectric,
                    energy
            );
            if (!updated) {
                JOptionPane.showMessageDialog(this, "Vehicle not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshTable(manager.getAllVehicles());
            JOptionPane.showMessageDialog(this, "Vehicle record updated.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteVehicle() {
        int row = vehicleTable.getSelectedRow();
        String id = (row >= 0)
                ? tableModel.getValueAt(row, 0).toString()
                : txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a vehicle to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete vehicle '" + id.toUpperCase() + "'?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION && manager.deleteVehicle(id)) {
            refreshTable(manager.getAllVehicles());
            clearForm();
            JOptionPane.showMessageDialog(this, "Vehicle removed.");
        }
    }

    private void handleSimulateTrip() {
        int row = vehicleTable.getSelectedRow();
        String id = (row >= 0)
                ? tableModel.getValueAt(row, 0).toString()
                : txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a vehicle first to simulate a trip.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Enter trip distance in km for " + id.toUpperCase() + ":");
        if (input == null || input.isBlank()) {
            return;
        }

        try {
            double km = Double.parseDouble(input.trim());
            if (!manager.logTrip(id, km)) {
                JOptionPane.showMessageDialog(this, "Vehicle not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshTable(manager.getAllVehicles());
            Vehicle updated = manager.findById(id);
            if (updated != null) {
                populateFormForVehicle(updated);
            }
            JOptionPane.showMessageDialog(this, "Trip logged (" + km + " km).");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric distance.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleSearch() {
        refreshTable(manager.search(txtSearch.getText()));
    }

    private void populateFormFromSelectedRow() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        Vehicle v = manager.findById(id);
        if (v != null) {
            populateFormForVehicle(v);
        }
    }

    private void populateFormForVehicle(Vehicle v) {
        txtId.setText(v.getVehicleId());
        txtId.setEditable(false);
        txtModel.setText(v.getModelName());
        txtType.setText(v.getVehicleType());
        txtMileage.setText(String.format("%.1f", v.getMileageKm()));
        txtServiceInterval.setText(String.format("%.1f", v.getServiceIntervalKm()));
        cmbStatus.setSelectedItem(v.getStatus());

        if (v instanceof ElectricVehicle ev) {
            cmbPowertrain.setSelectedItem("Electric");
            txtEnergy.setText(String.format("%.1f", ev.getBatteryPercent()));
        } else if (v instanceof FuelVehicle fv) {
            cmbPowertrain.setSelectedItem("Fuel");
            txtEnergy.setText(String.format("%.1f", fv.getFuelPercent()));
        }
    }

    private void clearForm() {
        vehicleTable.clearSelection();
        txtId.setEditable(true);
        txtId.setText("");
        txtModel.setText("");
        txtType.setText("");
        cmbPowertrain.setSelectedIndex(0);
        txtMileage.setText("");
        txtServiceInterval.setText("15000");
        txtEnergy.setText("100");
        cmbStatus.setSelectedIndex(0);
    }

    private void refreshTable(List<Vehicle> vehicles) {
        tableModel.setRowCount(0);
        for (Vehicle v : vehicles) {
            String powertrain = (v instanceof ElectricVehicle) ? "Electric" : "Fuel";
            tableModel.addRow(new Object[]{
                    v.getVehicleId(),
                    v.getModelName(),
                    v.getVehicleType(),
                    powertrain,
                    String.format("%.1f", v.getMileageKm()),
                    v.getPowerSummary(),
                    v.getStatus(),
                    v.getSmartAlert()
            });
        }
        lblTotalVehicles.setText("Total Vehicles: " + manager.getTotalCount());
        lblActiveVehicles.setText("Active: " + manager.getActiveCount());
        lblAlertsCount.setText("Smart Alerts: " + manager.getAlertCount());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            VehicleFleetManager manager = new VehicleFleetManager();
            VehicleAppFrame frame = new VehicleAppFrame(manager);
            frame.setVisible(true);
        });
    }
}