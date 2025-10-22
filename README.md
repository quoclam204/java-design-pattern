# 💳 Payment App — Strategy • State • Adapter • SQLite

Ứng dụng **Payment App** mô phỏng hệ thống **thanh toán điện tử** được phát triển bằng **Java Swing**  
và áp dụng **3 mẫu thiết kế phần mềm (Design Patterns): Strategy, State, Adapter**.  
Dự án đồng thời sử dụng **SQLite Database** để lưu lịch sử giao dịch thật.

---

## 🧩 Giới thiệu

Người dùng có thể nhập số tiền, chọn phương thức thanh toán (Cash, Credit Card, PayPal, ZaloPay)  
và bấm **Pay** để ứng dụng xử lý.  
Quá trình thanh toán được mô phỏng qua **State Machine**,  
các chiến lược xử lý được định nghĩa bởi **Strategy Pattern**,  
và các cổng thanh toán bên ngoài (PayPal, ZaloPay SDK) được kết nối bằng **Adapter Pattern**.  

Toàn bộ kết quả và lịch sử được lưu vào **SQLite**.

---

## 📸 Giao diện chương trình

<img width="966" height="592" alt="Screenshot 2025-10-23 022853" src="https://github.com/user-attachments/assets/6d07ec37-34f6-41aa-8fb5-1355a18426fe" />

---


## 🧠 Mẫu thiết kế áp dụng

| Mẫu | Mục đích | Gói sử dụng |
|------|-----------|--------------|
| **Strategy Pattern** | Tùy chọn thuật toán thanh toán theo phương thức (Cash, CreditCard, PayPal, ZaloPay). | `com.paymentapp.strategy` |
| **State Pattern** | Quản lý vòng đời thanh toán: Pending → Processing → Success/Failed. | `com.paymentapp.state` |
| **Adapter Pattern** | Tích hợp SDK ngoài (PayPal, ZaloPay) mà không sửa code core. | `com.paymentapp.adapter` |

---

## ⚙️ Công nghệ sử dụng
- **Java 23 (JDK 23)**  
- **Swing UI** (Java Desktop)  
- **SQLite Database**  
- **sqlite-jdbc.jar** (driver JDBC)  
- **FlatLaf** (tuỳ chọn, để giao diện bo góc và hiện đại hơn)

---

## 🏗️ Cấu trúc thư mục
```
PaymentApp/
│
├── src/com/paymentapp/
│ ├── adapter/ # Adapter Pattern (PayPalAdapter, ZaloPayAdapter)
│ │ └── sdk/ # SDK giả lập PayPal & ZaloPay
│ ├── strategy/ # Strategy Pattern (CashStrategy, CreditCardStrategy, GatewayStrategy)
│ ├── state/ # State Pattern (Pending, Processing, Success, Failed)
│ ├── model/ # Lớp Payment (xử lý logic thanh toán)
│ ├── dao/ # Lớp Database (SQLite)
│ └── ui/ # Giao diện chính (MainFrame)
│
├── database/
│ └── payment.db # File SQLite (tự tạo khi chạy lần đầu)
│
├── lib/
│ └── sqlite-jdbc.jar # JDBC driver
│
├── README.md
└── build.xml / nbproject/ (NetBeans files)
```

---

## 🚀 Cách chạy dự án

### 🔧 Chuẩn bị
1. Cài **JDK 23**.  
2. Tải thư viện [sqlite-jdbc.jar](https://github.com/xerial/sqlite-jdbc/releases).  
3. Trong **NetBeans**:  
   - Chuột phải **Libraries → Add JAR/Folder…** → chọn `sqlite-jdbc.jar`.  
   - Vào **Project Properties → Build → Packaging** → tick **Copy Dependent Libraries** ✅  

### ▶️ Chạy chương trình
- Mở file `Main.java`.  
- Bấm **Run (F6)**.  
- App sẽ tự tạo DB tại:

## 👨‍💻 Thông tin dự án

- **Sinh viên:** Nguyễn Lê Quốc Lâm — *2212399*  
- **Môn học:** Mẫu Thiết Kế (Design Pattern)  
- **Trường:** Đại học Đà Lạt  
- **Đề tài:** *Payment App — Strategy • State • Adapter • SQLite*

