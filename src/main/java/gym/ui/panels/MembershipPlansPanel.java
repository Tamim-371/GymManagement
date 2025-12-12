/**
 * MembershipPlansPanel.java
 * Panel for managing membership plans with CRUD operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.model.MembershipPlan;
import gym.service.MembershipPlanService;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * MembershipPlansPanel - CRUD interface for membership plan management
 */
public class MembershipPlansPanel extends JPanel {

    private JTable plansTable;
    private DefaultTableModel tableModel;

    // Form fields
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JSpinner durationSpinner;
    private JTextField priceField;
    private JTextArea featuresArea;
    private JSpinner freezeDaysSpinner;
    private JSpinner guestPassesSpinner;
    private JComboBox<String> statusCombo;

    // Buttons
    private JButton addButton, updateButton, deleteButton, clearButton;

    private MembershipPlanService planService;
    private MembershipPlan selectedPlan;

    private static final String[] TABLE_COLUMNS = {
            "ID", "Name", "Duration", "Price", "Features", "Status"
    };

    public MembershipPlansPanel() {
        planService = new MembershipPlanService();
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

        plansTable = new JTable(tableModel);
        plansTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        plansTable.setRowHeight(25);

        nameField = new JTextField(20);
        descriptionArea = new JTextArea(2, 20);
        descriptionArea.setLineWrap(true);
        durationSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
        priceField = new JTextField(10);
        featuresArea = new JTextArea(3, 20);
        featuresArea.setLineWrap(true);
        freezeDaysSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 90, 1));
        guestPassesSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 50, 1));
        statusCombo = new JComboBox<>(new String[]{"active", "inactive"});

        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void layoutComponents() {
        JScrollPane tableScroll = new JScrollPane(plansTable);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Plan Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Name:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Duration (months):*"), gbc);
        gbc.gridx = 1;
        formPanel.add(durationSpinner, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Price ($):*"), gbc);
        gbc.gridx = 1;
        formPanel.add(priceField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Features:"), gbc);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(featuresArea), gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Max Freeze Days:"), gbc);
        gbc.gridx = 1;
        formPanel.add(freezeDaysSpinner, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Guest Passes:"), gbc);
        gbc.gridx = 1;
        formPanel.add(guestPassesSpinner, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusCombo, gbc);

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
        splitPane.setDividerLocation(550);

        add(splitPane, BorderLayout.CENTER);
    }

    private void addEventListeners() {
        plansTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = plansTable.getSelectedRow();
                if (row >= 0) {
                    int planId = (int) tableModel.getValueAt(row, 0);
                    loadPlanToForm(planId);
                }
            }
        });

        addButton.addActionListener(e -> addPlan());
        updateButton.addActionListener(e -> updatePlan());
        deleteButton.addActionListener(e -> deletePlan());
        clearButton.addActionListener(e -> clearForm());
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<MembershipPlan> plans = planService.getAllPlans();

        for (MembershipPlan plan : plans) {
            tableModel.addRow(new Object[]{
                    plan.getId(),
                    plan.getName(),
                    plan.getDurationMonths() + " months",
                    plan.getFormattedPrice(),
                    plan.getFeatures(),
                    plan.getStatus()
            });
        }
    }

    private void loadPlanToForm(int planId) {
        selectedPlan = planService.getPlanById(planId);
        if (selectedPlan != null) {
            nameField.setText(selectedPlan.getName());
            descriptionArea.setText(selectedPlan.getDescription());
            durationSpinner.setValue(selectedPlan.getDurationMonths());
            priceField.setText(String.valueOf(selectedPlan.getPrice()));
            featuresArea.setText(selectedPlan.getFeatures());
            freezeDaysSpinner.setValue(selectedPlan.getMaxFreezeDays());
            guestPassesSpinner.setValue(selectedPlan.getGuestPasses());
            statusCombo.setSelectedItem(selectedPlan.getStatus());

            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
        }
    }

    private void addPlan() {
        if (!validateForm()) return;

        MembershipPlan plan = new MembershipPlan();
        populatePlanFromForm(plan);

        int id = planService.createPlan(plan);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "Plan added successfully!");
            clearForm();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add plan.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePlan() {
        if (selectedPlan == null) return;
        if (!validateForm()) return;

        populatePlanFromForm(selectedPlan);

        if (planService.updatePlan(selectedPlan)) {
            JOptionPane.showMessageDialog(this, "Plan updated successfully!");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update plan.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePlan() {
        if (selectedPlan == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this plan?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (planService.deletePlan(selectedPlan.getId())) {
                JOptionPane.showMessageDialog(this, "Plan deleted successfully!");
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete plan.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populatePlanFromForm(MembershipPlan plan) {
        plan.setName(nameField.getText().trim());
        plan.setDescription(descriptionArea.getText().trim());
        plan.setDurationMonths((int) durationSpinner.getValue());
        plan.setPrice(Double.parseDouble(priceField.getText().trim()));
        plan.setFeatures(featuresArea.getText().trim());
        plan.setMaxFreezeDays((int) freezeDaysSpinner.getValue());
        plan.setGuestPasses((int) guestPassesSpinner.getValue());
        plan.setStatus((String) statusCombo.getSelectedItem());
    }

    private boolean validateForm() {
        if (InputValidator.isNullOrEmpty(nameField.getText())) {
            JOptionPane.showMessageDialog(this, "Plan name is required.");
            nameField.requestFocus();
            return false;
        }

        if (!InputValidator.isValidPositiveDouble(priceField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price.");
            priceField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        selectedPlan = null;
        nameField.setText("");
        descriptionArea.setText("");
        durationSpinner.setValue(1);
        priceField.setText("");
        featuresArea.setText("");
        freezeDaysSpinner.setValue(0);
        guestPassesSpinner.setValue(0);
        statusCombo.setSelectedIndex(0);
        plansTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void refreshData() {
        loadData();
        LoggerUtil.debug("Plans panel data refreshed");
    }
}
