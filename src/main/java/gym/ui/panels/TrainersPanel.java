/**
 * TrainersPanel.java
 * Panel for managing trainers with CRUD operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.model.Trainer;
import gym.service.TrainerService;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * TrainersPanel - CRUD interface for trainer management
 */
public class TrainersPanel extends JPanel {

    private JTable trainersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    // Form fields
    private JTextField firstNameField, lastNameField, emailField, phoneField;
    private JTextField dobField, hireDateField, salaryField;
    private JComboBox<String> genderCombo, statusCombo;
    private JTextField specializationField;
    private JTextArea certificationArea, notesArea;

    private JButton addButton, updateButton, deleteButton, clearButton, refreshButton;

    private TrainerService trainerService;
    private Trainer selectedTrainer;

    private static final String[] TABLE_COLUMNS = {
            "ID", "Name", "Email", "Phone", "Specialization", "Salary", "Status"
    };

    public TrainersPanel() {
        trainerService = new TrainerService();
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        createComponents();
        layoutComponents();
        addEventListeners();
        loadData();
    }

    private void createComponents() {
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        trainersTable = new JTable(tableModel);
        trainersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        trainersTable.setRowHeight(25);

        searchField = new JTextField(20);

        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        emailField = new JTextField(15);
        phoneField = new JTextField(15);
        dobField = new JTextField(10);
        hireDateField = new JTextField(10);
        salaryField = new JTextField(10);
        specializationField = new JTextField(15);

        genderCombo = new JComboBox<>(new String[]{"", "Male", "Female", "Other"});
        statusCombo = new JComboBox<>(new String[]{"active", "inactive", "on_leave"});

        certificationArea = new JTextArea(2, 15);
        certificationArea.setLineWrap(true);
        notesArea = new JTextArea(2, 15);
        notesArea.setLineWrap(true);

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        refreshButton = new JButton("Refresh");

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void layoutComponents() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(refreshButton);

        JScrollPane tableScroll = new JScrollPane(trainersTable);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Trainer Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("First Name:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Last Name:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        formPanel.add(genderCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Specialization:"), gbc);
        gbc.gridx = 1;
        formPanel.add(specializationField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Salary ($):"), gbc);
        gbc.gridx = 1;
        formPanel.add(salaryField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Certifications:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(certificationArea), gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));
        rightPanel.add(formPanel, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                tableScroll, rightPanel);
        splitPane.setDividerLocation(600);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private void addEventListeners() {
        trainersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = trainersTable.getSelectedRow();
                if (row >= 0) {
                    int trainerId = (int) tableModel.getValueAt(row, 0);
                    loadTrainerToForm(trainerId);
                }
            }
        });

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                filterTable();
            }
        });

        addButton.addActionListener(e -> addTrainer());
        updateButton.addActionListener(e -> updateTrainer());
        deleteButton.addActionListener(e -> deleteTrainer());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refreshData());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Trainer> trainers = trainerService.getAllTrainers();

        for (Trainer trainer : trainers) {
            tableModel.addRow(new Object[]{
                    trainer.getId(),
                    trainer.getFullName(),
                    trainer.getEmail(),
                    trainer.getPhone(),
                    trainer.getSpecialization(),
                    trainer.getFormattedSalary(),
                    trainer.getStatus()
            });
        }
    }

    private void loadTrainerToForm(int trainerId) {
        selectedTrainer = trainerService.getTrainerById(trainerId);
        if (selectedTrainer != null) {
            firstNameField.setText(selectedTrainer.getFirstName());
            lastNameField.setText(selectedTrainer.getLastName());
            emailField.setText(selectedTrainer.getEmail());
            phoneField.setText(selectedTrainer.getPhone());
            genderCombo.setSelectedItem(selectedTrainer.getGender());
            specializationField.setText(selectedTrainer.getSpecialization());
            salaryField.setText(String.valueOf(selectedTrainer.getSalary()));
            statusCombo.setSelectedItem(selectedTrainer.getStatus());
            certificationArea.setText(selectedTrainer.getCertification());

            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
        }
    }

    private void filterTable() {
        String search = searchField.getText().toLowerCase();
        tableModel.setRowCount(0);

        List<Trainer> trainers = search.isEmpty() ?
                trainerService.getAllTrainers() :
                trainerService.searchTrainers(search);

        for (Trainer trainer : trainers) {
            tableModel.addRow(new Object[]{
                    trainer.getId(),
                    trainer.getFullName(),
                    trainer.getEmail(),
                    trainer.getPhone(),
                    trainer.getSpecialization(),
                    trainer.getFormattedSalary(),
                    trainer.getStatus()
            });
        }
    }

    private void addTrainer() {
        if (!validateForm()) return;

        Trainer trainer = new Trainer();
        populateTrainerFromForm(trainer);

        int id = trainerService.createTrainer(trainer);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "Trainer added successfully!");
            clearForm();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add trainer.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTrainer() {
        if (selectedTrainer == null) return;
        if (!validateForm()) return;

        populateTrainerFromForm(selectedTrainer);

        if (trainerService.updateTrainer(selectedTrainer)) {
            JOptionPane.showMessageDialog(this, "Trainer updated successfully!");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update trainer.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTrainer() {
        if (selectedTrainer == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this trainer?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (trainerService.deleteTrainer(selectedTrainer.getId())) {
                JOptionPane.showMessageDialog(this, "Trainer deleted successfully!");
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete trainer.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateTrainerFromForm(Trainer trainer) {
        trainer.setFirstName(firstNameField.getText().trim());
        trainer.setLastName(lastNameField.getText().trim());
        trainer.setEmail(emailField.getText().trim());
        trainer.setPhone(phoneField.getText().trim());
        trainer.setGender((String) genderCombo.getSelectedItem());
        trainer.setSpecialization(specializationField.getText().trim());
        trainer.setCertification(certificationArea.getText().trim());
        trainer.setStatus((String) statusCombo.getSelectedItem());

        String salaryStr = salaryField.getText().trim();
        if (!salaryStr.isEmpty() && InputValidator.isValidDouble(salaryStr)) {
            trainer.setSalary(Double.parseDouble(salaryStr));
        }
    }

    private boolean validateForm() {
        if (!InputValidator.isValidName(firstNameField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid first name.");
            firstNameField.requestFocus();
            return false;
        }

        if (!InputValidator.isValidName(lastNameField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid last name.");
            lastNameField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        selectedTrainer = null;
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        genderCombo.setSelectedIndex(0);
        specializationField.setText("");
        salaryField.setText("");
        statusCombo.setSelectedIndex(0);
        certificationArea.setText("");
        trainersTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void refreshData() {
        loadData();
        LoggerUtil.debug("Trainers panel data refreshed");
    }
}
