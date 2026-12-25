# Hello Baby — Native Android App (`vn.personal.thaikyba`)

Ứng dụng native Android (Kotlin + Jetpack Compose + Material 3) đồng hành cùng mẹ trong suốt **Thai kỳ (42 tuần)** và **Nuôi con sơ sinh (0–24 tháng)**, thiết kế theo hệ thống nhận diện **Warm Ivory & Rose-Jade Atelier** ([`DESIGN.md`](DESIGN.md)), đồng bộ thời gian thực qua **Firebase Auth & Cloud Firestore** và tự kiểm tra cập nhật qua **GitHub Releases**.

> **Tải bản cài đặt APK mới nhất:** Xem mục [Releases](https://github.com/yeusaigon/HellobabyAPK/releases/latest) để tải file `.apk` đã ký sẵn và cài trực tiếp trên thiết bị Android (`minSdk 26` / Android 8.0+).

---

## Tính năng nổi bật (v2.2.0 — Codebase v9)

- **Nhận diện thương hiệu Warm Ivory & Rose-Jade Atelier (`DESIGN.md`, `Theme.kt`):**
  - Nền lụa ngà ấm áp (`#FBF8F3`) + thẻ ngọc trai (`#FFFFFF`) viền mảnh `1.dp` sắc nét, kết hợp bảng màu riêng cho **Thai kỳ** (Xanh ngọc bích `#0D6B63` + Vàng mật ong) và **Nuôi con** (Hồng san hô `#B8385E` + Kem đào).
  - Chế độ **Tối OLED Ban đêm** (`#100E10`) dịu mắt cho các cữ bú đêm.
  - Phối chữ Serif cho tiêu đề cảm xúc & Sans `tnum` (tabular numerals) cho bộ đếm/chỉ số y khoa.
- **Điều hướng Menu 3 gạch thoáng rộng (`MainActivity.kt`):**
  - Bỏ thanh menu chân trang để trả lại tối đa chiều cao hiển thị; thay bằng **Menu 3 gạch (`ModalNavigationDrawer`)** và thanh tiêu đề `Hello Baby` hiển thị Avatar theo chế độ hiện tại, nút chuyển chế độ nhanh và trạng thái đồng bộ đám mây.
- **Album Ảnh kiểu Samsung Gallery & Trình phát Video trong app (`GalleryComponents.kt`):**
  - **Ảnh (Dòng thời gian & Thư mục Album):** Nhóm ảnh theo ngày chụp, bật/tắt lưới **3 cột ↔ 4 cột**, giữ ảnh sạch thoáng không che chữ, hỗ trợ nhấn giữ **Chọn nhiều** để chuyển Album hoặc xóa hàng loạt.
  - **Trình xem ảnh toàn màn hình:** Vuốt ngang mượt, phóng to 2 ngón/chạm đúp, thanh **Filmstrip thu nhỏ** ở đáy, hiển thị rõ **Chú thích ảnh**, ngày chụp & album ngay phía trên thanh điều hướng hệ thống; hỗ trợ sửa chú thích & chia sẻ trực tiếp.
  - **Video:** Đồng bộ tiêu đề từ cả trường `title` và `note` của Web, tự tải **hình đại diện (thumbnail) thực tế của video YouTube** (`hqdefault.jpg`) và mở **trình phát video trực tiếp ngay trong app** (kèm nút mở sang YouTube khi cần).
- **Cài đặt & Hồ sơ tách riêng (`SettingsScreen.kt`):**
  - **Cập nhật Avatar 2 chế độ độc lập:** Ảnh đại diện riêng cho chế độ *Thai kỳ (Mẹ)* và *Nuôi con (Bé)*, tự động đổi theo chế độ đang bật.
  - **Khóa an toàn & Hỏi xác nhận trước khi sửa/lưu:** Che bớt số CCCD/BHYT mặc định ở chế độ xem, yêu cầu xác nhận rõ ràng trước khi mở khóa và trước khi lưu các thông tin nhạy cảm (*Nhóm máu, SĐT, BHYT, CCCD, Dị ứng, Hồ sơ Mẹ & Bé*).
- **Trải nghiệm Zero-Friction & Kho tri thức Y khoa:**
  - Ghi nhanh **1 chạm** (*Bú bình*, *Tã*) + **Undo Snackbar 5 giây**, **Live Timer** đếm giờ bú mẹ/giấc ngủ, `QuickLogBottomSheet` hợp nhất 10 loại dữ liệu, biểu đồ chuẩn WHO, 12 chuyên đề chăm sóc sơ sinh theo ngày tuổi và kiểm tra cập nhật tự động từ `yeusaigon/HellobabyAPK`.

---

## Cấu trúc mã nguồn chính

```text
├── DESIGN.md                                # Hệ thống token màu sắc, chữ, bo góc Warm Ivory & Rose-Jade
├── app/src/main/
│   ├── assets/thaiky_data.json              # Dữ liệu thai kỳ, thực phẩm, WHO, 12 chuyên đề sơ sinh
│   ├── java/vn/personal/thaikyba/
│   │   ├── MainActivity.kt                  # Menu 3 gạch (Drawer), TopBar thương hiệu & Update Dialog
│   │   ├── data/
│   │   │   ├── Models.kt                    # Data models & activeAvatarBase64() 2 chế độ
│   │   │   ├── PregnancyCalculator.kt       # Tuổi thai/bé, WHO, tìm kiếm không dấu, YouTube & mask ID
│   │   │   ├── FirebaseSyncRepository.kt    # Đồng bộ 13 bảng Firestore (hỗ trợ Web/Android avatar, note, video)
│   │   │   ├── LocalTrackerStore.kt         # Bộ nhớ đệm cục bộ & 2 avatar chế độ
│   │   │   └── GitHubUpdateChecker.kt       # Kiểm tra phát hành mới từ GitHub Releases API
│   │   └── ui/
│   │       ├── ThaiKyViewModel.kt           # StateFlow, Live Timer, Undo, Avatar & Gallery batch actions
│   │       ├── theme/Theme.kt               # HelloBabyTheme (Warm Ivory, Rose-Jade, Obsidian Dark)
│   │       └── screens/
│   │           ├── TodayScreen.kt           # Hôm nay: Atelier greeting, Arc/WHO hero, 1-tap & Live Timer
│   │           ├── TrackingHubScreen.kt     # Theo dõi: Nhật ký bé, WHO, Khám thai, Vắc-xin, Sức khỏe
│   │           ├── KnowledgeHubScreen.kt    # Cẩm nang: Gợi ý theo ngày tuổi, Thực phẩm, Thai giáo
│   │           ├── GalleryComponents.kt     # Album Samsung Gallery (Timeline/Folders/Viewer) & Video Player
│   │           ├── FamilyHubScreen.kt       # Kỷ niệm, Tài chính & Đồng bộ Vợ–Chồng
│   │           ├── SettingsScreen.kt        # Cài đặt tách riêng: 2 Avatar chế độ & Khóa bảo vệ Y tế/CCCD
│   │           └── QuickLogBottomSheet.kt   # Bottom Sheet nhập liệu hợp nhất 10 loại
└── test/java/vn/personal/thaikyba/
    └── ThaiKyCoreTest.kt                    # 15 JUnit tests (YouTube, Avatar, Masking, WHO, Updater...)
```

---

## Cấu hình Firebase & Build từ mã nguồn

Vì lý do bảo mật, file cấu hình Firebase thật (`app/google-services.json`) và keystore phát hành (`*.jks`, `keystore.properties`) **không được đưa lên repository công khai này** (đã loại trừ trong `.gitignore`).

1. Tạo dự án trên [Firebase Console](https://console.firebase.google.com/), bật **Authentication** (Google & Email/Password) và **Cloud Firestore**.
2. Thêm ứng dụng Android với package `vn.personal.thaikyba` và khai báo SHA-1/SHA-256 của keystore bạn dùng.
3. Tải `google-services.json` đặt vào `app/google-services.json` (tham khảo cấu trúc tại [`app/google-services.example.json`](app/google-services.example.json)).
4. Chạy test và build:

```bash
./gradlew testDebugUnitTest
./gradlew lintRelease
./gradlew assembleDebug
```
