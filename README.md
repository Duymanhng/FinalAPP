# EduTier - Ứng dụng Tra cứu và Ôn tập Học liệu Thông minh

## Tổng quan
EduTier là ứng dụng Android hỗ trợ sinh viên tra cứu học liệu theo lộ trình 4 tầng (Lĩnh vực → Mức độ → Danh sách học liệu → Chi tiết học liệu), theo dõi tiến độ học tập, đặt lịch ôn tập, đồng hồ Pomodoro, đọc văn bản (TTS) và tạo tóm tắt / trắc nghiệm bằng Gemini AI.

## Cấu hình
- **Liên kết Firebase Realtime Database (`project_id: luu-thong-tin`):** Thực hiện bởi **Tuyết Băng** (`app/google-services.json`), phục vụ đồng bộ dữ liệu tài khoản, học liệu, tiến độ cá nhân và lịch đọc giữa SQLite offline và Firebase.

## Đóng góp theo nhánh người dùng

### 1. Nhánh `Duy-Mạnh` — Duy Mạnh (`Duymanhng`)
- `05a5a9f` (2026-11-27): Khởi tạo dự án (`first commit`).
- `0d7c130` (2026-12-02): Khai báo quyền và thẻ `<queries>` cho Android 11.
- `4d92d57` (2026-12-02): Thêm bảng màu chuẩn và khung giao diện chính.
- `bdcd50f` (2026-12-02): Cập nhật `MainActivity` khớp với layout mới.
- `fcd9e0a` (2026-12-07): Hoàn thiện hiển thị `TrangCaNhanActivity` và kiểm thử toàn bộ luồng ứng dụng.
- `b7600b7` (2026-12-11): Tích hợp `google-services.json` và `DatabaseHelper` từ nhánh `Băng`, bổ sung Firebase Realtime Database và đồng bộ với `HocLieu`.
- `378795b` (2026-12-13): Hoàn thiện SQLite offline, đồng bộ Firebase và sửa lỗi UI (#16).
- `9ce6399` (2026-12-13): Nâng cấp CSDL SQLite 5 bảng, đồng bộ Firebase đa thiết bị và hàng đợi offline.
- `17145d0` (2026-12-13): Hoàn thiện đổi ảnh đại diện, chọn ngày lịch đọc và màn hình thông báo.
- `5d4ee29` (2026-12-17): Khóa chỉnh sửa email tránh mất mật khẩu và tiến độ.
- `c71ba11` (2026-12-17): Xử lý callback xin quyền thông báo khi đặt lịch ôn tập.
- `e1a98bb` (2026-12-17): Cập nhật mục Cấu hình trong `README.md`.
- `24b6f00` (2026-12-21): Xử lý an toàn đồng bộ Firebase, `TRIM` `linhVuc` và đồng bộ tiến độ theo `userId`.
- `c517057` (2026-12-22): Bổ sung `WindowInsets` Android 15 (DanhSach, MucDo, QR) và sửa lọc nhóm Toán.
- `9c9780e` (2026-12-22): Khôi phục chọn 7 ngày trên `LichDocActivity` và bổ sung `WindowInsets`.
- `dbf7e29` (2026-12-22): Hiển thị đúng nhãn vai trò (Sinh viên / Quản trị viên) trên `ThemSuaHocLieuActivity`.
- `4a8c3fe` (2026-12-22): Khôi phục lịch đọc theo tháng từ nhánh `Quang` và sửa lỗi chọn ngày.
- `abfae64` (2026-12-22): Bọc `try-catch` khi parse `TaiKhoan` trong `DongBoFirebase` tránh crash.
- Phụ trách rà soát & merge các PR vào nhánh `dev` (từ #2 đến #48).
- `#5`: [Core] Khởi tạo Repo GitHub, nhánh `dev`, bảng màu chuẩn & `AndroidManifest`.
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#38`: [Storage] Lưu file học liệu gốc trên Google Drive & liên kết qua Firebase Realtime Database.
- `#43`: [Test & UI] Kiểm thử toàn diện Android 15 (Xiaomi 23049RAD8C), sửa `WindowInsets` & lọc nhóm Toán.

### 2. Nhánh `Quang` — Bachs (`s0nbach`)
- `7e89a50` (2026-12-07): Thêm chức năng quét mã QR.
- `9734759` (2026-12-07): Điều hướng Intent 4 tầng.
- `7fb50ca` (2026-12-14): Chỉnh sửa thanh tiến trình, quên mật khẩu, đổi email bằng OTP 4 số gửi đến email.
- `3103a08` (2026-12-15): Chỉnh sửa trang cá nhân, các thanh tiến trình, xóa sắp xếp lĩnh vực trong `MainActivity`.
- `85931e7` (2026-12-19): Cập nhật thêm trong màn hình quản trị viên, đặt thẻ đăng nhập làm trang đầu.
- `05ec140` (2026-12-19): Khôi phục file menu XML cho `BottomNavigationView` sửa lỗi thiếu ID (`nav_quay_lai_admin`, `nav_trang_chu`, `nav_tai_lieu`, ...).
- `f539e3a` (2026-12-19): Thêm nút mở giao diện học viên từ `QuanTriVienActivity` và đồng bộ điều hướng quay lại admin.
- `35b765f` (2026-12-20): Chỉnh sửa và tối ưu giao diện.
- `20befb1` (2026-12-20): Tối ưu giao diện ver2, tinh chỉnh lịch đọc, avatar và logo.
- `81a58bc` (2026-12-22): Cập nhật mã QR và camera.
- `d9c9948` (2026-12-22): Cập nhật chuỗi trang giới thiệu (`SloganActivity`, `GioiThieu2–5Activity`, `ChonDangNhapActivity`).
- `8f37584` (2026-12-24): Cập nhật ảnh minh họa lĩnh vực và tự động lưu phiên tài khoản người dùng.
- `#11`: [Intent] Xây dựng luồng điều hướng 4 tầng & Logic gợi ý chuyển cấp (>70%).
- `#17`: [AI/OCR] Tìm kiếm học liệu bằng Camera & Ảnh (Google ML Kit OCR).
- `#18`: [QR] Tạo mã QR chia sẻ & Quét mã QR mở nhanh học liệu (ZXing).
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#38`: [Storage] Lưu file học liệu gốc trên Google Drive & liên kết qua Firebase Realtime Database.
- `#41`: [UI/Theme] Xây dựng khung giao diện (Layout) và đồng bộ Theme cho toàn bộ app EduTier.

### 3. Nhánh `Đăng-Mạnh` — Max (`hoangdangmanh2k6-oss`)
- `e17a4cb` (2026-12-08): Hoàn thiện Pomodoro và định dạng văn bản AI.
- `8942448` (2026-12-09): Thiết kế Options Menu và chuẩn hóa bộ điều khiển Spinner lọc thể loại.
- `f438403` (2026-12-10): Hoàn thiện tính năng menu, spinner định dạng và sắp xếp.
- `3326387` (2026-12-11): Hoàn thiện AI đọc và Pomodoro.
- `8f4a8db` (2026-12-12): Cập nhật lịch đọc và rà soát các thành phần Issue #11.
- `3e70f19` (2026-12-17): Hoàn thiện chấm điểm trắc nghiệm và đặt lịch ôn tập.
- `36f0fd1` (2026-12-17): Ưu tiên `gemini-3.5-flash-lite` và `gemini-3-flash-preview` tránh timeout.
- `0743ae7` / `058f59e` (2026-12-20): Hoàn thiện Issue #11 và tách tiến độ theo `userId`.
- `#9`: [UI] Thiết kế Options Menu & Chuẩn hóa bộ điều khiển Spinner lọc thể loại.
- `#15`: [Feature] Tích hợp WebView đọc tại chỗ, Nghe TTS, Pomodoro 25p & Nhắc lịch.
- `#19`: [AI] Trợ lý AI Tóm tắt 5 ý trọng tâm & Sinh 5 câu trắc nghiệm (Gemini API).
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#40`: [QR] Sinh mã QR cho các học liệu đã tải lên Google Drive & Firebase.

### 4. Nhánh `Đoan` — Bế Thị Đoan (`bebon21032005-oss`)
- `2460cba` (2026-12-02): Hoàn thiện bộ giao diện XML và 8 Activity cho dự án EduTier.
- `888962d` (2026-12-02): Hoàn thiện bộ giao diện XML và 8 Activity cho dự án EduTier.
- `b333bfb` (2026-12-06): Chỉnh sửa giao diện.
- `12f09d0` (2026-12-06): Điều chỉnh và bổ sung một số giao diện.
- `ad000f2` (2026-12-06): Bổ sung và hoàn thiện 5 Activity (`MucDo`, `ChinhSuaTrangCaNhan`, Quản trị viên sinh viên & `ThongBao`).
- `f58e3dc` (2026-12-06): Hoàn thiện Activity, chuẩn hóa `MainActivity` và bổ sung `ic_code.xml` từ nhánh Đoan.
- `8aba1ae` (2026-12-06): Nối thông suốt luồng Intent và khai báo đầy đủ Activity trong Manifest.
- `#6`: [UI] Thiết kế giao diện Đăng nhập, Tầng 1 Lĩnh vực & Tầng 2 Mức độ.
- `#7`: [UI] Thiết kế giao diện Tầng 3 Danh sách, Tầng 4 Không gian học & Thêm/Sửa.
- `#10`: [UI] Lập trình `HocLieuAdapter` (ViewHolder) phân loại biểu tượng tài liệu.
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#29`: LOGO biểu tượng APP.
- `#39`: [Data] Tìm kiếm học liệu, tải lên Google Drive (`EduTier_HocLieu`) và cập nhật link vào Firebase.
- `#41`: [UI/Theme] Xây dựng khung giao diện (Layout) và đồng bộ Theme cho toàn bộ app EduTier.
- `#49`: [QA & Docs] Kiểm thử tác vụ & chụp ảnh màn hình các trang app phục vụ giới thiệu và báo cáo sản phẩm.

### 5. Nhánh `Nam` — Nam (`Nam2110206`)
- `86e988a` (2026-12-11): Tải lên các file ban đầu cho phần học liệu.
- `9222417` (2026-12-11): Cập nhật `AndroidManifest_snippet.xml`.
- `7378f24`, `2eeca98`, `4a281fe` (2026-12-13): Cập nhật `MainActivity.java` và bổ sung file.
- `767e9d9`, `edec509`, `5bc14cd`, `b63c651`, `ac52e5f` (2026-12-17): Cập nhật `activity_main.xml`, sửa thêm mức độ, cập nhật `MainActivity` và `HocLieuAdapter`.
- `1e1ed19`, `f51c9d1`, `76bd835`, `1ed0fe3`, `cfa94fc`, `ee37886`, `a4be18a` (2026-12-17): Bổ sung chọn file, cập nhật logic lọc, thêm lớp `KhoDuLieu`, refactor `SessionManager`, cập nhật `ChiTietHocLieuActivity`.
- `02a08ce` (2026-12-17, đã merge qua PR #35 vào `dev`): Chọn file `OpenDocument`, phân quyền học sinh và liên thông Admin.
- `#12`: [CRUD] Lập trình nghiệp vụ Thêm/Sửa/Xóa, Tủ yêu thích & Phân quyền.
- `#13`: [Search] Lập trình tìm kiếm đa trường (Tên & Tags), lọc & sắp xếp.
- `#14`: [Intent] Tích hợp Common Intents mở Trình duyệt, Gọi điện & Gửi Email.
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#29`: LOGO biểu tượng APP.

### 6. Nhánh `Băng` — Tuyết Băng (`TuyetBang2901`)
- `3a330aa` (2026-12-11): Liên kết Firebase (`google-services.json`, cấu hình `luu-thong-tin`).
- `f305ff3` (2026-12-17, đã merge qua PR #36 vào `dev`): Ghi nhận liên kết Firebase (`luu-thong-tin`) vào tài liệu `README.md`.
- `#8`: [DB] Xây dựng lớp Model `HocLieu` (14 thuộc tính) & Dữ liệu mẫu khởi tạo.
- `#16`: [DB] Thiết kế SQLite ngoại tuyến & Đồng bộ Firebase Realtime Database.
- `#20`: [QA & Release] Kiểm thử máy thật, Báo cáo 5 Chương, Demo 5p & Xuất `EduTier.apk`.
- `#38`: [Storage] Lưu file học liệu gốc trên Google Drive & liên kết qua Firebase Realtime Database.
- `#39`: [Data] Tìm kiếm học liệu, tải lên Google Drive (`EduTier_HocLieu`) và cập nhật link vào Firebase.
- `#41`: [UI/Theme] Xây dựng khung giao diện (Layout) và đồng bộ Theme cho toàn bộ app EduTier.
- `#49`: [QA & Docs] Kiểm thử tác vụ & chụp ảnh màn hình các trang app phục vụ giới thiệu và báo cáo sản phẩm.
