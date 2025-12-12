/**
 * MembersPanel.java
 * Panel for managing gym members with CRUD operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.Trainer;
import gym.service.MemberService;
import gym.service.MembershipPlanService;
import gym.service.TrainerService;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * MembersPanel - CRUD interface for member management
 * Demonstrates JTable with dynamic model and event handling
 */
public class MembersPanel extends JPanel {

    // =========================================================================
    // GUI COMPONENTS
    // =========================================================================

    private JTable membersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;

    // Form fields
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField dobField;
    private JComboBox<String> genderCombo;
    private JComboBox<MembershipPlan> planCombo;
    private JComboBox<Trainer> trainerCombo;
    private JTextArea notesArea;

    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private JButton refreshButton;

    // =========================================================================
    // SERVICES
    // =========================================================================

    private MemberService memberService;
    private MembershipPlanService planService;
    private TrainerService trainerService;

    // Currently selected member
    private Member selectedMember;

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    private static final String[] TABLE_COLUMNS = {
            "ID", "First Name", "Last Name", "Email", "Phone",
            "Plan", "Status", "Expiry Date"
    };

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    public MembersPanel() {
        memberService = new MemberService();
        planService = new MembershipPlanService();
        trainerService = new TrainerService();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        createComponents();
        layoutComponents();
        addEventListeners();
        loadData();
    }

    // =========================================================================
    // COMPONENT CREATION
    // =========================================================================

    private void createComponents() {
        // Table model (non-editable)
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Table
        membersTable = new JTable(tableModel);
        membersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        membersTable.setRowHeight(25);
        membersTable.getTableHeader().setReorderingAllowed(false);

        // Enable sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        membersTable.setRowSorter(sorter);

        // Search field
        searchField = new JTextField(20);
        searchField.setToolTipText("Search by name, email, or phone");

        // Status filter
        statusFilter = new JComboBox<>(new String[]{
                "All", "Active", "Inactive", "Expired", "Frozen"
        });

        // Form fields
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        emailField = new JTextField(15);
        phoneField = new JTextField(15);
        dobField = new JTextField(10);
        dobField.setToolTipText("Format: YYYY-MM-DD");

        genderCombo = new JComboBox<>(new String[]{"", "Male", "Female", "Other"});
        planCombo = new JComboBox<>();
        trainerCombo = new JComboBox<>();

        notesArea = new JTextArea(3, 20);
        notesArea.setLineWrap(true);

        // Buttons
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        refreshButton = new JButton("Refresh");

        // Initial button states
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    // =========================================================================
    // LAYOUT
    // =========================================================================

    private void layoutComponents() {
        // Top panel (search and filters)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Status:"));
        topPanel.add(statusFilter);
        topPanel.add(refreshButton);

        // Table panel
        JScrollPane tableScroll = new JScrollPane(membersTable);
        tableScroll.setPreferredSize(new Dimension(600, 300));

        // Form panel
        JPanel formPanel = createFormPanel();

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Right panel (form + buttons)
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));
        rightPanel.add(formPanel, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Main split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                tableScroll, rightPanel);
        splitPane.setDividerLocation(650);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("Member Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // First Name
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("First Name:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(firstNameField, gbc);

        // Last Name
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Last Name:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(lastNameField, gbc);

        // Email
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        // Phone
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        // Date of Birth
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dobField, gbc);

        // Gender
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        formPanel.add(genderCombo, gbc);

        // Plan
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Membership Plan:*"), gbc);
        gbc.gridx = 1;
        formPanel.add(planCombo, gbc);

        // Trainer
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Trainer:"), gbc);
        gbc.gridx = 1;
        formPanel.add(trainerCombo, gbc);

        // Notes
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(notesArea), gbc);

