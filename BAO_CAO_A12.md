# Báo cáo Lab A12 – SQLite (1): tạo CSDL, thêm & truy vấn dữ liệu

**Môn:** INT4211 – Lập trình trên các thiết bị di động
**Họ tên:** …………………………  **MSSV:** 231A310126  **Lớp:** …………………………
**Repo GitHub:** `A12_231A310126` (Public)

## 1. Sản phẩm đã làm

App “Quản lý sinh viên” (Java + XML, package `vn.edu.vhu.ltdd.a12sqlite`, minSdk 24):

- `DbHelper extends SQLiteOpenHelper`: CSDL `quanlysv.db`, `DB_VERSION = 1`,
  bảng `sinh_vien(id INTEGER PRIMARY KEY AUTOINCREMENT, ma_sv TEXT NOT NULL UNIQUE,
  ho_ten TEXT NOT NULL, lop TEXT, diem REAL DEFAULT 0)`.
  `onCreate` tạo bảng và chèn 3 sinh viên mẫu; `onUpgrade` xóa bảng rồi tạo lại.
- `SinhVienDao` là nơi duy nhất chứa SQL: `themMoi()` dùng `ContentValues` + `insert()`,
  `layTatCa()` dùng `query()` và duyệt `Cursor` bằng `while (c.moveToNext())` với
  `try-finally` đóng Cursor, `dem()` / `diemTrungBinh()` dùng `rawQuery` với
  `COUNT(*)` / `AVG(diem)`. `MainActivity` không chứa câu lệnh SQL nào.
- Kiểm tra MSSV gồm đúng 10 ký tự chữ/số và chuẩn hóa thành chữ hoa (MSSV thực tế
  231A310126 có chữ cái, khác mẫu “10 chữ số” trong hướng dẫn).
- Sau mỗi lần thêm, `napDanhSach()` đọc lại toàn bộ từ CSDL nên màn hình luôn khớp
  dữ liệu thật; `insert()` trả về `-1` thì báo lỗi trùng MSSV tại ô nhập.

**Bài nâng cao (làm 2 bài):**

- **NC1:** lưu tên lớp mặc định bằng SharedPreferences (`cai_dat`/`lop_mac_dinh`):
  đọc trong `onCreate` để điền sẵn ô Lớp, ghi sau mỗi lần thêm thành công.
- **NC2:** thêm thống kê số sinh viên đạt (điểm ≥ 5) và điểm cao nhất bằng
  `COUNT(*) ... WHERE diem >= ?` và `MAX(diem)` trong DAO.

## 2. Bảng 8 kịch bản kiểm thử

> Cột “Quan sát thực tế” điền sau khi chạy thật trên emulator/thiết bị, kèm ảnh chụp
> Database Inspector ở kịch bản 7. Không điền trước khi chưa chạy.

| # | Thao tác | Kết quả đúng phải thấy | Quan sát thực tế |
|---|---|---|---|
| 1 | Mở app lần đầu sau khi cài | Hiện 3 sinh viên mẫu do `onCreate` chèn vào (Nguyễn Văn A 8.5, Trần Thị B 7.0, Lê Văn C 9.2); Tổng: 3 · Điểm trung bình: 8.23 | |
| 2 | Thêm một sinh viên hợp lệ | Dòng mới xuất hiện, Toast báo `id`, thống kê cập nhật | |
| 3 | **Tắt hẳn app rồi mở lại** (vuốt khỏi ứng dụng gần đây) | Sinh viên vừa thêm **vẫn còn** — dữ liệu nằm trên đĩa | |
| 4 | Thêm trùng MSSV đã có | Báo lỗi tại ô MSSV “MSSV này đã tồn tại trong CSDL”, **không** thêm dòng nào | |
| 5 | Nhập điểm là 15 | Báo lỗi điểm phải từ 0 đến 10 | |
| 6 | Nhập điểm là chữ | Báo lỗi điểm phải là số, app **không** crash | |
| 7 | Mở Database Inspector, xem bảng `sinh_vien` | Thấy đúng các dòng vừa thêm, `id` tăng dần | *(chèn ảnh chụp tại đây)* |
| 8 | Thêm 5 sinh viên rồi kiểm tra dòng thống kê | Tổng và điểm trung bình tính đúng | |

## 3. Câu hỏi phân tích

**Câu 1. Ở kịch bản 4, vì sao `insert` trả về -1? Ràng buộc nào đang bảo vệ bạn?**

Cột `ma_sv` khai báo `TEXT NOT NULL UNIQUE`. Khi thêm sinh viên có MSSV đã tồn tại,
SQLite vi phạm ràng buộc **UNIQUE** nên từ chối ghi dòng mới. Phương thức
`SQLiteDatabase.insert()` không ném ngoại lệ trong trường hợp này mà trả về `-1`
(id của dòng mới khi thất bại). Code kiểm tra `id == -1` để báo lỗi
“MSSV này đã tồn tại trong CSDL” ngay tại ô MSSV bằng `setError`, đồng thời không
nạp lại danh sách vì dữ liệu không thay đổi. Ràng buộc ở tầng CSDL là tuyến phòng thủ
cuối cùng: kể cả giao diện quên kiểm tra trùng, CSDL vẫn không cho hai dòng trùng MSSV.

