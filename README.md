# 🏠 Smart Home Management System

**Smart Home Management System** là một dự án nhỏ được xây dựng nhằm mô phỏng hệ thống quản lý và điều khiển các thiết bị trong một ngôi nhà thông minh.

Dự án được thực hiện với mục đích học tập, giúp sinh viên làm quen và vận dụng những kiến thức về **lập trình hướng đối tượng (OOP) bằng Java**, xây dựng giao diện Desktop với Java Swing và kết nối cơ sở dữ liệu thông qua JDBC.

Phần mềm cho phép người dùng quản lý thiết bị theo từng phòng, thực hiện các thao tác bật/tắt, điều chỉnh thông số, theo dõi trạng thái hoạt động và xem lại lịch sử thao tác trên giao diện máy tính.

Đây là một hệ thống mô phỏng bằng phần mềm, không yêu cầu kết nối với các thiết bị IoT hoặc phần cứng thực tế.

---

## 🎯 Mục đích của dự án

Dự án được thực hiện với những mục tiêu chính:

- Vận dụng kiến thức Java cơ bản và lập trình hướng đối tượng vào một sản phẩm thực tế ở quy mô nhỏ.
- Hiểu và áp dụng 4 tính chất quan trọng của OOP: Encapsulation, Inheritance, Polymorphism và Abstraction.
- Làm quen với việc xây dựng ứng dụng Desktop bằng Java Swing.
- Thực hành kết nối và thao tác với cơ sở dữ liệu bằng JDBC.
- Rèn luyện tư duy phân chia chương trình thành các package và class riêng biệt.
- Tìm hiểu cách xây dựng một ứng dụng có giao diện, xử lý dữ liệu và lưu trữ thông tin.

## ✨ Các tính năng chính

### 1. Quản lý thiết bị

Hệ thống hỗ trợ quản lý 5 loại thiết bị thông minh:

|         Thiết bị          |                                Chức năng                              |
|---------------------------|-----------------------------------------------------------------------|
| 💡 Smart Light           | Bật/tắt đèn, điều chỉnh độ sáng từ 0–100%.                             |
| 🌀 Smart Fan             | Bật/tắt quạt, điều chỉnh tốc độ từ mức 1–3.                            |
| ❄️ Smart Air Conditioner | Bật/tắt điều hòa, điều chỉnh nhiệt độ từ 16–30°C.                      |
| 🔐 Smart Door Lock       | Khóa và mở khóa cửa, hiển thị cảnh báo khi cửa đang mở.                |
| 🚨 Motion Sensor         | Bật/tắt cảm biến, mô phỏng phát hiện chuyển động và hiển thị cảnh báo. |

Các chức năng quản lý thiết bị:
- Thêm thiết bị mới.
- Cập nhật thông tin thiết bị.
- Xóa thiết bị.
- Tìm kiếm theo tên hoặc mã thiết bị.
- Lọc thiết bị theo phòng.
- Xem trạng thái và thông số hoạt động.
- Điều khiển thiết bị trực tiếp trên giao diện.

### 2. Quản lý phòng

- Thêm phòng mới.
- Cập nhật tên phòng và mô tả.
- Xóa phòng khi không còn thiết bị liên quan.
- Phân loại và quản lý thiết bị theo từng phòng.

### 3. Theo dõi trạng thái hệ thống

Giao diện cung cấp các thông tin tổng quan:
- Tổng số thiết bị.
- Số thiết bị đang bật.
- Số thiết bị đang tắt.
- Số cảnh báo từ cảm biến chuyển động.

Màu sắc trạng thái giúp người dùng dễ dàng nhận biết tình hình hoạt động của hệ thống.

### 4. Lịch sử hoạt động

- Ghi nhận các thao tác điều khiển và cập nhật thiết bị.
- Lưu lại mã thiết bị, hành động, nội dung chi tiết và thời gian.
- Xem danh sách lịch sử hoạt động.
- Làm mới danh sách lịch sử.
- Xóa toàn bộ lịch sử khi cần thiết.

### 5. Mô phỏng cảnh báo an ninh

Người dùng có thể lựa chọn cảm biến chuyển động và thực hiện mô phỏng phát hiện chuyển động.

Khi phát hiện chuyển động, giao diện sẽ hiển thị thông báo cảnh báo để người dùng nhận biết. Trạng thái cảm biến cũng được cập nhật vào cơ sở dữ liệu.

---

## 🛠️ Công nghệ và công cụ sử dụng

| Công nghệ / Công cụ | Mục đích sử dụng |
|---|---|
| Java | Ngôn ngữ lập trình chính. |
| Java OOP | Xây dựng các class, object và áp dụng 4 tính chất OOP. |
| Java Swing | Xây dựng giao diện Desktop. |
| JDBC | Kết nối và trao đổi dữ liệu giữa Java và cơ sở dữ liệu. |
| Microsoft SQL Server 2022 | Quản lý và lưu trữ dữ liệu. |
| Maven | Quản lý thư viện và cấu hình dự án. |
| SQL Server JDBC Driver | Hỗ trợ kết nối Java với SQL Server. |
| IntelliJ IDEA | Môi trường phát triển và lập trình Java. |
| Git & GitHub | Quản lý mã nguồn và lưu trữ dự án. |