        return formPanel;
    }

    // =========================================================================
    // EVENT LISTENERS
    // =========================================================================

    private void addEventListeners() {
        // Table selection
        membersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = membersTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = membersTable.convertRowIndexToModel(selectedRow);
                    int memberId = (int) tableModel.getValueAt(modelRow, 0);
                    loadMemberToForm(memberId);
                }
            }
        });

        // Search field
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable();
            }
        });

        // Status filter
        statusFilter.addActionListener(e -> filterTable());

        // Add button
        addButton.addActionListener(e -> addMember());

        // Update button
        updateButton.addActionListener(e -> updateMember());

        // Delete button
        deleteButton.addActionListener(e -> deleteMember());

        // Clear button
        clearButton.addActionListener(e -> clearForm());

        // Refresh button
        refreshButton.addActionListener(e -> refreshData());
    }

    // =========================================================================
    // DATA OPERATIONS
    // =========================================================================

    public void loadData() {
        loadTableData();
        loadComboBoxes();
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        List<Member> members = memberService.getAllMembers();

        for (Member member : members) {
            tableModel.addRow(new Object[]{
                    member.getId(),
                    member.getFirstName(),
                    member.getLastName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getMembershipPlanName(),
                    member.getStatus(),
                    member.getExpiryDate() != null ?
                            member.getExpiryDate().format(DateTimeFormatter.ISO_DATE) : ""
            });
        }
    }

    private void loadComboBoxes() {
        // Load plans
        planCombo.removeAllItems();
        planCombo.addItem(null);
        for (MembershipPlan plan : planService.getActivePlans()) {
            planCombo.addItem(plan);
        }

        // Load trainers
        trainerCombo.removeAllItems();
        trainerCombo.addItem(null);
        for (Trainer trainer : trainerService.getActiveTrainers()) {
            trainerCombo.addItem(trainer);
        }
    }

    private void loadMemberToForm(int memberId) {
        selectedMember = memberService.getMemberById(memberId);
        if (selectedMember != null) {
            firstNameField.setText(selectedMember.getFirstName());
            lastNameField.setText(selectedMember.getLastName());
            emailField.setText(selectedMember.getEmail());
            phoneField.setText(selectedMember.getPhone());
            dobField.setText(selectedMember.getDateOfBirth() != null ?
                    selectedMember.getDateOfBirth().toString() : "");
            genderCombo.setSelectedItem(selectedMember.getGender());
            notesArea.setText(selectedMember.getNotes());

            // Select plan
            for (int i = 0; i < planCombo.getItemCount(); i++) {
                MembershipPlan plan = planCombo.getItemAt(i);
                if (plan != null && plan.getId() == selectedMember.getMembershipPlanId()) {
                    planCombo.setSelectedIndex(i);
                    break;
                }
            }

            // Select trainer
            if (selectedMember.getTrainerId() != null) {
                for (int i = 0; i < trainerCombo.getItemCount(); i++) {
                    Trainer trainer = trainerCombo.getItemAt(i);
                    if (trainer != null && trainer.getId() == selectedMember.getTrainerId()) {
                        trainerCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }

            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
        }
    }

    private void filterTable() {
        String searchText = searchField.getText().toLowerCase();
        String statusText = (String) statusFilter.getSelectedItem();

        TableRowSorter<DefaultTableModel> sorter =
                (TableRowSorter<DefaultTableModel>) membersTable.getRowSorter();

        RowFilter<DefaultTableModel, Object> filter = new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                boolean matchesSearch = searchText.isEmpty();
                boolean matchesStatus = "All".equals(statusText);

                if (!searchText.isEmpty()) {
                    for (int i = 1; i <= 4; i++) { // Check name, email, phone
                        String value = entry.getStringValue(i).toLowerCase();
                        if (value.contains(searchText)) {
                            matchesSearch = true;
                            break;
                        }
                    }
                }

                if (!"All".equals(statusText)) {
                    String status = entry.getStringValue(6);
                    matchesStatus = statusText.equalsIgnoreCase(status);
                }

                return matchesSearch && matchesStatus;
            }
        };

        sorter.setRowFilter(filter);
    }

    // =========================================================================
    // CRUD OPERATIONS
    // =========================================================================

    private void addMember() {
        if (!validateForm()) return;

        Member member = new Member();
        populateMemberFromForm(member);

        int id = memberService.createMember(member);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "Member added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add member.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMember() {
        if (selectedMember == null) return;
        if (!validateForm()) return;

        populateMemberFromForm(selectedMember);

        if (memberService.updateMember(selectedMember)) {
            JOptionPane.showMessageDialog(this, "Member updated successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update member.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember() {
        if (selectedMember == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this member?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (memberService.deleteMember(selectedMember.getId())) {
                JOptionPane.showMessageDialog(this, "Member deleted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete member.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populateMemberFromForm(Member member) {
        member.setFirstName(firstNameField.getText().trim());
        member.setLastName(lastNameField.getText().trim());
        member.setEmail(emailField.getText().trim());
        member.setPhone(phoneField.getText().trim());

        String dob = dobField.getText().trim();
        if (!dob.isEmpty() && InputValidator.isValidDate(dob)) {
            member.setDateOfBirth(LocalDate.parse(dob));
        }

        member.setGender((String) genderCombo.getSelectedItem());
        member.setNotes(notesArea.getText().trim());

        MembershipPlan selectedPlan = (MembershipPlan) planCombo.getSelectedItem();
        if (selectedPlan != null) {
            member.setMembershipPlanId(selectedPlan.getId());
        }

        Trainer selectedTrainer = (Trainer) trainerCombo.getSelectedItem();
        if (selectedTrainer != null) {
            member.setTrainerId(selectedTrainer.getId());
        }
    }

    private boolean validateForm() {
        if (!InputValidator.isValidName(firstNameField.getText())) {
            showValidationError("Please enter a valid first name.");
            firstNameField.requestFocus();
            return false;
        }

        if (!InputValidator.isValidName(lastNameField.getText())) {
            showValidationError("Please enter a valid last name.");
            lastNameField.requestFocus();
            return false;
        }

        if (!InputValidator.isValidEmailOrEmpty(emailField.getText())) {
            showValidationError("Please enter a valid email address.");
            emailField.requestFocus();
            return false;
        }

        if (planCombo.getSelectedItem() == null) {
            showValidationError("Please select a membership plan.");
            planCombo.requestFocus();
            return false;
        }

        return true;
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error",
                JOptionPane.WARNING_MESSAGE);
    }

    private void clearForm() {
        selectedMember = null;
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        dobField.setText("");
        genderCombo.setSelectedIndex(0);
        planCombo.setSelectedIndex(0);
        trainerCombo.setSelectedIndex(0);
        notesArea.setText("");
        membersTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void refreshData() {
        loadData();
        LoggerUtil.debug("Members panel data refreshed");
    }
}
