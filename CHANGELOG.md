# Changelog — Hello Baby Android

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
