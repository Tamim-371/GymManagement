/**
 * CheckInPanel.java
 * Panel for member check-in/check-out operations
 *
 * @author Gym Management System Team
 * @version 1.0
 */
package gym.ui.panels;

import gym.model.CheckIn;
import gym.model.Member;
import gym.service.CheckInService;
import gym.service.MemberService;
import gym.util.LoggerUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * CheckInPanel - Interface for check-in/check-out management
 */
public class CheckInPanel extends JPanel {

    private JTable checkInsTable;
    private JTable currentlyInTable;
    private DefaultTableModel checkInsTableModel;
    private DefaultTableModel currentlyInTableModel;

    private JComboBox<Member> memberCombo;
    private JLabel inGymCountLabel;
    private JLabel todaysCheckInsLabel;

    private JButton checkInButton, checkOutButton, refreshButton;

    private CheckInService checkInService;
    private MemberService memberService;

    private static final String[] CHECKINS_COLUMNS = {
            "ID", "Member", "Check In", "Check Out", "Duration"
    };

    private static final String[] CURRENTLY_IN_COLUMNS = {
            "ID", "Member", "Check In Time", "Duration"
    };

    public CheckInPanel() {
        checkInService = new CheckInService();
        memberService = new MemberService();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        createComponents();
        layoutComponents();
        addEventListeners();
        loadData();
    }

