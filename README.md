# Lab A12 – SQLite (1): tạo CSDL, thêm & truy vấn dữ liệu

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**App:** Quản lý sinh viên · Java + XML · Package `vn.edu.vhu.ltdd.a12sqlite` · minSdk 24

> **MSSV:** 231A310126 · **Repo:** `A12_231A310126`
> Ba dòng dữ liệu mẫu trong `DbHelper.onCreate` giữ nguyên theo hướng dẫn.

## Chức năng

- Tạo CSDL `quanlysv.db`, bảng `sinh_vien(id, ma_sv, ho_ten, lop, diem)` bằng
  `SQLiteOpenHelper` (`DbHelper`): `onCreate` chèn 3 sinh viên mẫu, `onUpgrade`
  xóa và tạo lại bảng khi `DB_VERSION` tăng.
- Ràng buộc: `id INTEGER PRIMARY KEY AUTOINCREMENT`, `ma_sv TEXT NOT NULL UNIQUE`,
  `ho_ten TEXT NOT NULL`, `diem REAL DEFAULT 0`.
- Thêm sinh viên bằng `ContentValues` + `insert()` trong `SinhVienDao`;
  `insert()` trả về `-1` (trùng MSSV) thì báo lỗi ngay tại ô MSSV bằng `setError`.
- Đọc danh sách bằng `query()` + duyệt `Cursor` bằng `while (c.moveToNext())`,
  đóng Cursor trong `try-finally`, sắp xếp theo họ tên.
- Thống kê bằng hàm tổng hợp SQL: `COUNT(*)`, `AVG(diem)`.
- **Mẫu DAO:** toàn bộ SQL nằm trong `SinhVienDao` (và câu tạo bảng trong `DbHelper`);
  `MainActivity` không chứa câu lệnh SQL nào.
- Kiểm tra nhập liệu: MSSV đúng 10 ký tự chữ/số (MSSV thực tế 231A310126 có chữ cái,
  nên không giới hạn chỉ chữ số như mẫu; nhập thường cũng được chuẩn hóa thành chữ hoa),
  họ tên không trống, điểm là số từ 0 đến 10.

## Bài nâng cao đã làm (2 bài)

- **NC1 – SharedPreferences:** lưu tên lớp mặc định (`cai_dat` / `lop_mac_dinh`),
  đọc trong `onCreate` để điền sẵn ô Lớp, ghi lại sau mỗi lần thêm thành công.
- **NC2 – Thống kê thêm:** số sinh viên đạt (điểm ≥ 5) bằng
  `SELECT COUNT(*) ... WHERE diem >= ?` và điểm cao nhất bằng `MAX(diem)`,
  hiển thị ở dòng thống kê thứ hai.

## Cấu trúc

```text
app/src/main/java/vn/edu/vhu/ltdd/a12sqlite/
├── SinhVien.java         # model: một dòng trong bảng sinh_vien (2 constructor)
├── DbHelper.java         # SQLiteOpenHelper: onCreate / onUpgrade / hằng số cột
├── SinhVienDao.java      # nơi duy nhất có SQL: themMoi / layTatCa / dem / ...
├── SinhVienAdapter.java  # RecyclerView adapter (mẫu Lab A10)
└── MainActivity.java     # giao diện + kiểm tra nhập liệu, không có SQL
app/src/main/res/layout/
├── activity_main.xml     # biểu mẫu nhập + thống kê + RecyclerView
└── item_sinh_vien.xml    # một dòng danh sách
BAO_CAO_A12.md            # báo cáo nháp: 8 kịch bản, 3 câu phân tích, kịch bản video
```

## Cách chạy

1. Mở thư mục project bằng Android Studio, chờ Gradle sync xong.
   (Nếu Studio hỏi tạo Gradle Wrapper, chọn đồng ý — project đã có
   `gradle/wrapper/gradle-wrapper.properties` cho Gradle 8.7.)
2. Chạy trên emulator/thiết bị (API ≥ 24): lần đầu thấy 3 sinh viên mẫu.
3. Thêm sinh viên mới → danh sách và thống kê cập nhật, Toast báo `id`.
4. Vuốt tắt hẳn app khỏi danh sách ứng dụng gần đây rồi mở lại → dữ liệu vẫn còn.
5. Xem CSDL trực tiếp: **View → Tool Windows → App Inspection → Database Inspector**
   → chọn `quanlysv.db` → bảng `sinh_vien` (app phải đang chạy).

## Kiểm thử

Bảng 8 kịch bản, câu hỏi phân tích và kịch bản quay video demo (≤ 2 phút,
bắt buộc có cảnh tắt hẳn app rồi mở lại) nằm trong [`BAO_CAO_A12.md`](BAO_CAO_A12.md).
Ảnh chụp Database Inspector và video phải tự chụp/quay trên máy thật rồi bổ sung vào báo cáo.
