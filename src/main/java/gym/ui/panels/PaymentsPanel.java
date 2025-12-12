/**
 * PaymentsPanel.java
 * Panel for managing payments with CRUD operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.model.Member;
import gym.model.Payment;
import gym.service.MemberService;
import gym.service.PaymentService;
import gym.util.InputValidator;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * PaymentsPanel - CRUD interface for payment management
 */
public class PaymentsPanel extends JPanel {

    private JTable paymentsTable;
    private DefaultTableModel tableModel;

    // Form fields
    private JComboBox<Member> memberCombo;
    private JTextField amountField;
    private JComboBox<String> methodCombo;
    private JTextField descriptionField;
    private JComboBox<String> statusCombo;

    // Summary labels
    private JLabel totalRevenueLabel;
    private JLabel monthlyRevenueLabel;
    private JLabel todaysRevenueLabel;

    private JButton addButton, updateButton, deleteButton, clearButton, refreshButton;

    private PaymentService paymentService;
    private MemberService memberService;
    private Payment selectedPayment;

    private static final String[] TABLE_COLUMNS = {
            "ID", "Member", "Amount", "Date", "Method", "Description", "Status"
    };

    private static final String[] PAYMENT_METHODS = {
            "cash", "credit_card", "debit_card", "bank_transfer", "online"
    };

    public PaymentsPanel() {
        paymentService = new PaymentService();
        memberService = new MemberService();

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

        paymentsTable = new JTable(tableModel);
        paymentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        paymentsTable.setRowHeight(25);

        memberCombo = new JComboBox<>();
        amountField = new JTextField(10);
        methodCombo = new JComboBox<>(PAYMENT_METHODS);
        descriptionField = new JTextField(20);
        statusCombo = new JComboBox<>(new String[]{"completed", "pending", "failed", "refunded"});

        totalRevenueLabel = new JLabel("$0.00");
        monthlyRevenueLabel = new JLabel("$0.00");
        todaysRevenueLabel = new JLabel("$0.00");

        addButton = new JButton("Add Payment");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        refreshButton = new JButton("Refresh");

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void layoutComponents() {
        // Summary panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        summaryPanel.setBorder(new TitledBorder("Revenue Summary"));

        summaryPanel.add(createSummaryCard("Total Revenue", totalRevenueLabel));
        summaryPanel.add(createSummaryCard("This Month", monthlyRevenueLabel));
        summaryPanel.add(createSummaryCard("Today", todaysRevenueLabel));

        // Table panel
        JScrollPane tableScroll = new JScrollPane(paymentsTable);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new TitledBorder("New Payment"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Member:*"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(memberCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Amount ($):*"), gbc);
        gbc.gridx = 1;
        formPanel.add(amountField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Method:"), gbc);
        gbc.gridx = 1;
        formPanel.add(methodCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(descriptionField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // Right panel
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));
        rightPanel.add(formPanel, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Main layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(summaryPanel, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                tableScroll, rightPanel);
        splitPane.setDividerLocation(650);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(new EmptyBorder(10, 15, 10, 15));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(new Color(39, 174, 96));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void addEventListeners() {
        paymentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = paymentsTable.getSelectedRow();
                if (row >= 0) {
                    int paymentId = (int) tableModel.getValueAt(row, 0);
                    loadPaymentToForm(paymentId);
                }
            }
        });

        addButton.addActionListener(e -> addPayment());
        updateButton.addActionListener(e -> updatePayment());
        deleteButton.addActionListener(e -> deletePayment());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refreshData());
    }

    private void loadData() {
        loadTableData();
        loadMemberCombo();
        updateSummary();
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        List<Payment> payments = paymentService.getAllPayments();

        for (Payment payment : payments) {
            tableModel.addRow(new Object[]{
                    payment.getId(),
                    payment.getMemberName(),
                    payment.getFormattedAmount(),
                    payment.getFormattedPaymentDate(),
                    payment.getPaymentMethodDisplay(),
                    payment.getDescription(),
                    payment.getStatus()
            });
        }
    }

    private void loadMemberCombo() {
        memberCombo.removeAllItems();
        memberCombo.addItem(null);
        for (Member member : memberService.getActiveMembers()) {
            memberCombo.addItem(member);
        }
    }

    private void updateSummary() {
        totalRevenueLabel.setText(String.format("$%.2f", paymentService.getTotalRevenue()));
        monthlyRevenueLabel.setText(String.format("$%.2f", paymentService.getThisMonthsRevenue()));
        todaysRevenueLabel.setText(String.format("$%.2f", paymentService.getTodaysRevenue()));
    }

    private void loadPaymentToForm(int paymentId) {
        selectedPayment = paymentService.getPaymentById(paymentId);
        if (selectedPayment != null) {
            // Find and select member
            for (int i = 0; i < memberCombo.getItemCount(); i++) {
                Member m = memberCombo.getItemAt(i);
                if (m != null && m.getId() == selectedPayment.getMemberId()) {
                    memberCombo.setSelectedIndex(i);
                    break;
                }
            }

            amountField.setText(String.valueOf(selectedPayment.getAmount()));
            methodCombo.setSelectedItem(selectedPayment.getPaymentMethod());
            descriptionField.setText(selectedPayment.getDescription());
            statusCombo.setSelectedItem(selectedPayment.getStatus());

            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
        }
    }

    private void addPayment() {
        if (!validateForm()) return;

        Payment payment = new Payment();
        populatePaymentFromForm(payment);

        int id = paymentService.createPayment(payment);
        if (id > 0) {
            JOptionPane.showMessageDialog(this, "Payment recorded successfully!");
            clearForm();
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to record payment.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePayment() {
        if (selectedPayment == null) return;
        if (!validateForm()) return;

        populatePaymentFromForm(selectedPayment);

        if (paymentService.updatePayment(selectedPayment)) {
            JOptionPane.showMessageDialog(this, "Payment updated successfully!");
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update payment.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePayment() {
        if (selectedPayment == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this payment?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (paymentService.deletePayment(selectedPayment.getId())) {
                JOptionPane.showMessageDialog(this, "Payment deleted successfully!");
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete payment.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void populatePaymentFromForm(Payment payment) {
        Member selectedMember = (Member) memberCombo.getSelectedItem();
        if (selectedMember != null) {
            payment.setMemberId(selectedMember.getId());
        }

        payment.setAmount(Double.parseDouble(amountField.getText().trim()));
        payment.setPaymentMethod((String) methodCombo.getSelectedItem());
        payment.setDescription(descriptionField.getText().trim());
        payment.setStatus((String) statusCombo.getSelectedItem());
    }

    private boolean validateForm() {
        if (memberCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a member.");
            memberCombo.requestFocus();
            return false;
        }

        if (!InputValidator.isValidPositiveDouble(amountField.getText())) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
            amountField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearForm() {
        selectedPayment = null;
        memberCombo.setSelectedIndex(0);
        amountField.setText("");
        methodCombo.setSelectedIndex(0);
        descriptionField.setText("");
        statusCombo.setSelectedIndex(0);
        paymentsTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    public void refreshData() {
        loadData();
        LoggerUtil.debug("Payments panel data refreshed");
    }
}