    private void createComponents() {
        // Check-ins table
        checkInsTableModel = new DefaultTableModel(CHECKINS_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        checkInsTable = new JTable(checkInsTableModel);
        checkInsTable.setRowHeight(25);

        // Currently in table
        currentlyInTableModel = new DefaultTableModel(CURRENTLY_IN_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        currentlyInTable = new JTable(currentlyInTableModel);
        currentlyInTable.setRowHeight(25);
        currentlyInTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        memberCombo = new JComboBox<>();

        inGymCountLabel = new JLabel("0");
        inGymCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        inGymCountLabel.setForeground(new Color(41, 128, 185));

        todaysCheckInsLabel = new JLabel("0");
        todaysCheckInsLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        checkInButton = new JButton("Check In");
        checkInButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkInButton.setBackground(new Color(39, 174, 96));
        checkInButton.setForeground(Color.WHITE);

        checkOutButton = new JButton("Check Out Selected");
        checkOutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkOutButton.setBackground(new Color(231, 76, 60));
        checkOutButton.setForeground(Color.WHITE);

        refreshButton = new JButton("Refresh");
    }

    private void layoutComponents() {
        // Top panel - Stats
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        statsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inGymCard = createStatCard("Currently In Gym", inGymCountLabel);
        JPanel todaysCard = createStatCard("Today's Check-ins", todaysCheckInsLabel);

        statsPanel.add(inGymCard);
        statsPanel.add(todaysCard);

        // Check-in form
        JPanel checkInPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        checkInPanel.setBorder(new TitledBorder("Quick Check-In"));
        checkInPanel.add(new JLabel("Select Member:"));
        memberCombo.setPreferredSize(new Dimension(250, 30));
        checkInPanel.add(memberCombo);
        checkInPanel.add(checkInButton);
        checkInPanel.add(refreshButton);

        // Currently in gym panel
        JPanel currentlyInPanel = new JPanel(new BorderLayout(5, 5));
        currentlyInPanel.setBorder(new TitledBorder("Currently In Gym"));

        JPanel checkOutPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        checkOutPanel.add(checkOutButton);

        currentlyInPanel.add(new JScrollPane(currentlyInTable), BorderLayout.CENTER);
        currentlyInPanel.add(checkOutPanel, BorderLayout.SOUTH);

        // Today's check-ins panel
        JPanel todaysPanel = new JPanel(new BorderLayout());
        todaysPanel.setBorder(new TitledBorder("Today's Check-ins"));
        todaysPanel.add(new JScrollPane(checkInsTable), BorderLayout.CENTER);

        // Split pane for tables
        JSplitPane tablesSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                currentlyInPanel, todaysPanel);
        tablesSplit.setDividerLocation(450);

        // Top section
        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(statsPanel, BorderLayout.NORTH);
        topSection.add(checkInPanel, BorderLayout.CENTER);

        add(topSection, BorderLayout.NORTH);
        add(tablesSplit, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                new EmptyBorder(20, 30, 20, 30)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);

        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void addEventListeners() {
        checkInButton.addActionListener(e -> performCheckIn());
        checkOutButton.addActionListener(e -> performCheckOut());
        refreshButton.addActionListener(e -> refreshData());
    }

    private void loadData() {
        loadMemberCombo();
        loadCurrentlyInTable();
        loadTodaysCheckIns();
        updateStats();
    }

    private void loadMemberCombo() {
        memberCombo.removeAllItems();
        memberCombo.addItem(null);

        for (Member member : memberService.getActiveMembers()) {
            // Only show members not currently checked in
            if (!checkInService.isCheckedIn(member.getId())) {
                memberCombo.addItem(member);
            }
        }
    }

    private void loadCurrentlyInTable() {
        currentlyInTableModel.setRowCount(0);
        List<CheckIn> currentlyIn = checkInService.getCurrentlyCheckedIn();

        for (CheckIn checkIn : currentlyIn) {
            currentlyInTableModel.addRow(new Object[]{
                    checkIn.getId(),
                    checkIn.getMemberName(),
                    checkIn.getFormattedCheckInTime(),
                    checkIn.getFormattedDuration()
            });
        }
    }

    private void loadTodaysCheckIns() {
        checkInsTableModel.setRowCount(0);
        List<CheckIn> todaysCheckIns = checkInService.getTodaysCheckIns();

        for (CheckIn checkIn : todaysCheckIns) {
            checkInsTableModel.addRow(new Object[]{
                    checkIn.getId(),
                    checkIn.getMemberName(),
                    checkIn.getFormattedCheckInTime(),
                    checkIn.getFormattedCheckOutTime(),
                    checkIn.getFormattedDuration()
            });
        }
    }

    private void updateStats() {
        inGymCountLabel.setText(String.valueOf(checkInService.getCurrentGymCount()));
        todaysCheckInsLabel.setText(String.valueOf(checkInService.getTodaysCheckInCount()));
    }

    private void performCheckIn() {
        Member selectedMember = (Member) memberCombo.getSelectedItem();

        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this, "Please select a member.",
                    "Check-In", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CheckIn checkIn = checkInService.checkIn(selectedMember.getId());

        if (checkIn != null) {
            JOptionPane.showMessageDialog(this,
                    selectedMember.getFullName() + " checked in successfully!",
                    "Check-In", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Check-in failed. Member may already be checked in or membership expired.",
                    "Check-In Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performCheckOut() {
        int selectedRow = currentlyInTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a member to check out.",
                    "Check-Out", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int checkInId = (int) currentlyInTableModel.getValueAt(selectedRow, 0);
        String memberName = (String) currentlyInTableModel.getValueAt(selectedRow, 1);

        // Get member ID from the check-in record
        List<CheckIn> currentlyIn = checkInService.getCurrentlyCheckedIn();
        int memberId = -1;
        for (CheckIn ci : currentlyIn) {
            if (ci.getId() == checkInId) {
                memberId = ci.getMemberId();
                break;
            }
        }

        if (memberId > 0) {
            CheckIn checkIn = checkInService.checkOut(memberId);

            if (checkIn != null) {
                JOptionPane.showMessageDialog(this,
                        memberName + " checked out. Duration: " + checkIn.getFormattedDuration(),
                        "Check-Out", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Check-out failed.",
                        "Check-Out Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        loadData();
        LoggerUtil.debug("Check-in panel data refreshed");
    }
}
