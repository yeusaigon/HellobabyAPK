# Changelog — Hello Baby Android

## [2.3.0] - 2026-12-25 (versionCode: 10)
### Giao diện Marshmallow & Candy Pastel + Thích ứng đa màn hình
- **Theme dễ thương, vui tươi (`DESIGN.md`, `Theme.kt`):** Bảng màu pastel kẹo bông (*Thai kỳ* ngọc hà, *Nuôi con* dâu sữa) và chế độ tối **Đêm Sao Ru Bé**; họa tiết mây/sao `CandyCloudBackdrop`, vòng hào quang cầu vồng quanh Avatar, bo góc marshmallow (`22–28.dp`) và hiệu ứng tương tác lò xo (`bouncyClick`, nhịp tim thai máy, progress bar & `animateContentSize`).
- **Thống nhất 1 font chữ bo tròn Nunito:** Đóng gói offline 5 trọng số tĩnh Google Fonts `Nunito` trong `app/src/main/res/font/` làm font duy nhất toàn app kèm `tnum` cho số liệu.
- **Tương thích mọi kích thước màn hình (`ScreenWidthTier`):**
  - Điện thoại nhỏ `< 360dp`: nút ghi nhanh xếp lưới `2x2` thoáng mắt.
  - Điện thoại chuẩn: lưới `1x4`, ảnh `3–4` cột, album `2` cột.
  - Tablet / Máy gập `>= 600dp`: lưới ảnh `4–6` cột, album `4` cột, video/cẩm nang/theo dõi **2 cột**, form cài đặt & đồng bộ căn giữa.
  - Tablet lớn `>= 840dp`: `PermanentNavigationDrawer` cố định bên trái.
- **Trang chủ tinh giản & dọn gọn câu chữ:** Bỏ nút chuyển chế độ ngoài trang chủ (chỉ giữ trong *Menu 3 gạch* và *Cài đặt*), bỏ Avatar trùng ở TopBar để giữ **1 Avatar trung tâm cỡ lớn (`78.dp` / `86.dp`)**, đổi nút nổi thành nút tròn **`+ Thêm`** (`CircleShape`, `58.dp`) và rút gọn nhãn nút/mô tả thừa toàn app.
- **Album ảnh vuốt liên tục mượt mà:** Sửa `detectTransformGestures` bằng `shouldConsumeViewerTransform` + `beyondViewportPageCount = 1`, cho phép vuốt ngang liên tục qua toàn bộ ảnh ở mức zoom `1x` và phóng to/kéo 2 ngón khi cần.
- **Bổ sung 35 hình minh họa tải từ Wikimedia Commons / Blausen / CDC (đóng gói offline) & Kiến thức Nhi khoa chuyên sâu:**
  - Tải, kiểm duyệt trực quan và nén tối ưu **35 hình minh họa (`res/drawable/ill_*.jpg`, ~2.2 MB)** cho từng mốc tháng tuổi (0–24 tháng), từng thao tác chăm bé và từng bệnh lý nhi khoa (chạm vào ảnh để phóng to).
  - Mở rộng `babyMilestones` (15 mốc `0–24 tháng`) với kiến thức chăm bé hàng tháng, nguồn **CDC / WHO / Bệnh viện Nhi Đồng 1** và video YouTube hướng dẫn.
  - Bổ sung 14 thẻ **Thao tác chăm bé & Sơ cứu** (thêm *Sơ cứu sặc sữa/hóc dị vật 5 vỗ lưng – 5 ấn ngực* và *Tập nằm sấp Tummy Time / Vệ sinh mũi*) kèm ảnh minh họa từng tư thế và các bước thực hiện chi tiết.
  - Xây dựng mới chuyên mục **10 Bệnh thường gặp ở trẻ nhỏ & Cách xử lý** (*Vàng da, Sốt & Co giật, Viêm tiểu phế quản RSV, Tiêu chảy cấp/Oresol, Tay Chân Miệng, Nôn trớ GER, Hăm tã & Chàm sữa, Tưa lưỡi, Viêm tai giữa, Táo bón*), ghi rõ triệu chứng, cách xử lý, điều tuyệt đối tránh, cảnh báo đỏ, trích nguồn chính thống (*BV Nhi Đồng 1, BV Nhi Trung ương, Từ Dũ, Vinmec, VNVC, CDC, WHO*) và nút xem **Video YouTube ngay trong app**.