---

## 🧩 Áp dụng lập trình hướng đối tượng (OOP)

Một trong những mục tiêu quan trọng của dự án là vận dụng 4 tính chất cơ bản của lập trình hướng đối tượng.

**1. Encapsulation – Tính đóng gói**

Sử dụng các thuộc tính `private`, kết hợp getter và setter để quản lý dữ liệu. Một số thông số thiết bị được kiểm tra giới hạn trước khi thay đổi.

**2. Inheritance – Tính kế thừa**

Xây dựng class cha `SmartDevice`, từ đó 5 class thiết bị kế thừa những thuộc tính và phương thức chung.

**3. Polymorphism – Tính đa hình**

Các class thiết bị ghi đè những phương thức như `turnOn()`, `turnOff()` và `getStatus()` để mỗi loại thiết bị có cách hoạt động riêng.

**4. Abstraction – Tính trừu tượng**

Sử dụng `abstract class SmartDevice` để định nghĩa cấu trúc chung và những phương thức mà các class thiết bị con cần triển khai.

---

## 🗂️ Cấu trúc dự án

Dự án được chia thành các package để dễ quản lý và phát triển:

```text
SmartHome_Management/
│
├── src/
│   └── main/
│       └── java/
│           ├── model/
│           │   ├── SmartDevice.java
│           │   ├── SmartLight.java
│           │   ├── SmartFan.java
│           │   ├── SmartAirConditioner.java
│           │   ├── SmartDoorLock.java
│           │   ├── MotionSensor.java
│           │   ├── Room.java
│           │   └── ActivityLog.java
│           │
│           ├── dao/
│           │   ├── DBConnection.java
│           │   ├── DeviceDAO.java
│           │   ├── RoomDAO.java
│           │   └── ActivityLogDAO.java
│           │
│           ├── view/
│           │   └── MainFrame.java
│           │
│           └── Main.java
│
└── pom.xml
```

## 🚀 Yêu cầu để chạy dự án

- JDK 26 (theo cấu hình Maven hiện tại).
- IntelliJ IDEA hoặc IDE hỗ trợ Java và Maven.
- Microsoft SQL Server 2022.
- Cơ sở dữ liệu `smart_home_db` với các bảng `rooms`, `devices` và `activity_logs`.
- Maven để quản lý thư viện JDBC.

**Các bước chạy cơ bản:**

1. Clone hoặc tải source code từ GitHub.
2. Mở dự án bằng IntelliJ IDEA.
3. Cấu hình và khởi động Microsoft SQL Server.
4. Tạo cơ sở dữ liệu `smart_home_db` cùng các bảng cần thiết.
5. Kiểm tra và cập nhật thông tin kết nối trong class `DBConnection.java`.
6. Reload Maven để tải thư viện cần thiết.
7. Chạy file `Main.java` để khởi động phần mềm.

## 📚 Định hướng phát triển

Trong tương lai, dự án có thể được mở rộng thêm một số chức năng như:

- Bổ sung giao diện Dashboard riêng trực quan hơn.
- Xây dựng các kịch bản tự động hóa thiết bị.
- Phát triển chức năng đăng nhập và phân quyền người dùng.
- Bổ sung biểu đồ thống kê hoạt động.
- Tích hợp với các thiết bị IoT thực tế.
- Cải thiện giao diện và tối ưu trải nghiệm người dùng.

## 🖼️ Một số hình ảnh về ứng dụng:

- Quản lý và điều khiển thiết bị:
<img width="1366" height="720" alt="image" src="https://github.com/user-attachments/assets/b69f87d9-0658-4fc3-b5a9-de672b849c89" />
- Lịch sử hoạt động:
<img width="1366" height="720" alt="image" src="https://github.com/user-attachments/assets/edebc9fa-56c2-4d39-92a0-dd8f39290397" />
- Quản lý phòng:
<img width="1366" height="720" alt="image" src="https://github.com/user-attachments/assets/b790ec2c-ceb2-4b1b-8f3f-ab67a33db8e1" />

---

## 👨‍🎓 Thông tin dự án

**Tên dự án:** Smart Home Management System  
**Lĩnh vực:** Java Desktop Application  
**Mục đích:** Dự án học tập môn Lập trình hướng đối tượng (OOP).  
**Đối tượng thực hiện:** Sinh viên năm nhất.  
**Trạng thái:** Dự án học tập đang được phát triển và hoàn thiện.

> Đây là một dự án nhỏ trong quá trình học tập và thực hành Java OOP. Dù còn nhiều hạn chế và có thể tiếp tục cải thiện, dự án là cơ hội để áp dụng những kiến thức đã học vào việc xây dựng một ứng dụng có giao diện và cơ sở dữ liệu thực tế.

**Thank you for visiting my project! ❤️**
