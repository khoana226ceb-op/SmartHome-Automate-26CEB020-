package view;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {

    // Màu dùng chung cho giao diện
    private final Color NAVY = new Color(31, 58, 95);
    private final Color BLUE = new Color(47, 128, 237);
    private final Color BACKGROUND = new Color(237, 243, 248);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(39, 174, 96);
    private final Color RED = new Color(214, 69, 69);
    private final Color GRAY = new Color(107, 114, 128);

    // Các lớp dùng để làm việc với dữ liệu
    private DeviceDAO deviceDAO = new DeviceDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    // Các thành phần dùng cho thông báo
    private JPanel alertPanel;
    private JLabel lblAlert;
    private Timer alertTimer;
    private boolean borderRed = true;
    private int blinkCount = 0;

    // Các thành phần dùng cho nút điều khiển
    private JButton btnTurnOn;
    private JButton btnTurnOff;

    // Các ô thống kê trên màn hình
    private JLabel lblTotalDevices;
    private JLabel lblOnDevices;
    private JLabel lblOffDevices;
    private JLabel lblAlerts;

    // Danh sách thiết bị đang hiển thị
    private ArrayList<SmartDevice> currentDevices = new ArrayList<>();

    // Thành phần của tab thiết bị
    private JTable tblDevices;
    private DefaultTableModel deviceTableModel;
    private JComboBox<Room> cbFilterRoom, cbRoomInput;
    private JComboBox<String> cbDeviceType;
    private JTextField txtSearch, txtDeviceId, txtDeviceName, txtParamValue;
    private JLabel lblParamName;

    // Thành phần của tab lịch sử
    private JTable tblLogs;
    private DefaultTableModel logTableModel;

    // Thành phần của tab quản lý phòng
    private JTable tblRooms;
    private DefaultTableModel roomTableModel;
    private JTextField txtRoomName;
    private JTextField txtRoomDescription;

    // ==================== KHỞI TẠO CHƯƠNG TRÌNH ====================
    // Tạo cửa sổ chính và mở 3 tab của phần mềm
    public MainFrame() {
        // Cài đặt cửa sổ chính
        setTitle("HỆ THỐNG QUẢN LÝ NHÀ THÔNG MINH (SMART HOME)");
        setSize(1250, 750);
        setMinimumSize(new Dimension(1100, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);
        setLocationRelativeTo(null);
    
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản Lý & Điều Khiển Thiết Bị", createDevicePanel());
        tabbedPane.addTab("Lịch Sử Hoạt Động", createLogPanel());
        tabbedPane.addTab(
                "Quản Lý Phòng",
                createRoomPanel()
        );
    
        // Tự động tải lại lịch sử mỗi khi chuyển sang Tab 2
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                loadLogsToTable();
            }
        });
    
        add(tabbedPane);
        loadRooms();
        loadRoomsToTable();
        loadDevicesToTable();
        loadLogsToTable();
    }

    // ==================== TẠO GIAO DIỆN ====================
    // Tạo giao diện quản lý và điều khiển thiết bị
    private JPanel createDevicePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(BACKGROUND);
    
        // 1. TOP PANEL: Tìm kiếm & Lọc theo phòng
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(WHITE);
        topPanel.setBorder(BorderFactory.createTitledBorder("Bộ lọc & Tìm kiếm"));
    
        topPanel.add(new JLabel("Lọc theo phòng:"));
        cbFilterRoom = new JComboBox<>();
        topPanel.add(cbFilterRoom);
    
        topPanel.add(new JLabel("Tìm tên/mã:"));
        txtSearch = new JTextField(15);
        topPanel.add(txtSearch);
    
        JButton btnFilter = new JButton("Tìm / Lọc");
        JButton btnResetFilter = new JButton("Hiện tất cả");
        topPanel.add(btnFilter);
        topPanel.add(btnResetFilter);
    
        // Khu vực phía trên: thống kê, thông báo và tìm kiếm
        JPanel summaryAlertPanel = new JPanel(new BorderLayout(0, 8));
        summaryAlertPanel.setBackground(BACKGROUND);
        summaryAlertPanel.add(createSummaryPanel(), BorderLayout.NORTH);
        summaryAlertPanel.add(createAlertPanel(), BorderLayout.SOUTH);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.setBackground(BACKGROUND);
        northPanel.add(summaryAlertPanel, BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.SOUTH);

        mainPanel.add(northPanel, BorderLayout.NORTH);
    
        // 2. CENTER PANEL: Bảng danh sách thiết bị
        String[] columns = {"Mã TB", "Tên Thiết Bị", "Loại", "Phòng", "Trạng Thái Hoạt Động"};
        deviceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    
        //Làm đẹp bảng thiết bị
        tblDevices = new JTable(deviceTableModel);
    
        styleTable(tblDevices);
        //Tô màu trạng thái thiết bị
        DefaultTableCellRenderer statusRenderer =
                new DefaultTableCellRenderer() {
    
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
    
                        super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus, row, column
                        );
    
                        String status = String.valueOf(value).toUpperCase();
    
                        if (status.contains("CẢNH BÁO")
                                || status.contains("PHÁT HIỆN")) {
    
                            setForeground(RED);
    
                        } else if (status.contains("ĐANG BẬT")
                                || status.contains("ĐÃ KHÓA")
                                || status.contains("ĐANG QUÉT")) {
    
                            setForeground(GREEN);
    
                        } else {
    
                            setForeground(GRAY);
                        }
    
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
    
                        return this;
                    }
                };
    
        tblDevices.getColumnModel()
                .getColumn(4)
                .setCellRenderer(statusRenderer);
    
        tblDevices.getColumnModel().getColumn(0).setPreferredWidth(90);
        tblDevices.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblDevices.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblDevices.getColumnModel().getColumn(3).setPreferredWidth(150);
        tblDevices.getColumnModel().getColumn(4).setPreferredWidth(230);
        mainPanel.add(new JScrollPane(tblDevices), BorderLayout.CENTER);
    
        // 3. PANEL BÊN PHẢI: Form và các nút điều khiển
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(360, 0));
        rightPanel.setBackground(BACKGROUND);

        // 3a. Form thông tin thiết bị
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 6, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin thiết bị"));
        formPanel.setBackground(WHITE);

        formPanel.add(new JLabel("Mã thiết bị:"));
        txtDeviceId = new JTextField();
        formPanel.add(txtDeviceId);

        formPanel.add(new JLabel("Tên thiết bị:"));
        txtDeviceName = new JTextField();
        formPanel.add(txtDeviceName);

        formPanel.add(new JLabel("Loại thiết bị:"));
        cbDeviceType = new JComboBox<>(new String[]{"LIGHT", "FAN", "AC", "LOCK", "SENSOR"});
        formPanel.add(cbDeviceType);

        formPanel.add(new JLabel("Phòng lắp đặt:"));
        cbRoomInput = new JComboBox<>();
        formPanel.add(cbRoomInput);

        lblParamName = new JLabel("Độ sáng (0-100):");
        formPanel.add(lblParamName);
        txtParamValue = new JTextField("50");
        formPanel.add(txtParamValue);

        JButton btnAdd = new JButton("Thêm Mới");
        JButton btnUpdate = new JButton("Cập Nhật");
        formPanel.add(btnAdd);
        formPanel.add(btnUpdate);

        // 3b. Các nút điều khiển thiết bị
        JPanel controlPanel = new JPanel(new GridLayout(3, 2, 6, 8));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Điều khiển thiết bị đang chọn"));
        controlPanel.setBackground(WHITE);

        btnTurnOn = new JButton("BẬT / KHÓA");
        btnTurnOff = new JButton("TẮT / MỞ KHÓA");
        JButton btnAdjust = new JButton("Chỉnh Thông Số");
        JButton btnSimulateMotion = new JButton("Giả lập Chuyển động");
        JButton btnDelete = new JButton("Xóa Thiết Bị");
        JButton btnClearForm = new JButton("Làm Mới Form");

        controlPanel.add(btnTurnOn);
        controlPanel.add(btnTurnOff);
        controlPanel.add(btnAdjust);
        controlPanel.add(btnSimulateMotion);
        controlPanel.add(btnDelete);
        controlPanel.add(btnClearForm);

        // Giữ hai panel rộng bằng nhau và xếp theo chiều dọc
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, formPanel.getPreferredSize().height));
        controlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, controlPanel.getPreferredSize().height));

        rightPanel.add(formPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        rightPanel.add(controlPanel);

        mainPanel.add(rightPanel, BorderLayout.EAST);

        // --- XỬ LÝ SỰ KIỆN ---
        cbDeviceType.addActionListener(e -> updateParamLabel());
    
        tblDevices.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblDevices.getSelectedRow();
                if (row >= 0) {
                    SmartDevice d = currentDevices.get(row);
                    updateControlButtonText(d);
                    txtDeviceId.setText(d.getDeviceId());
                    txtDeviceId.setEditable(false);
                    txtDeviceName.setText(d.getName());
                    cbDeviceType.setSelectedItem(d.getDeviceType());
                    cbDeviceType.setEnabled(false);
    
                    for (int i = 0; i < cbRoomInput.getItemCount(); i++) {
                        if (cbRoomInput.getItemAt(i).getRoomId() == d.getRoomId()) {
                            cbRoomInput.setSelectedIndex(i);
                            break;
                        }
                    }
    
                    if (d instanceof SmartLight) txtParamValue.setText(String.valueOf(((SmartLight) d).getBrightness()));
                    else if (d instanceof SmartFan) txtParamValue.setText(String.valueOf(((SmartFan) d).getSpeed()));
                    else if (d instanceof SmartAirConditioner) txtParamValue.setText(String.valueOf(((SmartAirConditioner) d).getTemperature()));
                    else txtParamValue.setText("0");
                }
            }
        });
        btnFilter.addActionListener(e -> loadDevicesToTable());
        btnResetFilter.addActionListener(e -> {
            cbFilterRoom.setSelectedIndex(0);
            txtSearch.setText("");
            loadDevicesToTable();
        });
    
        btnClearForm.addActionListener(e -> clearForm());
    
        btnAdd.addActionListener(e -> handleAddDevice());
        btnUpdate.addActionListener(e -> handleUpdateDevice());
        btnDelete.addActionListener(e -> handleDeleteDevice());
    
        // Áp dụng tính Đa hình khi điều khiển Bật/Tắt
        btnTurnOn.addActionListener(e -> handleTogglePower(true));
        btnTurnOff.addActionListener(e -> handleTogglePower(false));
        btnAdjust.addActionListener(e -> handleAdjustParameter());
        btnSimulateMotion.addActionListener(e -> handleSimulateMotion());
    
        return mainPanel;
    }

    // Tạo giao diện xem lịch sử hoạt động
    private JPanel createLogPanel() {
    
        JPanel panel = new JPanel(new BorderLayout(10, 12));
    
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
    
        panel.setBackground(BACKGROUND);
    
        // 1. TIÊU ĐỀ TRANG
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
    
        headerPanel.setBackground(BACKGROUND);
    
        JLabel lblTitle = new JLabel("LỊCH SỬ HOẠT ĐỘNG");
    
        lblTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );
    
        lblTitle.setForeground(NAVY);
    
        JLabel lblDescription = new JLabel(
                "Theo dõi các thao tác và cảnh báo của hệ thống."
        );
    
        lblDescription.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );
    
        lblDescription.setForeground(GRAY);
    
        headerPanel.add(lblTitle);
        headerPanel.add(lblDescription);
    
        panel.add(headerPanel, BorderLayout.NORTH);
    
    
        // 2. TẠO BẢNG LỊCH SỬ
        String[] cols = {
                "Mã Log",
                "Mã Thiết Bị",
                "Hành Động",
                "Chi Tiết",
                "Thời Gian"
        };
    
        logTableModel = new DefaultTableModel(cols, 0) {
    
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    
        tblLogs = new JTable(logTableModel);
    
        // Dùng lại hàm định dạng bảng ở bước 2
        styleTable(tblLogs);
    
        tblLogs.setAutoCreateRowSorter(true);
    
        tblLogs.getColumnModel().getColumn(0)
                .setPreferredWidth(70);
    
        tblLogs.getColumnModel().getColumn(1)
                .setPreferredWidth(100);
    
        tblLogs.getColumnModel().getColumn(2)
                .setPreferredWidth(150);
    
        tblLogs.getColumnModel().getColumn(3)
                .setPreferredWidth(300);
    
        tblLogs.getColumnModel().getColumn(4)
                .setPreferredWidth(170);
    
    
        // 3. THANH CUỐI TRANG
        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
    
        bottomPanel.setBackground(BACKGROUND);
    
        JButton btnRefresh = new JButton("Làm mới lịch sử");
    
        JButton btnClearLogs = new JButton("Xóa toàn bộ lịch sử");
    
        styleButton(btnRefresh, BLUE);
        styleButton(btnClearLogs, RED);
    
        // Nút làm mới
        btnRefresh.addActionListener(e -> {
            loadLogsToTable();
    
            showNotice(
                    "Đã làm mới danh sách lịch sử!",
                    "success",
                    false
            );
        });
    
        // Nút xóa toàn bộ lịch sử
        btnClearLogs.addActionListener(e -> {
    
            if (logTableModel.getRowCount() == 0) {
    
                JOptionPane.showMessageDialog(
                        this,
                        "Danh sách lịch sử hiện đang trống!"
                );
    
                return;
            }
    
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn xóa toàn bộ lịch sử?",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
    
            if (confirm == JOptionPane.YES_OPTION) {
    
                if (logDAO.clearAllLogs()) {
    
                    loadLogsToTable();
    
                    showNotice(
                            "Đã xóa toàn bộ lịch sử hoạt động!",
                            "success",
                            false
                    );
    
                } else {
    
                    showNotice(
                            "Không thể xóa lịch sử hoạt động!",
                            "danger",
                            false
                    );
                }
            }
        });
    
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClearLogs);
    
    
        // 4. ĐƯA CÁC THÀNH PHẦN VÀO GIAO DIỆN
        panel.add(
                new JScrollPane(tblLogs),
                BorderLayout.CENTER
        );
    
        panel.add(
                bottomPanel,
                BorderLayout.SOUTH
        );
    
        return panel;
    }

    // Tạo giao diện quản lý phòng
    private JPanel createRoomPanel() {
    
        JPanel panel = new JPanel(new BorderLayout(10, 10));
    
        panel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
    
        panel.setBackground(BACKGROUND);
    
    
        // 1. TIÊU ĐỀ
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
    
        headerPanel.setBackground(BACKGROUND);
    
        JLabel lblTitle = new JLabel("QUẢN LÝ PHÒNG");
    
        lblTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );
    
        lblTitle.setForeground(NAVY);
    
        JLabel lblDescription = new JLabel(
                "Thêm, chỉnh sửa và quản lý các phòng trong nhà thông minh."
        );
    
        lblDescription.setForeground(GRAY);
    
        headerPanel.add(lblTitle);
        headerPanel.add(lblDescription);
    
    
        // 2. FORM THÔNG TIN PHÒNG
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    
        formPanel.setBackground(WHITE);
    
        formPanel.setBorder(
                BorderFactory.createTitledBorder("Thông tin phòng")
        );
    
        formPanel.add(new JLabel("Tên phòng:"));
    
        txtRoomName = new JTextField();
        formPanel.add(txtRoomName);
    
        formPanel.add(new JLabel("Mô tả:"));
    
        txtRoomDescription = new JTextField();
        formPanel.add(txtRoomDescription);
    
    
        // 3. GỘP TIÊU ĐỀ VÀ FORM
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
    
        topPanel.setBackground(BACKGROUND);
    
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
    
    
        // 4. BẢNG DANH SÁCH PHÒNG
        String[] columns = {
                "Mã Phòng",
                "Tên Phòng",
                "Mô Tả"
        };
    
        roomTableModel = new DefaultTableModel(columns, 0) {
    
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    
        tblRooms = new JTable(roomTableModel);
    
        styleTable(tblRooms);
    
        tblRooms.setRowHeight(35);
    
        tblRooms.getColumnModel().getColumn(0)
                .setPreferredWidth(90);
    
        tblRooms.getColumnModel().getColumn(1)
                .setPreferredWidth(180);
    
        tblRooms.getColumnModel().getColumn(2)
                .setPreferredWidth(350);
    
    
        // Chọn phòng trên bảng để hiển thị thông tin
        tblRooms.addMouseListener(new MouseAdapter() {
    
            @Override
            public void mouseClicked(MouseEvent e) {
    
                int row = tblRooms.getSelectedRow();
    
                if (row >= 0) {
    
                    txtRoomName.setText(
                            roomTableModel.getValueAt(row, 1).toString()
                    );
    
                    txtRoomDescription.setText(
                            roomTableModel.getValueAt(row, 2) == null
                                    ? ""
                                    : roomTableModel.getValueAt(row, 2).toString()
                    );
                }
            }
        });
    
    
        // 5. CÁC NÚT CHỨC NĂNG
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
    
        buttonPanel.setBackground(BACKGROUND);
    
        JButton btnAddRoom = new JButton("Thêm phòng");
        JButton btnUpdateRoom = new JButton("Cập nhật");
        JButton btnDeleteRoom = new JButton("Xóa phòng");
        JButton btnClearRoom = new JButton("Làm mới");
    
    
        styleButton(btnAddRoom, BLUE);
        styleButton(btnUpdateRoom, GREEN);
        styleButton(btnDeleteRoom, RED);
        styleButton(btnClearRoom, GRAY);
    
    
        // 6. XỬ LÝ SỰ KIỆN
        btnAddRoom.addActionListener(e -> handleAddRoom());
    
        btnUpdateRoom.addActionListener(e -> handleUpdateRoom());
    
        btnDeleteRoom.addActionListener(e -> handleDeleteRoom());
    
        btnClearRoom.addActionListener(e -> clearRoomForm());
    
    
        buttonPanel.add(btnAddRoom);
        buttonPanel.add(btnUpdateRoom);
        buttonPanel.add(btnDeleteRoom);
        buttonPanel.add(btnClearRoom);
    
    
        // 7. ĐƯA CÁC THÀNH PHẦN VÀO PANEL
        panel.add(topPanel, BorderLayout.NORTH);
    
        panel.add(
                new JScrollPane(tblRooms),
                BorderLayout.CENTER
        );
    
        panel.add(buttonPanel, BorderLayout.SOUTH);
    
        return panel;
    }

    // ==================== CÁC HÀM HỖ TRỢ GIAO DIỆN ====================
    // Tạo thanh thông báo bên dưới thẻ thống kê
    private JPanel createAlertPanel() {

        alertPanel = new JPanel(new BorderLayout());
        alertPanel.setBackground(new Color(234, 245, 239));

        lblAlert = new JLabel(
                "  HỆ THỐNG HOẠT ĐỘNG BÌNH THƯỜNG"
        );

        lblAlert.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        lblAlert.setOpaque(true);
        lblAlert.setBackground(new Color(234, 245, 239));
        lblAlert.setForeground(new Color(46, 107, 76));
        lblAlert.setBorder(
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        );

        alertPanel.setBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 220, 201), 1
                )
        );

        alertPanel.add(lblAlert, BorderLayout.CENTER);
        alertPanel.setPreferredSize(new Dimension(0, 45));

        return alertPanel;
    }

    // Hiển thị thông báo màu và hiệu ứng nháy viền
    private void showNotice(
            String message,
            String type,
            boolean blink
    ) {
    
        if (alertTimer != null) {
            alertTimer.stop();
        }
    
        Color bg;
        Color fg;
        Color border;
    
        if (type.equals("success")) {

            bg = new Color(234, 245, 239);
            fg = new Color(46, 107, 76);
            border = new Color(190, 220, 201);

        } else if (type.equals("warning")) {

            bg = new Color(255, 244, 229);
            fg = new Color(153, 95, 30);
            border = new Color(240, 205, 153);

        } else if (type.equals("danger")) {

            bg = new Color(253, 236, 236);
            fg = new Color(183, 48, 48);
            border = new Color(226, 160, 160);

        } else {

            bg = new Color(235, 243, 251);
            fg = NAVY;
            border = new Color(185, 207, 231);
        }
    
        lblAlert.setText("  " + message);
        lblAlert.setBackground(bg);
        lblAlert.setForeground(fg);
        alertPanel.setBackground(bg);
    
        alertPanel.setBorder(
                BorderFactory.createLineBorder(border, 1)
        );
    
        if (blink) {
    
            blinkCount = 0;
            borderRed = true;
    
            alertTimer = new Timer(400, e -> {
    
                borderRed = !borderRed;
    
                Color blinkColor = borderRed
                        ? RED
                        : new Color(253, 210, 210);
    
                alertPanel.setBorder(
                        BorderFactory.createLineBorder(
                                blinkColor, 3
                        )
                );
    
                blinkCount++;
    
                if (blinkCount >= 8) {
    
                    alertTimer.stop();
    
                    alertPanel.setBorder(
                            BorderFactory.createLineBorder(
                                    RED, 2
                            )
                    );
                }
            });
    
            alertTimer.start();
        }
    }

    // Tạo hàng gồm 4 ô thống kê
    private JPanel createSummaryPanel() {
    
        JPanel panel = new JPanel(
                new GridLayout(1, 4, 10, 0)
        );
    
        panel.setBackground(BACKGROUND);
    
        lblTotalDevices = new JLabel("0");
        lblOnDevices = new JLabel("0");
        lblOffDevices = new JLabel("0");
        lblAlerts = new JLabel("0");
    
        panel.add(createSummaryCard(
                "TỔNG THIẾT BỊ",
                lblTotalDevices,
                BLUE
        ));
    
        panel.add(createSummaryCard(
                "ĐANG BẬT",
                lblOnDevices,
                GREEN
        ));
    
        panel.add(createSummaryCard(
                "ĐANG TẮT",
                lblOffDevices,
                GRAY
        ));
    
        panel.add(createSummaryCard(
                "CẢNH BÁO",
                lblAlerts,
                RED
        ));
    
        return panel;
    }

    // Tạo một ô thống kê
    private JPanel createSummaryCard(
            String title,
            JLabel value,
            Color color
    ) {
    
        JPanel card = new JPanel(new GridLayout(2, 1));
    
        card.setBackground(WHITE);
    
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 4, 0, 0, color
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12
                        )
                )
        );
    
        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(GRAY);
    
        value.setFont(
                new Font("Segoe UI", Font.BOLD, 23)
        );
    
        value.setForeground(color);
    
        card.add(lblTitle);
        card.add(value);
    
        return card;
    }

    // Chỉnh cách hiển thị chung cho các bảng
    private void styleTable(JTable table) {

        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(NAVY);
        table.setGridColor(new Color(220, 228, 238));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);

        // Định dạng tiêu đề để chữ không bị chìm trên nền trắng của Windows
        table.getTableHeader().setDefaultRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable tbl,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column) {

                        JLabel label = (JLabel) super.getTableCellRendererComponent(
                                tbl, value, isSelected, hasFocus, row, column
                        );

                        label.setHorizontalAlignment(SwingConstants.CENTER);
                        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                        label.setForeground(Color.WHITE);
                        label.setBackground(NAVY);
                        label.setOpaque(true);
                        label.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(
                                        0, 0, 1, 1, new Color(65, 88, 120)
                                ),
                                BorderFactory.createEmptyBorder(6, 8, 6, 8)
                        ));

                        return label;
                    }
                }
        );

        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);
    }

    // Chỉnh màu và kiểu chữ cho nút
    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(color.darker());
        button.setBackground(WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder
                (
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
                )
        );
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Đổi tên nút theo loại thiết bị đang chọn
    private void updateControlButtonText(SmartDevice d) {
    
        String type = d.getDeviceType();
    
        if ("LIGHT".equals(type)) {
    
            btnTurnOn.setText("BẬT ĐÈN");
            btnTurnOff.setText("TẮT ĐÈN");
    
        } else if ("FAN".equals(type)) {
    
            btnTurnOn.setText("BẬT QUẠT");
            btnTurnOff.setText("TẮT QUẠT");
    
        } else if ("AC".equals(type)) {
    
            btnTurnOn.setText("BẬT ĐIỀU HÒA");
            btnTurnOff.setText("TẮT ĐIỀU HÒA");
    
        } else if ("LOCK".equals(type)) {
    
            btnTurnOn.setText("KHÓA CỬA");
            btnTurnOff.setText("MỞ KHÓA");
    
        } else if ("SENSOR".equals(type)) {
    
            btnTurnOn.setText("BẬT CẢM BIẾN");
            btnTurnOff.setText("TẮT CẢM BIẾN");
        }
    }

    // ==================== TẢI VÀ CẬP NHẬT DỮ LIỆU ====================
    // Đổi nhãn thông số theo loại thiết bị
    private void updateParamLabel() {
        String type = (String) cbDeviceType.getSelectedItem();
        if ("LIGHT".equals(type)) lblParamName.setText("Độ sáng (0-100):");
        else if ("FAN".equals(type)) lblParamName.setText("Tốc độ quạt (1-3):");
        else if ("AC".equals(type)) lblParamName.setText("Nhiệt độ (16-30):");
        else lblParamName.setText("Thông số (Không cần):");
    }

    // Tải danh sách phòng vào các ComboBox
    private void loadRooms() {
        cbFilterRoom.removeAllItems();
        cbRoomInput.removeAllItems();
        cbFilterRoom.addItem(new Room(0, "-- Tất cả các phòng --", ""));
        for (Room r : roomDAO.getAllRooms()) {
            cbFilterRoom.addItem(r);
            cbRoomInput.addItem(r);
        }
    }

    // Tải danh sách phòng lên bảng quản lý phòng
    private void loadRoomsToTable() {
    
        roomTableModel.setRowCount(0);
    
        ArrayList<Room> rooms = roomDAO.getAllRooms();
    
        for (Room r : rooms) {
    
            roomTableModel.addRow(new Object[]{
                    r.getRoomId(),
                    r.getRoomName(),
                    r.getDescription()
            });
        }
    }

    // Tải danh sách thiết bị lên bảng
    private void loadDevicesToTable() {
        deviceTableModel.setRowCount(0);
        Room selectedRoom = (Room) cbFilterRoom.getSelectedItem();
        int roomId = (selectedRoom != null) ? selectedRoom.getRoomId() : 0;
        currentDevices = deviceDAO.getDevices(roomId, txtSearch.getText());
        updateSummaryCards();
    
        // Thể hiện tính ĐA HÌNH: Gọi d.getStatus() cho mọi loại thiết bị trong cùng 1 danh sách
        for (SmartDevice d : currentDevices) {
            deviceTableModel.addRow(new Object[]{
                    d.getDeviceId(),
                    d.getName(),
                    d.getDeviceType(),
                    d.getRoomName(),
                    d.getStatus()
            });
        }
    }

    // Tải lịch sử hoạt động lên bảng
    private void loadLogsToTable() {
        logTableModel.setRowCount(0);
        for (ActivityLog log : logDAO.getAllLogs()) {
            logTableModel.addRow(new Object[]{
                    log.getLogId(), log.getDeviceId(), log.getAction(), log.getDetails(), log.getCreatedAt()
            });
        }
    }

    // Tính lại số thiết bị trên các ô thống kê
    private void updateSummaryCards() {
    
        ArrayList<SmartDevice> allDevices =
                deviceDAO.getDevices(0, "");
    
        int total = allDevices.size();
        int on = 0;
        int off = 0;
        int alerts = 0;
    
        for (SmartDevice d : allDevices) {
    
            // Không tính khóa cửa vào số thiết bị bật/tắt
            if (!(d instanceof SmartDoorLock)) {
    
                if (d.isOn()) {
                    on++;
                } else {
                    off++;
                }
            }
    
            if (d instanceof MotionSensor) {
    
                MotionSensor sensor = (MotionSensor) d;
    
                if (sensor.isMotionDetected()) {
                    alerts++;
                }
            }
        }
    
        lblTotalDevices.setText(String.valueOf(total));
        lblOnDevices.setText(String.valueOf(on));
        lblOffDevices.setText(String.valueOf(off));
        lblAlerts.setText(String.valueOf(alerts));
    }

    // ==================== XỬ LÝ THIẾT BỊ ====================
    // Xử lý việc thêm thiết bị mới
    private void handleAddDevice() {
        try {
            String id = txtDeviceId.getText().trim();
            String name = txtDeviceName.getText().trim();
            String type = (String) cbDeviceType.getSelectedItem();
            Room room = (Room) cbRoomInput.getSelectedItem();
            int param = 0;
    
            // Chỉ đèn, quạt và điều hòa mới cần nhập thông số
            if ("LIGHT".equals(type) || "FAN".equals(type) || "AC".equals(type)) {
                param = Integer.parseInt(txtParamValue.getText().trim());
            }
            if (id.isEmpty() || name.isEmpty() || room == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }
            SmartDevice d = null;
            switch (type) {
                case "LIGHT": d = new SmartLight(id, name, room.getRoomId(), true, param); break;
                case "FAN": d = new SmartFan(id, name, room.getRoomId(), true, param); break;
                case "AC": d = new SmartAirConditioner(id, name, room.getRoomId(), false, param); break;
                case "LOCK": d = new SmartDoorLock(id, name, room.getRoomId(), true); break;
                case "SENSOR": d = new MotionSensor(id, name, room.getRoomId(), true, false); break;
            }
            if (deviceDAO.insertDevice(d)) {
                logDAO.addLog(id, "THÊM THIẾT BỊ", "Thêm mới: " + name);
                JOptionPane.showMessageDialog(this, "Thêm thiết bị thành công!");
                loadDevicesToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại! Kiểm tra trùng mã thiết bị.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá trị thông số phải là số nguyên!");
        }
    }

    // Xử lý việc cập nhật thiết bị
    private void handleUpdateDevice() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thiết bị cần sửa trên bảng!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        d.setName(txtDeviceName.getText().trim());
        Room room = (Room) cbRoomInput.getSelectedItem();
        if (room != null) d.setRoomId(room.getRoomId());
        if (deviceDAO.updateDevice(d)) {
            logDAO.addLog(d.getDeviceId(), "CẬP NHẬT", "Sửa thông tin thiết bị: " + d.getName());
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadDevicesToTable();
        }
    }

    // Xử lý việc xóa thiết bị
    private void handleDeleteDevice() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thiết bị cần xóa!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa " + d.getName() + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (deviceDAO.deleteDevice(d.getDeviceId())) {
                JOptionPane.showMessageDialog(this, "Đã xóa thiết bị!");
                loadDevicesToTable();
                clearForm();
            }
        }
    }

    // Xử lý nút bật/tắt hoặc khóa/mở khóa
    private void handleTogglePower(boolean turnOn) {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 thiết bị trên bảng để điều khiển!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
    
        if (d instanceof SmartDoorLock) {
            SmartDoorLock lock = (SmartDoorLock) d;
            if (turnOn && lock.isLocked()) {
                JOptionPane.showMessageDialog(this, "Cửa [" + d.getName() + "] hiện ĐÃ KHÓA rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (!turnOn && !lock.isLocked()) {
                JOptionPane.showMessageDialog(this, "Cửa [" + d.getName() + "] hiện ĐANG MỞ rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } else {
            if (turnOn && d.isOn()) {
                JOptionPane.showMessageDialog(this, "Thiết bị [" + d.getName() + "] hiện ĐANG BẬT rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (!turnOn && !d.isOn()) {
                JOptionPane.showMessageDialog(this, "Thiết bị [" + d.getName() + "] hiện ĐANG TẮT rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
    
        // Đa hình: Gọi turnOn() hoặc turnOff() tùy thuộc đối tượng thực tế
        if (turnOn) {
            d.turnOn();
        } else {
            d.turnOff();
        }
    
        if (d instanceof SmartDoorLock && !turnOn) {
            JOptionPane.showMessageDialog(this, "CẢNH BÁO AN NINH: Cửa [" + d.getName() + "] vừa được MỞ KHÓA!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }
    
        if (deviceDAO.updateDevice(d)) {
            logDAO.addLog(d.getDeviceId(), turnOn ? "BẬT / KHÓA" : "TẮT / MỞ", d.getStatus());
            loadDevicesToTable();
            tblDevices.setRowSelectionInterval(row, row);
        }
    }

    // Xử lý việc thay đổi thông số thiết bị
    private void handleAdjustParameter() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 thiết bị trên bảng!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        try {
            int val = Integer.parseInt(txtParamValue.getText().trim());
            if (d instanceof SmartLight) {
                ((SmartLight) d).setBrightness(val);
            } else if (d instanceof SmartFan) {
                ((SmartFan) d).setSpeed(val);
            } else if (d instanceof SmartAirConditioner) {
                ((SmartAirConditioner) d).setTemperature(val);
            } else {
                JOptionPane.showMessageDialog(this, "Thiết bị này không hỗ trợ chỉnh thông số số học!");
                return;
            }
    
            if (deviceDAO.updateDevice(d)) {
                logDAO.addLog(d.getDeviceId(), "CHỈNH THÔNG SỐ", d.getStatus());
                loadDevicesToTable();
                tblDevices.setRowSelectionInterval(row, row);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ!");
        }
    }

    // Mô phỏng cảm biến phát hiện chuyển động
    private void handleSimulateMotion() {
    
        // 1. Kiểm tra người dùng đã chọn thiết bị chưa
        int row = tblDevices.getSelectedRow();
    
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Hãy chọn một cảm biến trên bảng!"
            );
            return;
        }
    
        // 2. Lấy thiết bị đang được chọn
        SmartDevice d = currentDevices.get(row);
    
        // 3. Kiểm tra thiết bị có phải cảm biến không
        if (d instanceof MotionSensor) {
    
            MotionSensor sensor = (MotionSensor) d;
    
            // 4. Kiểm tra cảm biến đã bật chưa
            if (!sensor.isOn()) {
    
                JOptionPane.showMessageDialog(
                        this,
                        "Cảm biến đang tắt! Hãy bật cảm biến trước."
                );
    
                return;
            }
    
            // 5. Mô phỏng trạng thái chuyển động
            sensor.setMotionDetected(
                    !sensor.isMotionDetected()
            );
    
            // Lưu trạng thái vừa mô phỏng
            boolean detected = sensor.isMotionDetected();
    
            // 6. Cập nhật trạng thái vào MySQL
            if (deviceDAO.updateDevice(sensor)) {
    
                // 7. Ghi lịch sử hoạt động
                logDAO.addLog(
                        sensor.getDeviceId(),
                        "CẢM BIẾN",
                        sensor.getStatus()
                );
    
                // 8. Tải lại bảng thiết bị
                loadDevicesToTable();
    
                // 9. Hiển thị thông báo phù hợp
                if (detected) {
    
                    showNotice(
                            "CẢNH BÁO: Phát hiện chuyển động tại "
                                    + sensor.getRoomName() + "!",
                            "danger",
                            true
                    );
    
                } else {
    
                    showNotice(
                            "Cảm biến đã trở về trạng thái bình thường.",
                            "success",
                            false
                    );
                }
    
                // 10. Chọn lại thiết bị vừa thao tác
                if (row < tblDevices.getRowCount()) {
                    tblDevices.setRowSelectionInterval(row, row);
                }
    
            } else {
    
                // Nếu lưu SQL server thất bại
                loadDevicesToTable();
    
                showNotice(
                        "Không thể cập nhật trạng thái cảm biến vào SQL server!",
                        "danger",
                        false
                );
            }
    
        } else {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Chức năng này chỉ áp dụng cho cảm biến chuyển động (SENSOR)!"
            );
        }
    }

    // Xóa nội dung form thiết bị
    private void clearForm() {
        txtDeviceId.setText("");
        txtDeviceId.setEditable(true);
        txtDeviceName.setText("");
        cbDeviceType.setEnabled(true);
        txtParamValue.setText("50");
        tblDevices.clearSelection();
        btnTurnOn.setText("BẬT / KHÓA");
        btnTurnOff.setText("TẮT / MỞ KHÓA");
    }

    // ==================== XỬ LÝ PHÒNG ====================
    // Kiểm tra tên phòng đã được sử dụng chưa
    private boolean roomNameExists(String name, int excludeRoomId) {
    
        ArrayList<Room> rooms = roomDAO.getAllRooms();
    
        for (Room r : rooms) {
    
            if (r.getRoomName().equalsIgnoreCase(name)
                    && r.getRoomId() != excludeRoomId) {
    
                return true;
            }
        }
    
        return false;
    }

    // Xử lý việc thêm phòng
    private void handleAddRoom() {
    
        String name = txtRoomName.getText().trim();
    
        String description = txtRoomDescription.getText().trim();
    
        if (name.isEmpty()) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập tên phòng!"
            );
    
            return;
        }
    
        if (roomNameExists(name, 0)) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Tên phòng đã tồn tại!"
            );
    
            return;
        }
    
        if (roomDAO.insertRoom(name, description))
        {
            loadRoomsToTable();
            loadRooms();
            loadDevicesToTable();
            clearRoomForm();
            showNotice
                    (
                    "Đã thêm phòng " + name + " thành công!",
                    "success",
                    false
                    );
        }
        else
        {
            showNotice(
                    "Thêm phòng thất bại!",
                    "danger",
                    false
            );
        }
    }

    // Xử lý việc cập nhật phòng
    private void handleUpdateRoom() {
    
        int row = tblRooms.getSelectedRow();
    
        if (row < 0) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn phòng cần cập nhật!"
            );
    
            return;
        }
    
        int roomId = Integer.parseInt(
                roomTableModel.getValueAt(row, 0).toString()
        );
    
        String name = txtRoomName.getText().trim();
    
        String description = txtRoomDescription.getText().trim();
    
        if (name.isEmpty()) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Tên phòng không được để trống!"
            );
    
            return;
        }
    
        if (roomNameExists(name, roomId)) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Tên phòng đã tồn tại!"
            );
    
            return;
        }
    
        if (roomDAO.updateRoom(roomId, name, description)) {
    
            loadRoomsToTable();
    
            loadRooms();
    
            loadDevicesToTable();
    
            clearRoomForm();
    
            showNotice(
                    "Cập nhật phòng thành công!",
                    "success",
                    false
            );
    
        } else {
    
            showNotice(
                    "Cập nhật phòng thất bại!",
                    "danger",
                    false
            );
        }
    }

    // Xử lý việc xóa phòng
    private void handleDeleteRoom() {
    
        int row = tblRooms.getSelectedRow();
    
        if (row < 0) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn phòng cần xóa!"
            );
    
            return;
        }
    
        int roomId = Integer.parseInt(
                roomTableModel.getValueAt(row, 0).toString()
        );
    
        String roomName = roomTableModel.getValueAt(row, 1).toString();
    
        // Kiểm tra phòng còn thiết bị hay không
        if (roomDAO.hasDevices(roomId)) {
    
            JOptionPane.showMessageDialog(
                    this,
                    "Phòng " + roomName
                            + " vẫn còn thiết bị!\n"
                            + "Vui lòng chuyển thiết bị sang phòng khác trước khi xóa.",
                    "Không thể xóa phòng",
                    JOptionPane.WARNING_MESSAGE
            );
    
            return;
        }
    
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa phòng " + roomName + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
    
        if (confirm == JOptionPane.YES_OPTION) {
    
            if (roomDAO.deleteRoom(roomId)) {
    
                loadRoomsToTable();
    
                loadRooms();
    
                loadDevicesToTable();
    
                clearRoomForm();
    
                showNotice(
                        "Đã xóa phòng thành công!",
                        "success",
                        false
                );
    
            } else {
    
                showNotice(
                        "Xóa phòng thất bại!",
                        "danger",
                        false
                );
            }
        }
    }

    // Xóa nội dung form phòng
    private void clearRoomForm()
    {
    
        txtRoomName.setText("");
        txtRoomDescription.setText("");
        tblRooms.clearSelection();
    }

}
