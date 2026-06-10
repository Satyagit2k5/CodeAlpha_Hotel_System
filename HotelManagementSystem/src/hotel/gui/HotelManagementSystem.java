package hotel.gui;

import hotel.auth.AuthService;
import hotel.model.*;
import hotel.model.Payment.PaymentMethod;
import hotel.model.Room.RoomCategory;
import hotel.model.Room.RoomStatus;
import hotel.service.HotelService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Main Swing GUI for the Grand Horizon Hotel Management System.
 * Demonstrates OOP: Encapsulation, Abstraction (UI separated from service
 * layer).
 */
public class HotelManagementSystem extends JFrame {

    // ── Professional Colour Palette ──────────────────────────────────────────
    private static final Color C_PRIMARY = new Color(25, 118, 210); // Professional Blue
    private static final Color C_PRIMARY_DARK = new Color(13, 71, 161); // Darker Blue
    private static final Color C_SECONDARY = new Color(56, 142, 60); // Green
    private static final Color C_ACCENT = new Color(255, 152, 0); // Orange
    private static final Color C_BG = new Color(245, 245, 245); // Light Gray
    private static final Color C_SURFACE = new Color(255, 255, 255); // White
    private static final Color C_CARD = new Color(250, 250, 250); // Off White
    private static final Color C_TEXT = new Color(33, 33, 33); // Dark Text
    private static final Color C_TEXT_SEC = new Color(117, 117, 117); // Secondary Text
    private static final Color C_BORDER = new Color(224, 224, 224); // Light Border
    private static final Color C_ERROR = new Color(211, 47, 47); // Red
    private static final Color C_SUCCESS = new Color(56, 142, 60); // Green
    private static final Color C_WARNING = new Color(245, 124, 0); // Orange
    private static final Color C_INFO = new Color(2, 136, 209); // Info Blue
    private static final Color C_GOLD = new Color(255, 193, 7); // Gold accent

    private static final Font F_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    private static final Font F_HEAD = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font F_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font F_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_LOGIN = new Font("Segoe UI", Font.BOLD, 32);

    // ── Services ──────────────────────────────────────────────────────────────
    private final HotelService hotelService = new HotelService();
    private final AuthService authService = new AuthService(hotelService);

    // ── UI state ──────────────────────────────────────────────────────────────
    private JPanel mainContainer;
    private CardLayout cardLayout;