**Câu 2. Thêm cột `email` vào `CREATE TABLE` rồi chạy lại mà không tăng `DB_VERSION`.
Ghi lại thông báo lỗi và giải thích.**

`onCreate` của `SQLiteOpenHelper` chỉ chạy **một lần**, khi tệp `quanlysv.db` chưa tồn tại.
Sửa câu `CREATE TABLE` trong code không làm tệp .db cũ trên máy thay đổi, và vì
`DB_VERSION` không tăng nên `onUpgrade` cũng không chạy. Bảng cũ vẫn không có cột
`email`; ngay khi code truy vấn/ghi cột này, app crash với
`android.database.sqlite.SQLiteException: no such column: email`
(hoặc `table sinh_vien has no column named email` khi insert).
Ba cách xử lý: (1) tăng `DB_VERSION` lên 2 để `onUpgrade` chạy (dự án thật dùng
`ALTER TABLE sinh_vien ADD COLUMN email TEXT` để giữ dữ liệu — bài NC4);
(2) gỡ app rồi cài lại; (3) Cài đặt → Ứng dụng → app → Xóa dữ liệu.
Trong lúc phát triển, gỡ app cài lại là nhanh nhất.

**Câu 3. Dùng Database Inspector chạy `SELECT * FROM sinh_vien WHERE diem >= 8`,
chép kết quả vào báo cáo.**

Với 3 dòng mẫu ban đầu, kết quả gồm 2 dòng:

| id | ma_sv | ho_ten | lop | diem |
|---|---|---|---|---|
| 1 | 2201234567 | Nguyễn Văn A | CNTT K22 | 8.5 |
| 3 | 2201234569 | Lê Văn C | CNTT K22 | 9.2 |

Trần Thị B (7.0) bị loại vì điểm < 8. Nếu đã thêm sinh viên khác có điểm ≥ 8,
kết quả sẽ có thêm các dòng đó — chép đúng kết quả thực tế trên máy khi nộp,
kèm ảnh chụp Database Inspector.

## 4. Ảnh chụp Database Inspector

*(Chèn ảnh: View → Tool Windows → App Inspection → Database Inspector →
`quanlysv.db` → bảng `sinh_vien`, thấy rõ các dòng và `id` tăng dần.)*

## 5. Kịch bản video demo (≤ 2 phút)

1. (0:00) Mở app lần đầu: thấy 3 sinh viên mẫu và dòng thống kê.
2. (0:20) Thêm một sinh viên hợp lệ: dòng mới xuất hiện, Toast báo `id`, thống kê đổi.
3. (0:45) **Vuốt tắt hẳn app khỏi danh sách ứng dụng gần đây, mở lại: sinh viên vừa
   thêm vẫn còn** (tiêu chí nghiệm thu chính).
4. (1:10) Thêm trùng MSSV: báo lỗi tại ô MSSV, không thêm dòng.
5. (1:30) Nhập điểm 15 và điểm là chữ: báo lỗi, app không crash.
6. (1:45) Mở Database Inspector xem bảng `sinh_vien` (nếu quay màn hình máy tính)
   hoặc kết thúc bằng dòng thống kê NC1/NC2: lớp mặc định được điền sẵn,
   số đạt và điểm cao nhất.

## 6. Câu hỏi ôn tập (tự trả lời ngắn)

1. `onCreate` chạy khi nào, mấy lần? — Một lần duy nhất, khi tệp .db chưa tồn tại
   và app lần đầu mở CSDL.
2. Vì sao dùng `ContentValues` thay vì nối chuỗi SQL? — Tránh hỏng cú pháp với dấu
   nháy đơn (O'Brien) và tránh SQL injection; thư viện tự thoát ký tự đặc biệt.
3. `Cursor` khác `List` ở điểm nào? Vì sao `while (c.moveToNext())`? — Cursor là con trỏ
   chạy trên kết quả truy vấn, ban đầu nằm trước dòng đầu tiên; vòng `while` an toàn
   cả khi bảng rỗng, còn `moveToFirst()` + `do-while` sẽ crash khi không có dòng nào.
   Phải đóng Cursor trong `try-finally`.
4. `insert` trả về `-1` nghĩa là gì, xử lý thế nào? — Vi phạm ràng buộc (UNIQUE/NOT NULL);
   báo lỗi trên giao diện bằng `setError` + Toast, không thêm dòng.
5. Mẫu DAO giải quyết vấn đề gì? — Gom toàn bộ SQL vào một lớp; Activity chỉ gọi
   `themMoi()`, `layTatCa()`… nên đổi sang Room/API sau này chỉ sửa DAO.
