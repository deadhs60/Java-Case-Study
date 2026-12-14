package studentrecords;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentAppFrame extends JFrame {

    private final StudentRecordManager manager;
    private final DefaultTableModel tableModel;
    private final JTable studentTable;

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtDepartment;
    private JComboBox<Integer> cmbSemester;
    private JTextField txtGpa;
    private JTextField txtSearch;

    private JLabel lblTotalRecords;
    private JLabel lblAvgGpa;

    public StudentAppFrame(StudentRecordManager manager) {
        this.manager = manager;
        setTitle("Students Record Management System - Case Study 2");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        String[] columns = {"Student ID", "Full Name", "Department", "Semester", "GPA", "Grade"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(24);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildMainSplitPane(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        refreshTable(manager.getAllStudents());
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setBorder(new EmptyBorder(14, 18, 4, 18));

        JLabel title = new JLabel("Students Record Management Using Objects");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        lblTotalRecords = new JLabel("Total Students: 0");
        lblTotalRecords.setFont(new Font("SansSerif", Font.BOLD, 13));

        lblAvgGpa = new JLabel("Average GPA: 0.00");
        lblAvgGpa.setFont(new Font("SansSerif", Font.BOLD, 13));

        statsPanel.add(lblTotalRecords);
        statsPanel.add(lblAvgGpa);

        header.add(title, BorderLayout.WEST);
        header.add(statsPanel, BorderLayout.EAST);
        return header;
    }

    private JSplitPane buildMainSplitPane() {
        // Left: Search + Table
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBorder(new EmptyBorder(6, 18, 6, 8));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.add(new JLabel("Search (ID / Name / Dept / Sem):"), BorderLayout.WEST);
        txtSearch = new JTextField();
        txtSearch.addActionListener(e -> handleSearch());

        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> handleSearch());

        JButton btnReset = new JButton("Show All");
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable(manager.getAllStudents());
        });

        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBtns.add(btnSearch);
        searchBtns.add(btnReset);

        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);

        leftPanel.add(searchBar, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Right: Student Object Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(6, 8, 6, 18),
                BorderFactory.createTitledBorder("Student Object Details")
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtId = new JTextField();
        txtName = new JTextField();
        txtDepartment = new JTextField();
        cmbSemester = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8});
        txtGpa = new JTextField();

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Student ID (e.g., STU106):"), gbc);
        gbc.gridy = ++row;
        formPanel.add(txtId, gbc);

        gbc.gridy = ++row;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridy = ++row;
        formPanel.add(txtName, gbc);

        gbc.gridy = ++row;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridy = ++row;
        formPanel.add(txtDepartment, gbc);

        gbc.gridy = ++row;
        formPanel.add(new JLabel("Semester (1-8):"), gbc);
        gbc.gridy = ++row;
        formPanel.add(cmbSemester, gbc);

        gbc.gridy = ++row;
        formPanel.add(new JLabel("GPA (0.0 - 10.0):"), gbc);
        gbc.gridy = ++row;
        formPanel.add(txtGpa, gbc);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, formPanel);
        splitPane.setDividerLocation(540);
        return splitPane;
    }

    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        footer.setBorder(new EmptyBorder(0, 18, 10, 18));

        JButton btnClear = new JButton("Clear Form");
        btnClear.addActionListener(e -> clearForm());

        JButton btnAdd = new JButton("Add Student");
        btnAdd.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAdd.addActionListener(e -> handleAddStudent());

        JButton btnUpdate = new JButton("Update Selected");
        btnUpdate.addActionListener(e -> handleUpdateStudent());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.addActionListener(e -> handleDeleteStudent());

        footer.add(btnClear);
        footer.add(btnAdd);
        footer.add(btnUpdate);
        footer.add(btnDelete);
        return footer;
    }

    private Student buildStudentFromInputs() {
        String id = txtId.getText();
        String name = txtName.getText();
        String dept = txtDepartment.getText();
        int sem = (Integer) cmbSemester.getSelectedItem();

        double gpa;
        try {
            gpa = Double.parseDouble(txtGpa.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("GPA must be a valid decimal number (e.g., 8.50).");
        }

        return new Student(id, name, dept, sem, gpa);
    }

    private void handleAddStudent() {
        try {
            Student s = buildStudentFromInputs();
            if (!manager.addStudent(s)) {
                JOptionPane.showMessageDialog(
                        this,
                        "A student with ID '" + s.getId() + "' already exists.",
                        "Duplicate ID",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            refreshTable(manager.getAllStudents());
            clearForm();
            JOptionPane.showMessageDialog(this, "Student record added successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleUpdateStudent() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student row or enter a Student ID to update.", "No Student Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Student temp = buildStudentFromInputs();
            boolean updated = manager.updateStudent(
                    temp.getId(),
                    temp.getName(),
                    temp.getDepartment(),
                    temp.getSemester(),
                    temp.getGpa()
            );
            if (!updated) {
                JOptionPane.showMessageDialog(this, "No student found with ID '" + temp.getId() + "'.", "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshTable(manager.getAllStudents());
            JOptionPane.showMessageDialog(this, "Student record updated successfully.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleDeleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        String id = (selectedRow >= 0)
                ? tableModel.getValueAt(selectedRow, 0).toString()
                : txtId.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a student record to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete student record for ID '" + id.toUpperCase() + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            if (manager.deleteStudent(id)) {
                refreshTable(manager.getAllStudents());
                clearForm();
                JOptionPane.showMessageDialog(this, "Student record deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Student record not found.", "Not Found", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleSearch() {
        List<Student> results = manager.search(txtSearch.getText());
        refreshTable(results);
    }

    private void populateFormFromSelectedRow() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        Student s = manager.findById(id);
        if (s != null) {
            txtId.setText(s.getId());
            txtId.setEditable(false);
            txtName.setText(s.getName());
            txtDepartment.setText(s.getDepartment());
            cmbSemester.setSelectedItem(s.getSemester());
            txtGpa.setText(String.format("%.2f", s.getGpa()));
        }
    }

    private void clearForm() {
        studentTable.clearSelection();
        txtId.setEditable(true);
        txtId.setText("");
        txtName.setText("");
        txtDepartment.setText("");
        cmbSemester.setSelectedIndex(0);
        txtGpa.setText("");
    }

    private void refreshTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getDepartment(),
                    s.getSemester(),
                    String.format("%.2f", s.getGpa()),
                    s.getGrade()
            });
        }
        lblTotalRecords.setText("Total Students: " + manager.getTotalCount());
        lblAvgGpa.setText(String.format("Average GPA: %.2f", manager.getAverageGpa()));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            StudentRecordManager manager = new StudentRecordManager();
            StudentAppFrame frame = new StudentAppFrame(manager);
            frame.setVisible(true);
        });
    }
}