    public HotelManagementSystem() {
        super("Grand Horizon Hotel Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(C_BG);

        mainContainer.add(buildLoginPanel(), "LOGIN");
        mainContainer.add(buildMainPanel(), "MAIN");

        add(mainContainer);
        cardLayout.show(mainContainer, "LOGIN");
        setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PROFESSIONAL LOGIN PANEL WITH ICONS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildLoginPanel() {
        // Main container with gradient background
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, C_PRIMARY, w, h, C_PRIMARY_DARK);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };

        // Main card with shadow effect
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0, 0, 0, 30), 1, true),
                new EmptyBorder(40, 50, 40, 50)));
        card.setPreferredSize(new Dimension(440, 600));
        card.setMaximumSize(new Dimension(440, 600));

        // Hotel Icon
        JLabel hotelIcon = new JLabel("🏨");
        hotelIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        hotelIcon.setAlignmentX(CENTER_ALIGNMENT);

        // Title Section
        JLabel titleLabel = new JLabel("Grand Horizon Hotel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(C_PRIMARY);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(C_TEXT_SEC);
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(C_TEXT);
        welcomeLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel signInLabel = new JLabel("Please sign in to continue");
        signInLabel.setFont(F_SMALL);
        signInLabel.setForeground(C_TEXT_SEC);
        signInLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Username field with Gmail icon
        JPanel usernamePanel = new JPanel();
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setOpaque(false);
        usernamePanel.setAlignmentX(CENTER_ALIGNMENT);
        usernamePanel.setMaximumSize(new Dimension(340, 80));

        JLabel usernameLabel = new JLabel("Email / Username");
        usernameLabel.setFont(F_SMALL);
        usernameLabel.setForeground(C_TEXT);
        usernameLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel usernameFieldPanel = new JPanel(new BorderLayout(10, 0));
        usernameFieldPanel.setBackground(C_BG);
        usernameFieldPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(2, 2, 2, 2)));
        usernameFieldPanel.setMaximumSize(new Dimension(340, 48));
        usernameFieldPanel.setPreferredSize(new Dimension(340, 48));

        // Gmail icon using Unicode character
        JLabel gmailIcon = new JLabel("✉");
        gmailIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        gmailIcon.setForeground(C_PRIMARY);
        gmailIcon.setBorder(new EmptyBorder(0, 10, 0, 5));

        JTextField usernameField = new JTextField();
        usernameField.setFont(F_BODY);
        usernameField.setForeground(C_TEXT);
        usernameField.setBackground(C_BG);
        usernameField.setBorder(null);
        usernameField.setCaretColor(C_PRIMARY);

        usernameFieldPanel.add(gmailIcon, BorderLayout.WEST);
        usernameFieldPanel.add(usernameField, BorderLayout.CENTER);

        // Password field with lock icon
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setOpaque(false);
        passwordPanel.setAlignmentX(CENTER_ALIGNMENT);
        passwordPanel.setMaximumSize(new Dimension(340, 80));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(F_SMALL);
        passwordLabel.setForeground(C_TEXT);
        passwordLabel.setAlignmentX(LEFT_ALIGNMENT);

        JPanel passwordFieldPanel = new JPanel(new BorderLayout(10, 0));
        passwordFieldPanel.setBackground(C_BG);
        passwordFieldPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(2, 2, 2, 2)));
        passwordFieldPanel.setMaximumSize(new Dimension(340, 48));
        passwordFieldPanel.setPreferredSize(new Dimension(340, 48));

        // Password lock icon
        JLabel lockIcon = new JLabel("🔒");
        lockIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lockIcon.setBorder(new EmptyBorder(0, 10, 0, 5));

        JPasswordField passField = new JPasswordField();
        passField.setFont(F_BODY);
        passField.setForeground(C_TEXT);
        passField.setBackground(C_BG);
        passField.setBorder(null);
        passField.setCaretColor(C_PRIMARY);

        passwordFieldPanel.add(lockIcon, BorderLayout.WEST);
        passwordFieldPanel.add(passField, BorderLayout.CENTER);

        // Error message
        JLabel errLabel = new JLabel("");
        errLabel.setFont(F_SMALL);
        errLabel.setForeground(C_ERROR);
        errLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Sign In button
        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginBtn.setBackground(C_PRIMARY);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(new EmptyBorder(12, 30, 12, 30));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setAlignmentX(CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(340, 48));
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);

        // Hover effect
        loginBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginBtn.setBackground(C_PRIMARY_DARK);
            }

            public void mouseExited(MouseEvent e) {
                loginBtn.setBackground(C_PRIMARY);
            }
        });

        // Divider
        JPanel divider = new JPanel();
        divider.setLayout(new BoxLayout(divider, BoxLayout.X_AXIS));
        divider.setOpaque(false);
        divider.setMaximumSize(new Dimension(340, 30));
        divider.setAlignmentX(CENTER_ALIGNMENT);

        JLabel orLabel = new JLabel("──────────  or  ──────────");
        orLabel.setFont(F_SMALL);
        orLabel.setForeground(C_TEXT_SEC);
        orLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Create Account button
        JButton regBtn = new JButton("Create New Account");
        regBtn.setFont(F_BODY);
        regBtn.setForeground(C_PRIMARY);
        regBtn.setBackground(Color.WHITE);
        regBtn.setFocusPainted(false);
        regBtn.setBorder(new LineBorder(C_PRIMARY, 2, true));
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.setAlignmentX(CENTER_ALIGNMENT);
        regBtn.setMaximumSize(new Dimension(340, 48));
        regBtn.setOpaque(true);

        // Hint text
        JLabel hintLabel = new JLabel("Demo: admin / admin123");
        hintLabel.setFont(F_SMALL);
        hintLabel.setForeground(C_TEXT_SEC);
        hintLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Login action
        Runnable doLogin = () -> {
            String user = usernameField.getText().trim();
            String pass = new String(passField.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                errLabel.setText("⚠ Please enter username and password.");
                return;
            }
            if (authService.login(user, pass)) {
                errLabel.setText("");
                refreshMainPanel();
                cardLayout.show(mainContainer, "MAIN");
            } else {
                errLabel.setText("✗ Invalid credentials. Please try again.");
                passField.setText("");
            }
        };

        loginBtn.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run());
        regBtn.addActionListener(e -> showRegisterCustomerDialog(true));

        // Add components to card
        card.add(Box.createVerticalStrut(10));
        card.add(hotelIcon);
        card.add(Box.createVerticalStrut(15));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(25));
        card.add(welcomeLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(signInLabel);
        card.add(Box.createVerticalStrut(25));

        // Username section
        card.add(usernameLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(usernameFieldPanel);
        card.add(Box.createVerticalStrut(15));

        // Password section
        card.add(passwordLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordFieldPanel);
        card.add(Box.createVerticalStrut(5));

        card.add(errLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(15));
        card.add(orLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(regBtn);
        card.add(Box.createVerticalStrut(15));
        card.add(hintLabel);

        root.add(card);
        return root;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MAIN PANEL (tabbed)
    // ═══════════════════════════════════════════════════════════════════════════
    private JTabbedPane tabbedPane;

    private JPanel buildMainPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        root.add(buildTopBar(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(C_SURFACE);
        tabbedPane.setForeground(C_TEXT);
        tabbedPane.setFont(F_HEAD);

        tabbedPane.addTab("🏠 Dashboard", buildDashboardTab());
        tabbedPane.addTab("🛏 Rooms", buildRoomsTab());
        tabbedPane.addTab("📋 Book Room", buildBookingTab());
        tabbedPane.addTab("📂 Reservations", buildReservationsTab());
        tabbedPane.addTab("👤 Customers", buildCustomersTab());
        tabbedPane.addTab("💳 Payments", buildPaymentsTab());
        tabbedPane.addTab("📊 Reports", buildReportsTab());

        root.add(tabbedPane, BorderLayout.CENTER);
        return root;
    }

    private void refreshMainPanel() {
        // Rebuild tabs with fresh data after login
        tabbedPane.setComponentAt(0, buildDashboardTab());
        tabbedPane.setComponentAt(1, buildRoomsTab());
        tabbedPane.setComponentAt(2, buildBookingTab());
        tabbedPane.setComponentAt(3, buildReservationsTab());
        tabbedPane.setComponentAt(4, buildCustomersTab());
        tabbedPane.setComponentAt(5, buildPaymentsTab());
        tabbedPane.setComponentAt(6, buildReportsTab());
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel topBarPanel = new JPanel(new BorderLayout());
        topBarPanel.setBackground(C_PRIMARY);
        topBarPanel.setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel title = new JLabel("🏨  Grand Horizon Hotel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel userLabel = new JLabel("Welcome, " +
                (authService.isLoggedIn() ? authService.getCurrentUser().getUsername() : "Guest"));
        userLabel.setFont(F_BODY);
        userLabel.setForeground(new Color(255, 255, 255, 200));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(F_BODY);
        logoutBtn.setBackground(new Color(255, 255, 255, 30));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(new EmptyBorder(8, 20, 8, 20));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setOpaque(true);

        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                logoutBtn.setBackground(new Color(255, 255, 255, 50));
            }

            public void mouseExited(MouseEvent e) {
                logoutBtn.setBackground(new Color(255, 255, 255, 30));
            }
        });

        logoutBtn.addActionListener(e -> {
            authService.logout();
            cardLayout.show(mainContainer, "LOGIN");
        });

        topBarPanel.add(title, BorderLayout.WEST);
        topBarPanel.add(userLabel, BorderLayout.CENTER);
        topBarPanel.add(logoutBtn, BorderLayout.EAST);

        return topBarPanel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // DASHBOARD TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Room Availability Dashboard");
        heading.setFont(F_TITLE);
        heading.setForeground(C_TEXT);
        panel.add(heading, BorderLayout.NORTH);

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);

        long total = hotelService.getAllRooms().size();
        long avail = hotelService.getAvailableRooms().size();
        long booked = hotelService.getAllRooms().stream()
                .filter(r -> r.getStatus() == RoomStatus.BOOKED).count();
        double rev = hotelService.getTotalRevenue();

        stats.add(statCard("Total Rooms", String.valueOf(total), C_PRIMARY));
        stats.add(statCard("Available", String.valueOf(avail), C_SUCCESS));
        stats.add(statCard("Occupied", String.valueOf(booked), C_ACCENT));
        stats.add(statCard("Total Revenue", "₹" + String.format("%,.0f", rev), C_GOLD));

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(heading, BorderLayout.NORTH);
        topSection.add(stats, BorderLayout.CENTER);

        panel.add(topSection, BorderLayout.NORTH);

        // Room grid
        JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(16, 0, 0, 0));

        for (Room room : hotelService.getAllRooms()) {
            grid.add(roomCard(room));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel statCard(String label, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent, 2, true),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel lv = new JLabel(value);
        lv.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lv.setForeground(accent);
        lv.setAlignmentX(CENTER_ALIGNMENT);

        JLabel ll = new JLabel(label);
        ll.setFont(F_SMALL);
        ll.setForeground(C_TEXT_SEC);
        ll.setAlignmentX(CENTER_ALIGNMENT);

        card.add(lv);
        card.add(Box.createVerticalStrut(8));
        card.add(ll);
        return card;
    }

    private JPanel roomCard(Room room) {
        Color accent = room.isAvailable() ? C_SUCCESS
                : room.getStatus() == RoomStatus.MAINTENANCE ? C_WARNING : C_ERROR;
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(C_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent, 2, true),
                new EmptyBorder(16, 16, 16, 16)));
        card.setPreferredSize(new Dimension(160, 140));

        JLabel num = new JLabel("Room " + room.getRoomNumber());
        num.setFont(F_HEAD);
        num.setForeground(C_TEXT);
        num.setAlignmentX(CENTER_ALIGNMENT);

        JLabel cat = new JLabel(room.getCategory().toString());
        cat.setFont(F_SMALL);
        cat.setForeground(C_TEXT_SEC);
        cat.setAlignmentX(CENTER_ALIGNMENT);

        JLabel price = new JLabel("₹" + String.format("%,.0f", room.getPricePerNight()));
        price.setFont(F_BODY);
        price.setForeground(C_PRIMARY);
        price.setAlignmentX(CENTER_ALIGNMENT);

        JLabel status = new JLabel(room.getStatus().toString());
        status.setFont(F_SMALL);
        status.setForeground(accent);
        status.setAlignmentX(CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(4));
        card.add(num);
        card.add(Box.createVerticalStrut(4));
        card.add(cat);
        card.add(Box.createVerticalStrut(8));
        card.add(price);
        card.add(Box.createVerticalStrut(4));
        card.add(status);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // ROOMS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private JTable roomTable;
    private DefaultTableModel roomTableModel;

    private JPanel buildRoomsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        JComboBox<String> catFilter = new JComboBox<>(
                new String[] { "All Categories", "STANDARD", "DELUXE", "SUITE" });
        JComboBox<String> statusFilter = new JComboBox<>(
                new String[] { "All Statuses", "AVAILABLE", "BOOKED", "MAINTENANCE" });
        JButton applyBtn = styledButton("Apply Filter", C_PRIMARY);
        JButton detailBtn = styledButton("View Details", C_SECONDARY);
        JButton adminBtn = styledButton("Set Maintenance", C_ACCENT);

        styleCombo(catFilter);
        styleCombo(statusFilter);

        filterBar.add(new JLabel("Category:"));
        filterBar.add(catFilter);
        filterBar.add(Box.createHorizontalStrut(8));
        filterBar.add(new JLabel("Status:"));
        filterBar.add(statusFilter);
        filterBar.add(applyBtn);
        filterBar.add(detailBtn);
        if (authService.isAdmin())
            filterBar.add(adminBtn);

        panel.add(filterBar, BorderLayout.NORTH);

        // Table
        String[] cols = { "Room No.", "Category", "Floor", "Price/Night", "Status", "Max Guests", "Description" };
        roomTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        roomTable = styledTable(roomTableModel);
        populateRoomTable(null, null);

        applyBtn.addActionListener(e -> {
            String cat = (String) catFilter.getSelectedItem();
            String status = (String) statusFilter.getSelectedItem();
            RoomCategory rc = cat.equals("All Categories") ? null : RoomCategory.valueOf(cat);
            RoomStatus rs = status.equals("All Statuses") ? null : RoomStatus.valueOf(status);
            populateRoomTable(rc, rs);
        });

        detailBtn.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a room.");
                return;
            }
            String rn = (String) roomTableModel.getValueAt(row, 0);
            hotelService.getRoomByNumber(rn).ifPresent(r -> {
                JTextArea ta = new JTextArea(r.toDetailedString());
                ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
                ta.setEditable(false);
                ta.setBackground(C_SURFACE);
                ta.setForeground(C_TEXT);
                JOptionPane.showMessageDialog(this, ta, "Room Details", JOptionPane.PLAIN_MESSAGE);
            });
        });

        adminBtn.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a room.");
                return;
            }
            String rn = (String) roomTableModel.getValueAt(row, 0);
            String[] opts = { "AVAILABLE", "BOOKED", "MAINTENANCE" };
            String sel = (String) JOptionPane.showInputDialog(this,
                    "Set status for Room " + rn, "Update Status",
                    JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
            if (sel != null) {
                hotelService.updateRoomStatus(rn, RoomStatus.valueOf(sel));
                populateRoomTable(null, null);
                showSuccess("Room " + rn + " updated to " + sel);
            }
        });

        panel.add(new JScrollPane(roomTable), BorderLayout.CENTER);
        return panel;
    }

    private void populateRoomTable(RoomCategory category, RoomStatus status) {
        roomTableModel.setRowCount(0);
        List<Room> list = hotelService.searchRooms(category, false);
        list.stream()
                .filter(r -> status == null || r.getStatus() == status)
                .forEach(r -> roomTableModel.addRow(new Object[] {
                        r.getRoomNumber(), r.getCategory(), r.getFloorNumber(),
                        "₹" + String.format("%,.2f", r.getPricePerNight()),
                        r.getStatus(), r.getMaxOccupancy(), r.getDescription()
                }));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // BOOK ROOM TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildBookingTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_SURFACE);
        form.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_PRIMARY, 1, true),
                new EmptyBorder(24, 30, 24, 30)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        JTextField custIdField = styledField();
        JComboBox<String> roomCombo = buildRoomCombo();
        JTextField checkInField = styledField();
        checkInField.setText(LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        JTextField checkOutField = styledField();
        checkOutField.setText(LocalDate.now().plusDays(3).format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        JSpinner guestSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 4, 1));
        styleSpinner(guestSpinner);
        JComboBox<String> payCombo = new JComboBox<>(
                new String[] { "CASH", "CREDIT_CARD", "DEBIT_CARD", "UPI", "NET_BANKING" });
        styleCombo(payCombo);

        JTextArea summaryArea = new JTextArea(6, 40);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        summaryArea.setEditable(false);
        summaryArea.setBackground(C_BG);
        summaryArea.setForeground(C_TEXT);
        summaryArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JButton calcBtn = styledButton("Calculate Total", C_PRIMARY);
        JButton bookBtn = styledButton("Confirm Booking", C_SECONDARY);

        int row = 0;
        addFormRow(form, gc, row++, "Customer ID:", custIdField);
        addFormRow(form, gc, row++, "Room Number:", roomCombo);
        addFormRow(form, gc, row++, "Check-In Date (dd-MM-yyyy):", checkInField);
        addFormRow(form, gc, row++, "Check-Out Date:", checkOutField);
        addFormRow(form, gc, row++, "No. of Guests:", guestSpinner);
        addFormRow(form, gc, row++, "Payment Method:", payCombo);

        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 2;
        form.add(calcBtn, gc);
        row++;
        gc.gridy = row;
        form.add(new JScrollPane(summaryArea), gc);
        row++;
        gc.gridy = row;
        form.add(bookBtn, gc);

        calcBtn.addActionListener(e -> {
            try {
                String roomNo = extractRoomNumber((String) roomCombo.getSelectedItem());
                LocalDate ci = parseDate(checkInField.getText());
                LocalDate co = parseDate(checkOutField.getText());
                Room room = hotelService.getRoomByNumber(roomNo).orElseThrow();
                long nights = java.time.temporal.ChronoUnit.DAYS.between(ci, co);
                double total = nights * room.getPricePerNight();

                summaryArea.setText(String.format(
                        "  Room     : %s (%s)%n  Check-In : %s%n  Check-Out: %s%n" +
                                "  Nights   : %d%n  Rate/Night: ₹%.2f%n  ─────────────────────%n  TOTAL    : ₹%.2f",
                        roomNo, room.getCategory(), ci, co, nights, room.getPricePerNight(), total));
            } catch (Exception ex) {
                summaryArea.setText("  Error: " + ex.getMessage());
            }
        });

        bookBtn.addActionListener(e -> {
            try {
                String custId = custIdField.getText().trim();
                String roomNo = extractRoomNumber((String) roomCombo.getSelectedItem());
                LocalDate ci = parseDate(checkInField.getText());
                LocalDate co = parseDate(checkOutField.getText());
                int guests = (int) guestSpinner.getValue();
                PaymentMethod pm = PaymentMethod.valueOf((String) payCombo.getSelectedItem());

                Reservation res = hotelService.bookRoom(custId, roomNo, ci, co, guests, pm);
                Optional<Payment> pay = hotelService.getPaymentByBookingId(res.getBookingId());

                // Receipt dialog
                String receipt = res.toReceiptString() + "\n" +
                        pay.map(Payment::toReceiptString).orElse("");
                JTextArea ta = new JTextArea(receipt);
                ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                ta.setEditable(false);
                ta.setBackground(C_SURFACE);
                ta.setForeground(C_TEXT);
                JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                        "Booking Confirmed!", JOptionPane.INFORMATION_MESSAGE);

                rebuildRoomCombo(roomCombo);
                tabbedPane.setComponentAt(0, buildDashboardTab());
                tabbedPane.setComponentAt(3, buildReservationsTab());
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        panel.add(new JScrollPane(form), BorderLayout.CENTER);
        return panel;
    }

    private JComboBox<String> buildRoomCombo() {
        JComboBox<String> cb = new JComboBox<>();
        rebuildRoomCombo(cb);
        styleCombo(cb);
        return cb;
    }

    private void rebuildRoomCombo(JComboBox<String> cb) {
        cb.removeAllItems();
        hotelService.getAvailableRooms().forEach(r -> cb.addItem(r.getRoomNumber() + " – " + r.getCategory() +
                " – ₹" + String.format("%,.0f", r.getPricePerNight())));
    }

    private String extractRoomNumber(String item) {
        if (item == null)
            throw new IllegalArgumentException("Please select a room.");
        return item.split("–")[0].trim();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // RESERVATIONS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private DefaultTableModel reservationTableModel;

    private JPanel buildReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JTextField searchField = styledField();
        searchField.setPreferredSize(new Dimension(220, 34));
        JButton searchBtn = styledButton("Search by Name", C_PRIMARY);
        JButton refreshBtn = styledButton("Show All", C_SECONDARY);
        JButton cancelBtn = styledButton("Cancel Reservation", C_ERROR);
        JButton receiptBtn = styledButton("View Receipt", C_GOLD);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBar.setOpaque(false);
        topBar.add(new JLabel("Search Customer:"));
        topBar.add(searchField);
        topBar.add(searchBtn);
        topBar.add(refreshBtn);
        topBar.add(cancelBtn);
        topBar.add(receiptBtn);

        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = { "Booking ID", "Customer ID", "Room", "Check-In", "Check-Out", "Nights", "Amount", "Status" };
        reservationTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(reservationTableModel);
        populateReservationsTable(hotelService.getAllReservations());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            String name = searchField.getText().trim();
            if (name.isEmpty()) {
                showInfo("Enter a customer name.");
                return;
            }
            populateReservationsTable(hotelService.searchReservationsByCustomerName(name));
        });
        refreshBtn.addActionListener(e -> populateReservationsTable(hotelService.getAllReservations()));

        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a reservation.");
                return;
            }
            String bid = (String) reservationTableModel.getValueAt(row, 0);
            String reason = JOptionPane.showInputDialog(this,
                    "Reason for cancellation:", "Cancel Reservation", JOptionPane.QUESTION_MESSAGE);
            if (reason == null)
                return;
            try {
                hotelService.cancelReservation(bid, reason);
                populateReservationsTable(hotelService.getAllReservations());
                tabbedPane.setComponentAt(0, buildDashboardTab());
                tabbedPane.setComponentAt(1, buildRoomsTab());
                showSuccess("Reservation " + bid + " cancelled. Refund initiated.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        receiptBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a reservation.");
                return;
            }
            String bid = (String) reservationTableModel.getValueAt(row, 0);
            hotelService.getReservationById(bid).ifPresent(res -> {
                String receipt = res.toReceiptString() + "\n" +
                        hotelService.getPaymentByBookingId(bid)
                                .map(Payment::toReceiptString).orElse("");
                JTextArea ta = new JTextArea(receipt);
                ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                ta.setEditable(false);
                ta.setBackground(C_SURFACE);
                ta.setForeground(C_TEXT);
                JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                        "Receipt – " + bid, JOptionPane.PLAIN_MESSAGE);
            });
        });

        return panel;
    }

    private void populateReservationsTable(List<Reservation> list) {
        reservationTableModel.setRowCount(0);
        list.forEach(r -> reservationTableModel.addRow(new Object[] {
                r.getBookingId(), r.getCustomerId(), r.getRoomNumber(),
                r.getCheckInDate().format(Reservation.DATE_FMT),
                r.getCheckOutDate().format(Reservation.DATE_FMT),
                r.getNumberOfNights(),
                "₹" + String.format("%,.2f", r.getTotalAmount()),
                r.getStatus()
        }));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // CUSTOMERS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private DefaultTableModel customerTableModel;

    private JPanel buildCustomersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JButton addBtn = styledButton("Register Customer", C_SECONDARY);
        JButton detailBtn = styledButton("View Details", C_PRIMARY);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBar.setOpaque(false);
        topBar.add(addBtn);
        topBar.add(detailBtn);
        panel.add(topBar, BorderLayout.NORTH);

        String[] cols = { "Customer ID", "Name", "Phone", "Email", "Bookings" };
        customerTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(customerTableModel);
        populateCustomerTable();
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        addBtn.addActionListener(e -> {
            showRegisterCustomerDialog(false);
            populateCustomerTable();
        });

        detailBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showInfo("Please select a customer.");
                return;
            }
            String cid = (String) customerTableModel.getValueAt(row, 0);
            hotelService.getCustomerById(cid).ifPresent(c -> {
                List<Reservation> rlist = hotelService.getReservationsByCustomer(cid);
                StringBuilder sb = new StringBuilder(c.toDetailedString());
                sb.append("\n\n  Reservations:\n");
                rlist.forEach(r -> sb.append("  ").append(r).append("\n"));
                JTextArea ta = new JTextArea(sb.toString());
                ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
                ta.setEditable(false);
                ta.setBackground(C_SURFACE);
                ta.setForeground(C_TEXT);
                JOptionPane.showMessageDialog(this, new JScrollPane(ta),
                        "Customer – " + cid, JOptionPane.PLAIN_MESSAGE);
            });
        });

        return panel;
    }

    private void populateCustomerTable() {
        customerTableModel.setRowCount(0);
        hotelService.getAllCustomers().forEach(c -> customerTableModel.addRow(new Object[] {
                c.getCustomerId(), c.getName(), c.getPhone(), c.getEmail(), c.getBookingIds().size()
        }));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PAYMENTS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildPaymentsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] cols = { "Payment ID", "Booking ID", "Amount", "Method", "Status", "Txn Reference", "Time" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(model);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        hotelService.getAllPayments().forEach(p -> model.addRow(new Object[] {
                p.getPaymentId(), p.getBookingId(),
                "₹" + String.format("%,.2f", p.getAmount()),
                p.getMethod(), p.getStatus(),
                p.getTransactionReference() != null ? p.getTransactionReference() : "—",
                p.getTransactionTime().format(dtf)
        }));

        // Summary bar
        double totalRev = hotelService.getTotalRevenue();
        JLabel revLabel = new JLabel("Total Revenue Collected: ₹" + String.format("%,.2f", totalRev));
        revLabel.setFont(F_HEAD);
        revLabel.setForeground(C_PRIMARY);
        revLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        panel.add(revLabel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // REPORTS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(C_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextArea reportArea = new JTextArea();
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportArea.setEditable(false);
        reportArea.setBackground(C_SURFACE);
        reportArea.setForeground(C_TEXT);
        reportArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton resBtn = styledButton("Reservation Report", C_PRIMARY);
        JButton revBtn = styledButton("Revenue by Category", C_SECONDARY);
        JButton expBtn = styledButton("Export to File", C_GOLD);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(resBtn);
        btnPanel.add(revBtn);
        btnPanel.add(expBtn);

        panel.add(btnPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        resBtn.addActionListener(e -> {
            reportArea.setText(hotelService.generateReservationReport());
        });

        revBtn.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("GRAND HORIZON HOTEL – REVENUE BY CATEGORY\n");
            sb.append("=".repeat(50)).append("\n");
            Map<RoomCategory, Double> rev = hotelService.getRevenueByCategory();
            Map<RoomCategory, Long> cnt = hotelService.getBookingCountByCategory();
            for (RoomCategory cat : RoomCategory.values()) {
                sb.append(String.format("  %-10s : ₹%12.2f  (%d bookings)%n",
                        cat, rev.getOrDefault(cat, 0.0), cnt.getOrDefault(cat, 0L)));
            }
            sb.append("-".repeat(50)).append("\n");
            sb.append(String.format("  %-10s : ₹%12.2f%n", "TOTAL", hotelService.getTotalRevenue()));
            reportArea.setText(sb.toString());
        });

        expBtn.addActionListener(e -> {
            hotelService.exportReservationReport();
            showSuccess("Report exported to reports/ directory.");
        });

        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // REGISTER CUSTOMER DIALOG
    // ═══════════════════════════════════════════════════════════════════════════
    private void showRegisterCustomerDialog(boolean withLogin) {
        JDialog dlg = new JDialog(this, "Register New Customer", true);
        dlg.setSize(500, withLogin ? 650 : 550);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(C_SURFACE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(C_SURFACE);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = styledField();
        JTextField emailF = styledField();
        JTextField phoneF = styledField();
        JTextField addrF = styledField();
        JComboBox<String> idTypeC = new JComboBox<>(
                new String[] { "Aadhaar Card", "PAN Card", "Passport", "Voter ID", "Driving License" });
        styleCombo(idTypeC);
        JTextField idNumF = styledField();
        JTextField userF = withLogin ? styledField() : null;
        JPasswordField passF = withLogin ? new JPasswordField() : null;

        int r = 0;
        addFormRow(form, gc, r++, "Full Name *", nameF);
        addFormRow(form, gc, r++, "Email *", emailF);
        addFormRow(form, gc, r++, "Phone (10-digit)*", phoneF);
        addFormRow(form, gc, r++, "Address", addrF);
        addFormRow(form, gc, r++, "ID Proof Type *", idTypeC);
        addFormRow(form, gc, r++, "ID Number *", idNumF);
        if (withLogin) {
            addFormRow(form, gc, r++, "Username *", userF);
            addFormRow(form, gc, r++, "Password *", passF);
        }

        JButton saveBtn = styledButton("Register", C_SECONDARY);
        JButton cancelBtn = styledButton("Cancel", C_TEXT_SEC);
        JLabel errLbl = new JLabel("");
        errLbl.setFont(F_SMALL);
        errLbl.setForeground(C_ERROR);

        gc.gridx = 0;
        gc.gridy = r;
        gc.gridwidth = 2;
        form.add(errLbl, gc);
        r++;

        JPanel btns = new JPanel(new FlowLayout());
        btns.setOpaque(false);
        btns.add(saveBtn);
        btns.add(cancelBtn);
        gc.gridy = r;
        form.add(btns, gc);

        saveBtn.addActionListener(e -> {
            try {
                Customer c = hotelService.registerCustomer(
                        nameF.getText().trim(), emailF.getText().trim(),
                        phoneF.getText().trim(), addrF.getText().trim(),
                        (String) idTypeC.getSelectedItem(), idNumF.getText().trim());

                if (withLogin && userF != null && passF != null) {
                    String uname = userF.getText().trim();
                    String upass = new String(passF.getPassword());
                    if (!uname.isEmpty() && upass.length() >= 6) {
                        hotelService.registerUser(uname, upass, c.getCustomerId());
                    }
                }
                dlg.dispose();
                showSuccess("Customer registered: " + c.getCustomerId() + " – " + c.getName());
            } catch (Exception ex) {
                errLbl.setText(ex.getMessage());
            }
        });
        cancelBtn.addActionListener(e -> dlg.dispose());

        dlg.add(new JScrollPane(form));
        dlg.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // UI HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setBackground(C_BG);
        f.setForeground(C_TEXT);
        f.setCaretColor(C_PRIMARY);
        f.setFont(F_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(C_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        f.setPreferredSize(new Dimension(220, 40));
        return f;
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(C_BG);
        cb.setForeground(C_TEXT);
        cb.setFont(F_BODY);
        cb.setPreferredSize(new Dimension(200, 40));
    }

    private void styleSpinner(JSpinner sp) {
        sp.setBackground(C_BG);
        sp.setForeground(C_TEXT);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setBackground(C_BG);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setForeground(C_TEXT);
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(F_BODY);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorderPainted(false);
        b.setOpaque(true);

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                b.setBackground(bg.darker());
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(C_SURFACE);
        t.setForeground(C_TEXT);
        t.setFont(F_BODY);
        t.setRowHeight(35);
        t.setGridColor(C_BORDER);
        t.setSelectionBackground(C_PRIMARY);
        t.setSelectionForeground(Color.WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(C_BG);
        t.getTableHeader().setForeground(C_PRIMARY);
        t.getTableHeader().setFont(F_HEAD);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        return t;
    }

    private void addFormRow(JPanel form, GridBagConstraints gc,
            int row, String labelText, JComponent field) {
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0.3;
        JLabel label = new JLabel(labelText);
        label.setFont(F_BODY);
        label.setForeground(C_TEXT);
        form.add(label, gc);
        gc.gridx = 1;
        gc.weightx = 0.7;
        form.add(field, gc);
    }

    private LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s.trim(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + s + " (use dd-MM-yyyy)");
        }
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.PLAIN_MESSAGE);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // Set global UI defaults for professional look
        UIManager.put("Panel.background", new Color(245, 245, 245));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", new Color(33, 33, 33));
        UIManager.put("Button.background", new Color(25, 118, 210));
        UIManager.put("Button.foreground", Color.WHITE);

        SwingUtilities.invokeLater(HotelManagementSystem::new);
    }
}