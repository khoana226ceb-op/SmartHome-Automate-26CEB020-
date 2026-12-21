package Testing;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class MainFrame1 extends JFrame {
    private DeviceDAO deviceDAO = new DeviceDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    private ArrayList<SmartDevice> currentDevices = new ArrayList<>();

    // Thành phần giao diện Tab 1
    private JTable tblDevices;
    private DefaultTableModel deviceTableModel;
    private JComboBox<Room> cbFilterRoom, cbRoomInput;
    private JComboBox<String> cbDeviceType;
    private JTextField txtSearch, txtDeviceId, txtDeviceName, txtParamValue;
    private JLabel lblParamName;

    // Thành phần giao diện Tab 2
    private JTable tblLogs;
    private DefaultTableModel logTableModel;

    public MainFrame1() {
        setTitle("HỆ THỐNG QUẢN LÝ NHÀ THÔNG MINH (SMART HOME)");
        setSize(1200, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Quản Lý & Điều Khiển Thiết Bị", createDevicePanel());
        tabbedPane.addTab("Lịch Sử Hoạt Động", createLogPanel());

        // Tự động tải lại lịch sử mỗi khi chuyển sang Tab 2
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                loadLogsToTable();
            }
        });

        add(tabbedPane);
        loadRooms();
        loadDevicesToTable();
        loadLogsToTable();
    }

    private JPanel createDevicePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. TOP PANEL: Tìm kiếm & Lọc theo phòng
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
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

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 2. CENTER PANEL: Bảng danh sách thiết bị
        String[] columns = {"Mã TB", "Tên Thiết Bị", "Loại", "Phòng", "Trạng Thái Hoạt Động"};
        deviceTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDevices = new JTable(deviceTableModel);
        tblDevices.setRowHeight(28);
        tblDevices.getColumnModel().getColumn(0).setPreferredWidth(70);
        tblDevices.getColumnModel().getColumn(1).setPreferredWidth(180);
        tblDevices.getColumnModel().getColumn(2).setPreferredWidth(70);
        tblDevices.getColumnModel().getColumn(3).setPreferredWidth(130);
        tblDevices.getColumnModel().getColumn(4).setPreferredWidth(250);

        mainPanel.add(new JScrollPane(tblDevices), BorderLayout.CENTER);

        // 3. RIGHT PANEL: Form Thêm/Sửa & Bảng điều khiển nhanh
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setPreferredSize(new Dimension(340, 0));

        // 3a. Form thông tin thiết bị
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin thiết bị"));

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

        // 3b. Khu vực nút điều khiển trạng thái
        JPanel controlPanel = new JPanel(new GridLayout(3, 2, 5, 8));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Điều khiển thiết bị đang chọn"));

        JButton btnTurnOn = new JButton("BẬT / KHÓA");
        JButton btnTurnOff = new JButton("TẮT / MỞ KHÓA");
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

                    if (d instanceof SmartLight) {
                        txtParamValue.setText(String.valueOf(((SmartLight) d).getBrightness()));
                    } else if (d instanceof SmartFan) {
                        txtParamValue.setText(String.valueOf(((SmartFan) d).getSpeed()));
                    } else if (d instanceof SmartAirConditioner) {
                        txtParamValue.setText(String.valueOf(((SmartAirConditioner) d).getTemperature()));
                    } else {
                        txtParamValue.setText("0");
                    }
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

        btnTurnOn.addActionListener(e -> handleTurnOn());
        btnTurnOff.addActionListener(e -> handleTurnOff());
        btnAdjust.addActionListener(e -> handleAdjustParameter());
        btnSimulateMotion.addActionListener(e -> handleSimulateMotion());

        return mainPanel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] cols = {"Mã Log", "Mã Thiết Bị", "Hành Động", "Chi Tiết", "Thời Gian"};
        logTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLogs = new JTable(logTableModel);
        tblLogs.setRowHeight(24);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton btnRefresh = new JButton("Làm mới lịch sử");
        JButton btnClearLogs = new JButton("Xóa toàn bộ lịch sử");

        btnRefresh.addActionListener(e -> loadLogsToTable());

        btnClearLogs.addActionListener(e -> {
            if (logTableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Danh sách lịch sử hiện đang trống!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn xóa TOÀN BỘ lịch sử hoạt động không?",
                    "Xác nhận xóa",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                if (logDAO.clearAllLogs()) {
                    loadLogsToTable();
                    JOptionPane.showMessageDialog(this, "Đã xóa toàn bộ lịch sử hoạt động!");
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa lịch sử thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClearLogs);
        panel.add(new JScrollPane(tblLogs), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }
    private void updateParamLabel() {
        String type = (String) cbDeviceType.getSelectedItem();
        if ("LIGHT".equals(type)) {
            lblParamName.setText("Độ sáng (0-100):");
        } else if ("FAN".equals(type)) {
            lblParamName.setText("Tốc độ quạt (1-3):");
        } else if ("AC".equals(type)) {
            lblParamName.setText("Nhiệt độ (16-30):");
        } else {
            lblParamName.setText("Thông số (Không cần):");
        }
    }
    private void loadRooms() {
        cbFilterRoom.removeAllItems();
        cbRoomInput.removeAllItems();
        cbFilterRoom.addItem(new Room(0, "-- Tất cả các phòng --", ""));
        for (Room r : roomDAO.getAllRooms()) {
            cbFilterRoom.addItem(r);
            cbRoomInput.addItem(r);
        }
    }
    private void loadDevicesToTable() {
        deviceTableModel.setRowCount(0);
        Room selectedRoom = (Room) cbFilterRoom.getSelectedItem();
        int roomId = (selectedRoom != null) ? selectedRoom.getRoomId() : 0;
        currentDevices = deviceDAO.getDevices(roomId, txtSearch.getText());
// Đa hình: Gọi d.getStatus() cho mọi loại thiết bị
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
    private void loadLogsToTable() {
        logTableModel.setRowCount(0);
        for (ActivityLog log : logDAO.getAllLogs()) {
            logTableModel.addRow(new Object[]{
                    log.getLogId(), log.getDeviceId(), log.getAction(), log.getDetails(), log.getCreatedAt()
            });
        }
    }
    private void handleAddDevice() {
        try {
            String id = txtDeviceId.getText().trim();
            String name = txtDeviceName.getText().trim();
            String type = (String) cbDeviceType.getSelectedItem();
            Room room = (Room) cbRoomInput.getSelectedItem();
            int param = Integer.parseInt(txtParamValue.getText().trim());
            if (id.isEmpty() || name.isEmpty() || room == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }
            SmartDevice d = null;
            switch (type) {
                case "LIGHT":
                    d = new SmartLight(id, name, room.getRoomId(), true, param);
                    break;
                case "FAN":
                    d = new SmartFan(id, name, room.getRoomId(), true, param);
                    break;
                case "AC":
                    d = new SmartAirConditioner(id, name, room.getRoomId(), false, param);
                    break;
                case "LOCK":
                    d = new SmartDoorLock(id, name, room.getRoomId(), true);
                    break;
                case "SENSOR":
                    d = new MotionSensor(id, name, room.getRoomId(), true, false);
                    break;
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
    private void handleUpdateDevice() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thiết bị cần sửa trên bảng!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        d.setName(txtDeviceName.getText().trim());
        Room room = (Room) cbRoomInput.getSelectedItem();
        if (room != null) {
            d.setRoomId(room.getRoomId());
        }
        if (deviceDAO.updateDevice(d)) {
            logDAO.addLog(d.getDeviceId(), "CẬP NHẬT", "Sửa thông tin thiết bị: " + d.getName());
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadDevicesToTable();
            tblDevices.setRowSelectionInterval(row, row);
        }
    }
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
    // Xử lý nút BẬT / KHÓA (Tránh trùng lặp khi bật)
    private void handleTurnOn() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 thiết bị trên bảng để điều khiển!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        if (d instanceof SmartDoorLock) {
            if (((SmartDoorLock) d).isLocked()) {
                JOptionPane.showMessageDialog(this, "Cửa [" + d.getName() + "] hiện ĐÃ KHÓA rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } else {
            if (d.isOn()) {
                JOptionPane.showMessageDialog(this, "Thiết bị [" + d.getName() + "] hiện ĐANG BẬT rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        d.turnOn();
        if (deviceDAO.updateDevice(d)) {
            logDAO.addLog(d.getDeviceId(), "BẬT / KHÓA", d.getStatus());
            loadDevicesToTable();
            tblDevices.setRowSelectionInterval(row, row);
        }
    }
    // Xử lý nút TẮT / MỞ KHÓA (Tránh trùng lặp khi tắt)
    private void handleTurnOff() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 thiết bị trên bảng để điều khiển!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        if (d instanceof SmartDoorLock) {
            if (!((SmartDoorLock) d).isLocked()) {
                JOptionPane.showMessageDialog(this, "Cửa [" + d.getName() + "] hiện ĐANG MỞ rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } else {
            if (!d.isOn()) {
                JOptionPane.showMessageDialog(this, "Thiết bị [" + d.getName() + "] hiện ĐANG TẮT rồi!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        d.turnOff();
        if (d instanceof SmartDoorLock) {
            JOptionPane.showMessageDialog(this, "CẢNH BÁO AN NINH: Cửa [" + d.getName() + "] vừa được MỞ KHÓA!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        }
        if (deviceDAO.updateDevice(d)) {
            logDAO.addLog(d.getDeviceId(), "TẮT / MỞ", d.getStatus());
            loadDevicesToTable();
            tblDevices.setRowSelectionInterval(row, row);
        }
    }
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
    private void handleSimulateMotion() {
        int row = tblDevices.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 cảm biến trên bảng!");
            return;
        }
        SmartDevice d = currentDevices.get(row);
        if (d instanceof MotionSensor) {
            MotionSensor sensor = (MotionSensor) d;
            if (!sensor.isOn()) {
                JOptionPane.showMessageDialog(this, "Cảm biến đang tắt! Hãy bật cảm biến trước.");
                return;
            }
            sensor.setMotionDetected(!sensor.isMotionDetected());
            if (sensor.isMotionDetected()) {
                JOptionPane.showMessageDialog(this, "CẢNH BÁO: Phát hiện chuyển động tại " + sensor.getRoomName() + "!", "Báo động", JOptionPane.WARNING_MESSAGE);
            }
            if (deviceDAO.updateDevice(sensor)) {
                logDAO.addLog(sensor.getDeviceId(), "CẢM BIẾN", sensor.getStatus());
                loadDevicesToTable();
                tblDevices.setRowSelectionInterval(row, row);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Chức năng này chỉ áp dụng cho Cảm biến chuyển động (SENSOR)!");
        }
    }
    private void clearForm() {
        txtDeviceId.setText("");
        txtDeviceId.setEditable(true);
        txtDeviceName.setText("");
        cbDeviceType.setEnabled(true);
        txtParamValue.setText("50");
        tblDevices.clearSelection();
    }
}
