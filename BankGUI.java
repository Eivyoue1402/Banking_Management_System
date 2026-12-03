package banking.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import banking.exception.AccountNotFoundException;
import banking.exception.BankOperationException;
import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Account;
import banking.model.Customer;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import banking.service.BankManager;
import banking.storage.DatabaseConfig;
import banking.storage.PostgresBankStorage;

/**
 * Java Swing Graphical User Interface for the Banking Management System.
 * Provides tabs for Accounts & Details, Create Account, Deposit & Withdraw,
 * Transfer Money, and Transaction History.
 */
public class BankGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    // Color Palette
    private static final Color NAVY = new Color(24, 52, 92);
    private static final Color NAVY_LIGHT = new Color(39, 76, 128);
    private static final Color BG_LIGHT = new Color(244, 246, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_GRAY = new Color(216, 222, 232);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_GREEN = new Color(22, 163, 74);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_TEAL = new Color(13, 148, 136);

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    private static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 12);
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font KPI_VALUE_FONT = new Font("SansSerif", Font.BOLD, 22);
    private static final Font MONO_FONT = new Font("Monospaced", Font.PLAIN, 12);

    private final BankManager bankManager;

    // Header KPI & Storage Labels
    private JLabel storageStatusLabel;
    private JLabel totalAccountsValueLabel;
    private JLabel totalBalanceValueLabel;
    private JLabel totalTransactionsValueLabel;

    // Tabs
    private JTabbedPane tabbedPane;

    // Tab 1: Accounts & Details
    private JTextField accountSearchField;
    private DefaultTableModel accountsTableModel;
    private JTable accountsTable;
    private JTextArea accountDetailsArea;
    private JButton applyInterestBtn;

    // Tab 2: Create Account
    private JTextField fullNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField addressField;
    private JComboBox<String> accountTypeCombo;
    private JTextField initialDepositField;

    // Tab 3: Deposit & Withdraw
    private JComboBox<String> dwAccountCombo;
    private JLabel dwAccountInfoLabel;
    private JTextField dwAmountField;
    private JTextField dwDescriptionField;
    private JTextArea dwReceiptArea;

    // Tab 4: Transfer Money
    private JComboBox<String> transferFromCombo;
    private JComboBox<String> transferToCombo;
    private JLabel transferFromInfoLabel;
    private JLabel transferToInfoLabel;
    private JTextField transferAmountField;
    private JTextField transferNoteField;
    private JTextArea transferReceiptArea;

    // Tab 5: Transaction History
    private JComboBox<String> historyAccountFilterCombo;
    private JComboBox<String> historyTypeFilterCombo;
    private DefaultTableModel historyTableModel;
    private JTable historyTable;

    public BankGUI(BankManager bankManager) {
        this.bankManager = bankManager;
        initFrame();
        initComponents();
        refreshAllData();
    }

    private void initFrame() {
        setTitle("Group 3 — Banking Management System (Educational Simulation)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
        setLayout(new BorderLayout(0, 0));
    }

    private void initComponents() {
        add(buildHeaderPanel(), BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setBackground(BG_LIGHT);
        centerWrapper.setBorder(new EmptyBorder(12, 16, 16, 16));

        centerWrapper.add(buildKpiStrip(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("Accounts & Details", buildAccountsTab());
        tabbedPane.addTab("Create Account", buildCreateAccountTab());
        tabbedPane.addTab("Deposit & Withdraw", buildDepositWithdrawTab());
        tabbedPane.addTab("Transfer Money", buildTransferTab());
        tabbedPane.addTab("Transaction History", buildHistoryTab());

        centerWrapper.add(tabbedPane, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);

        JLabel title = new JLabel("Banking Management System");
        title.setFont(TITLE_FONT);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Group 3 — Java OOP Educational Simulation (Encapsulation, Inheritance, Polymorphism & Persistence)");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(new Color(203, 213, 225));

        left.add(title);
        left.add(subtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        right.setOpaque(false);

        storageStatusLabel = new JLabel("DB: Checking...");
        storageStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        storageStatusLabel.setForeground(Color.WHITE);
        storageStatusLabel.setOpaque(true);
        storageStatusLabel.setBackground(ACCENT_GREEN);
        storageStatusLabel.setBorder(new EmptyBorder(6, 10, 6, 10));

        JButton dbSettingsBtn = createStyledButton("DB Settings", NAVY_LIGHT, Color.WHITE);
        dbSettingsBtn.addActionListener(e -> handleDatabaseSettings());

        JButton saveBtn = createStyledButton("Sync / Save", NAVY_LIGHT, Color.WHITE);
        saveBtn.addActionListener(e -> handleManualSave());

        right.add(storageStatusLabel);
        right.add(dbSettingsBtn);
        right.add(saveBtn);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildKpiStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 3, 12, 0));
        strip.setOpaque(false);

        totalAccountsValueLabel = new JLabel("0");
        totalBalanceValueLabel = new JLabel("$0.00");
        totalTransactionsValueLabel = new JLabel("0");

        strip.add(createKpiCard("Total Accounts", totalAccountsValueLabel, ACCENT_BLUE));
        strip.add(createKpiCard("Total Bank Balance", totalBalanceValueLabel, ACCENT_GREEN));
        strip.add(createKpiCard("Recorded Transactions", totalTransactionsValueLabel, ACCENT_TEAL));
        return strip;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_GRAY, 1),
                        new EmptyBorder(10, 14, 10, 14))));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(SUBTITLE_FONT);
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(KPI_VALUE_FONT);
        valueLabel.setForeground(TEXT_DARK);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // =========================================================================
    // TAB 1: ACCOUNTS & DETAILS
    // =========================================================================
    private JPanel buildAccountsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Search & Action Toolbar
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBackground(CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(8, 12, 8, 12)));

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        JLabel searchLbl = new JLabel("Search Account / Customer:");
        searchLbl.setFont(LABEL_FONT);
        accountSearchField = new JTextField(24);
        accountSearchField.setFont(BODY_FONT);
        accountSearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshAccountsTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshAccountsTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshAccountsTable(); }
        });
        searchLeft.add(searchLbl);
        searchLeft.add(accountSearchField);

        JPanel actionsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsRight.setOpaque(false);
        JButton checkBalanceBtn = createStyledButton("Check Balance", ACCENT_BLUE, Color.WHITE);
        checkBalanceBtn.addActionListener(e -> handleCheckBalanceSelected());
        JButton refreshBtn = createStyledButton("Refresh", NAVY_LIGHT, Color.WHITE);
        refreshBtn.addActionListener(e -> refreshAllData());
        actionsRight.add(checkBalanceBtn);
        actionsRight.add(refreshBtn);

        topBar.add(searchLeft, BorderLayout.WEST);
        topBar.add(actionsRight, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Accounts Table
        String[] columns = {"Account #", "Type", "Customer Name", "Phone", "Balance ($)", "Account Policy"};
        accountsTableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        accountsTable = new JTable(accountsTableModel);
        accountsTable.setFont(BODY_FONT);
        accountsTable.setRowHeight(28);
        accountsTable.getTableHeader().setFont(LABEL_FONT);
        accountsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedAccountDetails();
            }
        });

        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        accountsTable.getColumnModel().getColumn(4).setCellRenderer(rightAlign);

        JScrollPane tableScroll = new JScrollPane(accountsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1));

        // Account Details Card
        JPanel detailsCard = new JPanel(new BorderLayout(8, 8));
        detailsCard.setBackground(CARD_BG);
        detailsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel detailsTitle = new JLabel("Selected Account Details");
        detailsTitle.setFont(SECTION_FONT);
        detailsTitle.setForeground(NAVY);

        accountDetailsArea = new JTextArea();
        accountDetailsArea.setEditable(false);
        accountDetailsArea.setFont(MONO_FONT);
        accountDetailsArea.setBackground(new Color(248, 250, 252));
        accountDetailsArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        accountDetailsArea.setText("Select an account from the table above to inspect full details.");

        JPanel detailBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        detailBtns.setOpaque(false);

        applyInterestBtn = createStyledButton("Apply Interest (Savings)", ACCENT_GREEN, Color.WHITE);
        applyInterestBtn.setEnabled(false);
        applyInterestBtn.addActionListener(e -> handleApplyInterestSelected());

        JButton viewHistoryBtn = createStyledButton("View Account History", ACCENT_TEAL, Color.WHITE);
        viewHistoryBtn.addActionListener(e -> handleOpenSelectedHistory());

        detailBtns.add(applyInterestBtn);
        detailBtns.add(viewHistoryBtn);

        detailsCard.add(detailsTitle, BorderLayout.NORTH);
        detailsCard.add(new JScrollPane(accountDetailsArea), BorderLayout.CENTER);
        detailsCard.add(detailBtns, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailsCard);
        splitPane.setResizeWeight(0.58);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);

        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // TAB 2: CREATE ACCOUNT
    // =========================================================================
    private JPanel buildCreateAccountTab() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_LIGHT);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(580, 440));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel title = new JLabel("Open New Bank Account");
        title.setFont(SECTION_FONT);
        title.setForeground(NAVY);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fullNameField = new JTextField(22);
        phoneField = new JTextField(22);
        emailField = new JTextField(22);
        addressField = new JTextField(22);
        accountTypeCombo = new JComboBox<String>(new String[]{
                "Savings Account (Min Balance $50, 2.5% Interest)",
                "Current Account ($500 Overdraft Limit)"
        });
        initialDepositField = new JTextField("100.00", 22);

        addFormRow(form, gbc, 0, "Customer Full Name *:", fullNameField);
        addFormRow(form, gbc, 1, "Phone Number *:", phoneField);
        addFormRow(form, gbc, 2, "Email Address:", emailField);
        addFormRow(form, gbc, 3, "Home Address:", addressField);
        addFormRow(form, gbc, 4, "Account Type *:", accountTypeCombo);
        addFormRow(form, gbc, 5, "Initial Deposit ($) *:", initialDepositField);

        card.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        JButton clearBtn = createStyledButton("Clear Form", TEXT_MUTED, Color.WHITE);
        clearBtn.addActionListener(e -> clearCreateAccountForm());
        JButton createBtn = createStyledButton("Create Account", ACCENT_BLUE, Color.WHITE);
        createBtn.addActionListener(e -> handleCreateAccount());

        btnPanel.add(clearBtn);
        btnPanel.add(createBtn);
        card.add(btnPanel, BorderLayout.SOUTH);

        outer.add(card);
        return outer;
    }

    // =========================================================================
    // TAB 3: DEPOSIT & WITHDRAW
    // =========================================================================
    private JPanel buildDepositWithdrawTab() {
        JPanel outer = new JPanel(new BorderLayout(12, 12));
        outer.setBackground(BG_LIGHT);
        outer.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(18, 22, 18, 22)));

        JLabel title = new JLabel("Deposit or Withdraw Money");
        title.setFont(SECTION_FONT);
        title.setForeground(NAVY);
        formCard.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        dwAccountCombo = new JComboBox<String>();
        dwAccountCombo.setFont(BODY_FONT);
        dwAccountCombo.addActionListener(e -> updateDepositWithdrawBanner());

        dwAccountInfoLabel = new JLabel("Select an account to view balance and policy.");
        dwAccountInfoLabel.setFont(SUBTITLE_FONT);
        dwAccountInfoLabel.setForeground(NAVY_LIGHT);

        dwAmountField = new JTextField(18);
        dwDescriptionField = new JTextField(18);

        addFormRow(form, gbc, 0, "Select Account *:", dwAccountCombo);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        form.add(dwAccountInfoLabel, gbc);
        addFormRow(form, gbc, 2, "Amount ($) *:", dwAmountField);
        addFormRow(form, gbc, 3, "Description / Note:", dwDescriptionField);

        formCard.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton depositBtn = createStyledButton("Deposit Money", ACCENT_GREEN, Color.WHITE);
        depositBtn.addActionListener(e -> handleDepositOrWithdraw(true));
        JButton withdrawBtn = createStyledButton("Withdraw Money", ACCENT_RED, Color.WHITE);
        withdrawBtn.addActionListener(e -> handleDepositOrWithdraw(false));
        actions.add(depositBtn);
        actions.add(withdrawBtn);

        formCard.add(actions, BorderLayout.SOUTH);

        JPanel receiptCard = new JPanel(new BorderLayout(0, 8));
        receiptCard.setBackground(CARD_BG);
        receiptCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel receiptTitle = new JLabel("Recent Activity Log");
        receiptTitle.setFont(LABEL_FONT);
        receiptTitle.setForeground(TEXT_MUTED);

        dwReceiptArea = new JTextArea(7, 40);
        dwReceiptArea.setEditable(false);
        dwReceiptArea.setFont(MONO_FONT);
        dwReceiptArea.setBackground(new Color(248, 250, 252));
        dwReceiptArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        receiptCard.add(receiptTitle, BorderLayout.NORTH);
        receiptCard.add(new JScrollPane(dwReceiptArea), BorderLayout.CENTER);

        outer.add(formCard, BorderLayout.NORTH);
        outer.add(receiptCard, BorderLayout.CENTER);
        return outer;
    }

    // =========================================================================
    // TAB 4: TRANSFER MONEY
    // =========================================================================
    private JPanel buildTransferTab() {
        JPanel outer = new JPanel(new BorderLayout(12, 12));
        outer.setBackground(BG_LIGHT);
        outer.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel formCard = new JPanel(new BorderLayout(0, 14));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(18, 22, 18, 22)));

        JLabel title = new JLabel("Transfer Money Between Accounts");
        title.setFont(SECTION_FONT);
        title.setForeground(NAVY);
        formCard.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        transferFromCombo = new JComboBox<String>();
        transferToCombo = new JComboBox<String>();
        transferFromCombo.setFont(BODY_FONT);
        transferToCombo.setFont(BODY_FONT);

        transferFromInfoLabel = new JLabel(" ");
        transferFromInfoLabel.setFont(SUBTITLE_FONT);
        transferFromInfoLabel.setForeground(NAVY_LIGHT);

        transferToInfoLabel = new JLabel(" ");
        transferToInfoLabel.setFont(SUBTITLE_FONT);
        transferToInfoLabel.setForeground(NAVY_LIGHT);

        transferFromCombo.addActionListener(e -> updateTransferBanners());
        transferToCombo.addActionListener(e -> updateTransferBanners());

        transferAmountField = new JTextField(18);
        transferNoteField = new JTextField(18);

        addFormRow(form, gbc, 0, "From Account *:", transferFromCombo);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        form.add(transferFromInfoLabel, gbc);

        addFormRow(form, gbc, 2, "To Account *:", transferToCombo);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        form.add(transferToInfoLabel, gbc);

        addFormRow(form, gbc, 4, "Transfer Amount ($) *:", transferAmountField);
        addFormRow(form, gbc, 5, "Reference Note:", transferNoteField);

        formCard.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton swapBtn = createStyledButton("Swap Accounts", TEXT_MUTED, Color.WHITE);
        swapBtn.addActionListener(e -> swapTransferAccounts());
        JButton transferBtn = createStyledButton("Execute Transfer", ACCENT_BLUE, Color.WHITE);
        transferBtn.addActionListener(e -> handleTransfer());
        actions.add(swapBtn);
        actions.add(transferBtn);

        formCard.add(actions, BorderLayout.SOUTH);

        JPanel receiptCard = new JPanel(new BorderLayout(0, 8));
        receiptCard.setBackground(CARD_BG);
        receiptCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel receiptTitle = new JLabel("Transfer Confirmation Log");
        receiptTitle.setFont(LABEL_FONT);
        receiptTitle.setForeground(TEXT_MUTED);

        transferReceiptArea = new JTextArea(6, 40);
        transferReceiptArea.setEditable(false);
        transferReceiptArea.setFont(MONO_FONT);
        transferReceiptArea.setBackground(new Color(248, 250, 252));
        transferReceiptArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        receiptCard.add(receiptTitle, BorderLayout.NORTH);
        receiptCard.add(new JScrollPane(transferReceiptArea), BorderLayout.CENTER);

        outer.add(formCard, BorderLayout.NORTH);
        outer.add(receiptCard, BorderLayout.CENTER);
        return outer;
    }

    // =========================================================================
    // TAB 5: TRANSACTION HISTORY
    // =========================================================================
    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(CARD_BG);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                new EmptyBorder(6, 10, 6, 10)));

        JLabel accLbl = new JLabel("Filter Account:");
        accLbl.setFont(LABEL_FONT);
        historyAccountFilterCombo = new JComboBox<String>();
        historyAccountFilterCombo.setFont(BODY_FONT);
        historyAccountFilterCombo.addActionListener(e -> refreshHistoryTable());

        JLabel typeLbl = new JLabel("Type:");
        typeLbl.setFont(LABEL_FONT);
        historyTypeFilterCombo = new JComboBox<String>(new String[]{
                "All Types", "Deposit", "Withdrawal", "Transfer Out", "Transfer In", "Interest Credit"
        });
        historyTypeFilterCombo.setFont(BODY_FONT);
        historyTypeFilterCombo.addActionListener(e -> refreshHistoryTable());

        JButton refreshBtn = createStyledButton("Refresh", NAVY_LIGHT, Color.WHITE);
        refreshBtn.addActionListener(e -> refreshHistoryTable());

        filterBar.add(accLbl);
        filterBar.add(historyAccountFilterCombo);
        filterBar.add(typeLbl);
        filterBar.add(historyTypeFilterCombo);
        filterBar.add(refreshBtn);

        panel.add(filterBar, BorderLayout.NORTH);

        String[] columns = {
                "Txn ID", "Date & Time", "Account #", "Type", "Amount ($)",
                "Balance After ($)", "Related Acc", "Description"
        };
        historyTableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setFont(BODY_FONT);
        historyTable.setRowHeight(26);
        historyTable.getTableHeader().setFont(LABEL_FONT);

        // Color-code transaction types and right-align amounts
        DefaultTableCellRenderer typeRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && value != null) {
                    String text = value.toString();
                    if ("Deposit".equals(text) || "Transfer In".equals(text) || "Interest Credit".equals(text)) {
                        c.setForeground(ACCENT_GREEN);
                    } else {
                        c.setForeground(ACCENT_RED);
                    }
                }
                return c;
            }
        };
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        historyTable.getColumnModel().getColumn(3).setCellRenderer(typeRenderer);
        historyTable.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        historyTable.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // EVENT HANDLERS
    // =========================================================================
    private void handleCreateAccount() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();
        String selectedType = (String) accountTypeCombo.getSelectedItem();
        String typeKey = (selectedType != null && selectedType.startsWith("Savings")) ? "Savings" : "Current";

        try {
            double initialDeposit = parseAmount(initialDepositField.getText(), "Initial deposit");
            Account created = bankManager.createAccount(
                    fullName, phone, email, address, typeKey, initialDeposit);

            refreshAllData();
            clearCreateAccountForm();

            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Account created successfully!\n\nAccount Number: %s\nCustomer ID: %s\nType: %s\nInitial Balance: $%.2f",
                            created.getAccountNumber(),
                            created.getCustomer().getCustomerId(),
                            created.getAccountType(),
                            created.getBalance()),
                    "Account Created",
                    JOptionPane.INFORMATION_MESSAGE);
            tabbedPane.setSelectedIndex(0);
        } catch (InvalidAmountException | BankOperationException | IllegalArgumentException ex) {
            showError("Create Account Failed", ex.getMessage());
        }
    }

    private void handleDepositOrWithdraw(boolean isDeposit) {
        String accountNumber = extractSelectedAccountNumber(dwAccountCombo);
        if (accountNumber == null) {
            showError("No Account Selected", "Please select an account first.");
            return;
        }

        try {
            double amount = parseAmount(dwAmountField.getText(), "Transaction amount");
            String description = dwDescriptionField.getText().trim();

            Transaction tx;
            if (isDeposit) {
                tx = bankManager.deposit(accountNumber, amount, description);
            } else {
                tx = bankManager.withdraw(accountNumber, amount, description);
            }

            dwAmountField.setText("");
            dwDescriptionField.setText("");
            refreshAllData();
            selectComboByAccountNumber(dwAccountCombo, accountNumber);

            String logEntry = tx.toString() + "\n";
            dwReceiptArea.insert(logEntry, 0);

            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "%s successful!\n\nTransaction ID: %s\nAccount: %s\nAmount: $%.2f\nNew Balance: $%.2f",
                            tx.getType().getDisplayName(),
                            tx.getTransactionId(),
                            tx.getAccountNumber(),
                            tx.getAmount(),
                            tx.getBalanceAfter()),
                    "Transaction Completed",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientFundsException
                | BankOperationException | IllegalArgumentException ex) {
            showError("Transaction Failed", ex.getMessage());
        }
    }

    private void handleTransfer() {
        String fromAccount = extractSelectedAccountNumber(transferFromCombo);
        String toAccount = extractSelectedAccountNumber(transferToCombo);
        if (fromAccount == null || toAccount == null) {
            showError("Missing Account", "Please select both source and destination accounts.");
            return;
        }

        try {
            double amount = parseAmount(transferAmountField.getText(), "Transfer amount");
            String note = transferNoteField.getText().trim();

            List<Transaction> pair = bankManager.transfer(fromAccount, toAccount, amount, note);
            Transaction outTx = pair.get(0);
            Transaction inTx = pair.get(1);

            transferAmountField.setText("");
            transferNoteField.setText("");
            refreshAllData();
            selectComboByAccountNumber(transferFromCombo, fromAccount);
            selectComboByAccountNumber(transferToCombo, toAccount);

            transferReceiptArea.insert(outTx.toString() + "\n" + inTx.toString() + "\n---\n", 0);

            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Transfer completed successfully!\n\nFrom: %s (New Balance: $%.2f)\nTo: %s (New Balance: $%.2f)\nAmount: $%.2f",
                            outTx.getAccountNumber(),
                            outTx.getBalanceAfter(),
                            inTx.getAccountNumber(),
                            inTx.getBalanceAfter(),
                            amount),
                    "Transfer Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientFundsException
                | BankOperationException | IllegalArgumentException ex) {
            showError("Transfer Failed", ex.getMessage());
        }
    }

    private void handleCheckBalanceSelected() {
        int row = accountsTable.getSelectedRow();
        if (row < 0) {
            showError("No Selection", "Please select an account row in the table first.");
            return;
        }
        String accountNumber = accountsTableModel.getValueAt(row, 0).toString();
        try {
            Account account = bankManager.findAccount(accountNumber);
            double balance = bankManager.checkBalance(accountNumber);
            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Account Number: %s\nHolder: %s\nAccount Type: %s\nCurrent Balance: $%.2f\nPolicy: %s",
                            account.getAccountNumber(),
                            account.getCustomer().getFullName(),
                            account.getAccountType(),
                            balance,
                            account.getAccountPolicySummary()),
                    "Balance Inquiry",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AccountNotFoundException ex) {
            showError("Account Not Found", ex.getMessage());
        }
    }

    private void handleApplyInterestSelected() {
        int row = accountsTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String accountNumber = accountsTableModel.getValueAt(row, 0).toString();
        try {
            Transaction tx = bankManager.applyInterest(accountNumber);
            refreshAllData();
            selectAccountRow(accountNumber);
            JOptionPane.showMessageDialog(
                    this,
                    String.format(
                            "Interest credited!\n\nAccount: %s\nInterest Added: $%.2f\nNew Balance: $%.2f",
                            tx.getAccountNumber(), tx.getAmount(), tx.getBalanceAfter()),
                    "Interest Applied",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AccountNotFoundException | BankOperationException | InvalidAmountException ex) {
            showError("Interest Error", ex.getMessage());
        }
    }

    private void handleOpenSelectedHistory() {
        int row = accountsTable.getSelectedRow();
        if (row < 0) {
            tabbedPane.setSelectedIndex(4);
            return;
        }
        String accountNumber = accountsTableModel.getValueAt(row, 0).toString();
        selectComboByAccountNumber(historyAccountFilterCombo, accountNumber);
        tabbedPane.setSelectedIndex(4);
    }

    private void handleManualSave() {
        try {
            bankManager.saveToFile();
            JOptionPane.showMessageDialog(
                    this,
                    "All accounts and transactions are synced with: " + bankManager.getStorageLabel(),
                    "Data Synced",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Save Failed", ex.getMessage());
        }
    }

    private void handleDatabaseSettings() {
        DatabaseConfig config = new DatabaseConfig();
        JTextField urlField = new JTextField(config.getUrl(), 28);
        JTextField userField = new JTextField(config.getUsername(), 28);
        JPasswordField passField = new JPasswordField(config.getPassword(), 28);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("PostgreSQL JDBC URL:"));
        form.add(urlField);
        form.add(new JLabel("Username:"));
        form.add(userField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "PostgreSQL Database Settings",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        config.setUrl(urlField.getText());
        config.setUsername(userField.getText());
        config.setPassword(new String(passField.getPassword()));

        try {
            config.save();
            PostgresBankStorage pgStorage = new PostgresBankStorage(config);
            bankManager.setStorage(pgStorage);
            bankManager.initialize();
            refreshAllData();
            JOptionPane.showMessageDialog(
                    this,
                    "Connected to " + bankManager.getStorageLabel() + " successfully!",
                    "PostgreSQL Connected",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("PostgreSQL Connection Failed",
                    "Could not connect to PostgreSQL:\n" + ex.getMessage());
        }
    }

    // =========================================================================
    // REFRESH & UI HELPERS
    // =========================================================================
    private void refreshAllData() {
        updateStorageStatusBadge();
        totalAccountsValueLabel.setText(String.valueOf(bankManager.getAllAccounts().size()));
        totalBalanceValueLabel.setText(String.format("$%,.2f", bankManager.getTotalBankBalance()));
        totalTransactionsValueLabel.setText(String.valueOf(bankManager.getAllTransactions().size()));

        refreshAccountsTable();
        refreshAccountCombos();
        refreshHistoryTable();
        displaySelectedAccountDetails();
    }

    private void refreshAccountsTable() {
        String selectedBefore = null;
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < accountsTableModel.getRowCount()) {
            selectedBefore = accountsTableModel.getValueAt(selectedRow, 0).toString();
        }

        String query = (accountSearchField != null) ? accountSearchField.getText().trim().toLowerCase() : "";
        accountsTableModel.setRowCount(0);

        for (Account acc : bankManager.getAllAccounts()) {
            String accNum = acc.getAccountNumber();
            String holder = acc.getCustomer().getFullName();
            if (!query.isEmpty()
                    && !accNum.toLowerCase().contains(query)
                    && !holder.toLowerCase().contains(query)
                    && !acc.getAccountType().toLowerCase().contains(query)) {
                continue;
            }
            accountsTableModel.addRow(new Object[]{
                    accNum,
                    acc.getAccountType(),
                    holder,
                    acc.getCustomer().getPhoneNumber(),
                    String.format("%.2f", acc.getBalance()),
                    acc.getAccountPolicySummary()
            });
        }

        if (selectedBefore != null) {
            selectAccountRow(selectedBefore);
        } else if (accountsTableModel.getRowCount() > 0) {
            accountsTable.setRowSelectionInterval(0, 0);
        }
    }

    private void refreshAccountCombos() {
        String prevDw = extractSelectedAccountNumber(dwAccountCombo);
        String prevFrom = extractSelectedAccountNumber(transferFromCombo);
        String prevTo = extractSelectedAccountNumber(transferToCombo);
        String prevHist = extractSelectedAccountNumber(historyAccountFilterCombo);

        List<Account> allAccounts = bankManager.getAllAccounts();
        List<String> accountItems = new ArrayList<String>();
        for (Account acc : allAccounts) {
            accountItems.add(formatAccountComboItem(acc));
        }

        dwAccountCombo.setModel(new DefaultComboBoxModel<String>(accountItems.toArray(new String[0])));
        transferFromCombo.setModel(new DefaultComboBoxModel<String>(accountItems.toArray(new String[0])));
        transferToCombo.setModel(new DefaultComboBoxModel<String>(accountItems.toArray(new String[0])));

        List<String> historyItems = new ArrayList<String>();
        historyItems.add("ALL — All Accounts");
        historyItems.addAll(accountItems);
        historyAccountFilterCombo.setModel(new DefaultComboBoxModel<String>(historyItems.toArray(new String[0])));

        if (prevDw != null) {
            selectComboByAccountNumber(dwAccountCombo, prevDw);
        }
        if (prevFrom != null) {
            selectComboByAccountNumber(transferFromCombo, prevFrom);
        }
        if (prevTo != null) {
            selectComboByAccountNumber(transferToCombo, prevTo);
        } else if (transferToCombo.getItemCount() > 1) {
            transferToCombo.setSelectedIndex(1);
        }
        if (prevHist != null) {
            selectComboByAccountNumber(historyAccountFilterCombo, prevHist);
        }

        updateDepositWithdrawBanner();
        updateTransferBanners();
    }

    private void refreshHistoryTable() {
        if (historyTableModel == null) {
            return;
        }
        historyTableModel.setRowCount(0);

        String selectedAccount = extractSelectedAccountNumber(historyAccountFilterCombo);
        String selectedType = (String) historyTypeFilterCombo.getSelectedItem();

        List<Transaction> sourceList;
        try {
            if (selectedAccount == null || "ALL".equals(selectedAccount)) {
                sourceList = bankManager.getAllTransactions();
            } else {
                sourceList = bankManager.getTransactionsForAccount(selectedAccount);
            }
        } catch (AccountNotFoundException e) {
            sourceList = bankManager.getAllTransactions();
        }

        // Display newest transactions first
        for (int i = sourceList.size() - 1; i >= 0; i--) {
            Transaction tx = sourceList.get(i);
            String typeDisplay = tx.getType().getDisplayName();
            if (selectedType != null && !"All Types".equals(selectedType)
                    && !typeDisplay.equals(selectedType)) {
                continue;
            }
            historyTableModel.addRow(new Object[]{
                    tx.getTransactionId(),
                    tx.getFormattedTimestamp(),
                    tx.getAccountNumber(),
                    typeDisplay,
                    String.format("%.2f", tx.getAmount()),
                    String.format("%.2f", tx.getBalanceAfter()),
                    tx.getRelatedAccountNumber(),
                    tx.getDescription()
            });
        }
    }

    private void displaySelectedAccountDetails() {
        int row = accountsTable.getSelectedRow();
        if (row < 0) {
            accountDetailsArea.setText("Select an account from the table above to inspect full details.");
            applyInterestBtn.setEnabled(false);
            return;
        }
        String accountNumber = accountsTableModel.getValueAt(row, 0).toString();
        try {
            Account acc = bankManager.findAccount(accountNumber);
            Customer c = acc.getCustomer();
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Account Number  : %s\n", acc.getAccountNumber()));
            sb.append(String.format("Account Type    : %s (%s)\n", acc.getAccountType(), acc.getAccountPolicySummary()));
            sb.append(String.format("Current Balance : $%,.2f\n", acc.getBalance()));
            sb.append(String.format("Opened On       : %s\n", acc.getCreatedAt().format(Transaction.TIMESTAMP_FORMAT)));
            sb.append("------------------------------------------------------------\n");
            sb.append(String.format("Customer ID     : %s\n", c.getCustomerId()));
            sb.append(String.format("Full Name       : %s\n", c.getFullName()));
            sb.append(String.format("Phone           : %s\n", c.getPhoneNumber()));
            sb.append(String.format("Email           : %s\n", c.getEmail().isEmpty() ? "-" : c.getEmail()));
            sb.append(String.format("Address         : %s\n", c.getAddress().isEmpty() ? "-" : c.getAddress()));
            sb.append(String.format("Transactions    : %d recorded\n", acc.getTransactions().size()));

            accountDetailsArea.setText(sb.toString());
            accountDetailsArea.setCaretPosition(0);
            applyInterestBtn.setEnabled(acc instanceof SavingsAccount);
        } catch (AccountNotFoundException ex) {
            accountDetailsArea.setText("Account details unavailable: " + ex.getMessage());
            applyInterestBtn.setEnabled(false);
        }
    }

    private void updateDepositWithdrawBanner() {
        String accNum = extractSelectedAccountNumber(dwAccountCombo);
        dwAccountInfoLabel.setText(describeAccountForBanner(accNum));
    }

    private void updateTransferBanners() {
        transferFromInfoLabel.setText(describeAccountForBanner(extractSelectedAccountNumber(transferFromCombo)));
        transferToInfoLabel.setText(describeAccountForBanner(extractSelectedAccountNumber(transferToCombo)));
    }

    private String describeAccountForBanner(String accountNumber) {
        if (accountNumber == null) {
            return "No account selected.";
        }
        try {
            Account acc = bankManager.findAccount(accountNumber);
            return String.format("Balance: $%,.2f  |  %s Account (%s)",
                    acc.getBalance(), acc.getAccountType(), acc.getAccountPolicySummary());
        } catch (AccountNotFoundException e) {
            return "Account not found.";
        }
    }

    private void swapTransferAccounts() {
        int fromIdx = transferFromCombo.getSelectedIndex();
        int toIdx = transferToCombo.getSelectedIndex();
        if (fromIdx >= 0 && toIdx >= 0) {
            transferFromCombo.setSelectedIndex(toIdx);
            transferToCombo.setSelectedIndex(fromIdx);
        }
    }

    private void clearCreateAccountForm() {
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        accountTypeCombo.setSelectedIndex(0);
        initialDepositField.setText("100.00");
    }

    private void selectAccountRow(String accountNumber) {
        for (int i = 0; i < accountsTableModel.getRowCount(); i++) {
            if (accountNumber.equalsIgnoreCase(accountsTableModel.getValueAt(i, 0).toString())) {
                accountsTable.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private static String formatAccountComboItem(Account acc) {
        return String.format("%s — %s (%s | $%.2f)",
                acc.getAccountNumber(),
                acc.getCustomer().getFullName(),
                acc.getAccountType(),
                acc.getBalance());
    }

    private static String extractSelectedAccountNumber(JComboBox<String> combo) {
        if (combo == null || combo.getSelectedItem() == null) {
            return null;
        }
        String item = combo.getSelectedItem().toString();
        int dashIndex = item.indexOf(" — ");
        return (dashIndex > 0) ? item.substring(0, dashIndex).trim() : item.trim();
    }

    private static void selectComboByAccountNumber(JComboBox<String> combo, String accountNumber) {
        if (accountNumber == null) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (item.startsWith(accountNumber + " ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private static double parseAmount(String raw, String fieldLabel) throws InvalidAmountException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidAmountException(fieldLabel + " is required.");
        }
        try {
            double value = Double.parseDouble(raw.trim().replace(",", ""));
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new InvalidAmountException(fieldLabel + " must be a valid number.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidAmountException(fieldLabel + " must be a valid numeric value (e.g., 150.00).");
        }
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        if (field instanceof JTextField) {
            field.setFont(BODY_FONT);
        }
        panel.add(field, gbc);
    }

    private static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    private void updateStorageStatusBadge() {
        if (storageStatusLabel == null) {
            return;
        }
        storageStatusLabel.setText("DB: " + bankManager.getStorageLabel());
        if (bankManager.getStorage().isPostgreSQL()) {
            storageStatusLabel.setBackground(ACCENT_GREEN);
        } else {
            storageStatusLabel.setBackground(new Color(217, 119, 6));
        }
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