- **Kiểm thử:** Bộ kiểm thử `ThaiKyCoreTest` đạt **17/17 JUnit tests** kiểm tra cả `pediatricDiseases`, ánh xạ `illustrationKey`, nguồn trích dẫn `https://`, ID YouTube hợp lệ, `computeScreenWidthTier` và `shouldConsumeViewerTransform`.

## [2.2.0] - 2026-12-25 (versionCode: 9)
### Nhận diện thương hiệu & Không gian hiển thị thoáng rộng
- Xây dựng hệ thống giao diện **Warm Ivory & Rose-Jade Atelier** ([`DESIGN.md`](DESIGN.md), `Theme.kt`): nền Silk Ivory ấm (`#FBF8F3`), bảng màu riêng biệt cho **Thai kỳ** (Jade `#0D6B63`) và **Nuôi con** (Rose-Coral `#B8385E`), chế độ tối OLED Velvet Obsidian (`#100E10`), phối chữ Serif cảm xúc và Sans `tnum`.
- Thay thanh menu chân trang bằng **Menu 3 gạch (`ModalNavigationDrawer`)** và TopBar `Hello Baby` để mở rộng tối đa không gian nội dung.

### Tối ưu Album Ảnh kiểu Samsung Gallery & Trình phát Video trong app
- **Khắc phục hiển thị chú thích ảnh:** Đọc đa trường `note`/`caption`/`description`/`title` từ Firestore và đặt khung chú thích nổi bật ngay phía trên thanh điều hướng hệ thống (`navigationBarsPadding`) kèm nút **Sửa chú thích** trực tiếp.
- **Trải nghiệm Samsung Gallery:** Bổ sung tab **Ảnh** (gom nhóm theo ngày, chuyển lưới 3–4 cột, ảnh sạch không bị nhãn che), tab **Album** (thư mục ảnh trực quan), nhấn giữ **Chọn nhiều** để chuyển Album hoặc xóa hàng loạt; trình xem toàn màn hình hỗ trợ vuốt ngang, phóng to 2 ngón/chạm đúp và thanh **Filmstrip** thu nhỏ bên dưới.
- **Khắc phục tab Video:** Đọc đúng tiêu đề video từ cả Web (`note`) và Android (`title`), tự lấy tiêu đề qua `noembed.com` khi dán link, hiển thị **thumbnail YouTube thật (`hqdefault.jpg`)** và bổ sung **trình phát video YouTube trực tiếp trong app**.

### Tách riêng màn hình Cài đặt, Avatar 2 chế độ & Khóa bảo vệ Y tế/CCCD
- Tách [`SettingsScreen.kt`](app/src/main/java/vn/personal/thaikyba/ui/screens/SettingsScreen.kt) thành màn hình riêng trong Menu 3 gạch.
- Hỗ trợ cập nhật **2 ảnh đại diện độc lập** cho chế độ *Thai kỳ (Mẹ)* và *Nuôi con (Bé)*, tự động hiển thị đúng avatar theo chế độ đang bật.
- Mặc định khóa chỉnh sửa và che bớt số **CCCD / BHYT**; luôn hỏi xác nhận trước khi mở khóa sửa và trước khi lưu các thông tin *Y tế, CCCD, Hồ sơ Mẹ & Bé*.
- Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **15/15 unit tests PASS**, `lintRelease` 0 errors, ký số v2 hợp lệ.

## [2.1.0] - 2026-12-25 (versionCode: 8)
- Tối ưu thao tác ghi nhanh 1 chạm + Hoàn tác Undo 5 giây, Live Timer bú mẹ/giấc ngủ, `QuickLogBottomSheet` hợp nhất 10 loại ghi chú, ghim gợi ý sơ sinh theo ngày tuổi và tích hợp tự kiểm tra cập nhật GitHub Releases.
