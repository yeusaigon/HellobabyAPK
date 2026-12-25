# Hello Baby — Native Android App (`vn.personal.thaikyba`)

Ứng dụng native Android (Kotlin + Jetpack Compose + Material 3) đồng hành cùng mẹ trong suốt **Thai kỳ (42 tuần)** và **Nuôi con sơ sinh (0–24 tháng)**, thiết kế theo hệ thống nhận diện **Marshmallow & Candy Pastel** ([`DESIGN.md`](DESIGN.md)), đồng bộ thời gian thực qua **Firebase Auth & Cloud Firestore** và tự kiểm tra cập nhật qua **GitHub Releases**.

> **Tải bản cài đặt APK mới nhất:** Xem mục [Releases](https://github.com/yeusaigon/HellobabyAPK/releases/latest) để tải file `.apk` đã ký sẵn và cài trực tiếp trên thiết bị Android (`minSdk 26` / Android 8.0+).

---

## Tính năng nổi bật (v2.3.0 — Codebase v10)

- **Giao diện Marshmallow & Candy Pastel (`DESIGN.md`, `Theme.kt`):**
  - Bảng màu pastel kẹo bông dịu mắt (`#FFF9FB` / `#F7FFFC`), bo góc tròn mềm mại (`22–28.dp`), họa tiết mây/ngôi sao (`CandyCloudBackdrop`), vòng hào quang cầu vồng quanh Avatar và chế độ tối **Đêm Sao Ru Bé** dịu mắt cho các cữ bú đêm.
  - Thống nhất **1 font chữ bo tròn Google Fonts Nunito** đóng gói offline trong `res/font/` trên toàn bộ ứng dụng kèm `tnum` cho bộ đếm và chỉ số y khoa.
  - Hiệu ứng tương tác sinh động: nút nảy lò xo (`bouncyClick`), vòng tiến độ cung tròn, nhịp đập tim thai máy, biểu tượng timer thở nhịp và chuyển tab/mở rộng mượt mà (`animateContentSize`).
- **Tương thích đa thiết bị (Compact Phone ↔ Tablet / Màn hình gập):**
  - Phân tầng kích thước `ScreenWidthTier` (`COMPACT_PHONE < 360dp`, `PHONE`, `TABLET 600–839dp`, `LARGE_TABLET >= 840dp`).
  - Tự động bố trí lưới **2x2 / 1x4** cho nút thao tác nhanh, **3–6 cột** ảnh, **2–4 cột** album, **1–2 cột** video, biểu mẫu căn giữa chuẩn rộng và `PermanentNavigationDrawer` cố định trên màn hình lớn `>= 840dp`.
- **Trang chủ gọn thoáng (`MainActivity.kt`, `TodayScreen.kt`):**
  - Điều hướng bằng **Menu 3 gạch**; ẩn nút chuyển chế độ ngoài trang chủ (chỉ đặt trong *Menu 3 gạch* và *Cài đặt*); gỡ Avatar trùng ở TopBar để giữ **1 Avatar trung tâm cỡ lớn (`78.dp` / `86.dp` tablet)** kèm nút tròn **`+ Thêm`** (`CircleShape`, `58.dp`).
- **Album Ảnh kiểu Samsung Gallery & Trình phát Video trong app (`GalleryComponents.kt`):**
  - **Vuốt ngang liên tục mượt mà:** Fix xung đột cử chỉ để vuốt 1 ngón qua toàn bộ ảnh ở mức `1x` (`beyondViewportPageCount = 1`), hỗ trợ zoom 2 ngón/chạm đúp, thanh **Filmstrip**, chú thích rõ ràng, chọn nhiều để chuyển Album hoặc xóa hàng loạt.
  - **Video:** Đồng bộ tiêu đề từ `title` / `note` Web, tải thumbnail YouTube (`hqdefault.jpg`) và mở trình phát trực tiếp trong app.
- **Cài đặt & Hồ sơ tách riêng (`SettingsScreen.kt`):**
  - Cập nhật **Avatar 2 chế độ** (*Thai kỳ* / *Nuôi con*), khóa bảo vệ thông tin **Y tế & CCCD/BHYT** (che mặc định) và hỏi xác nhận trước khi mở khóa hoặc lưu.
- **Cẩm nang Nhi khoa Minh họa Offline, Bệnh thường gặp & Video chính thống (`KnowledgeHubScreen.kt`, `thaiky_data.json`):**
  - **35 hình minh họa nguồn mở Wikimedia Commons / Blausen / CDC / NIH** đóng gói sẵn trong `res/drawable/ill_*.jpg` (chạm để phóng to chi tiết).
  - **15 mốc phát triển 0–24 tháng** kèm ảnh minh họa từng giai đoạn tuổi, kiến thức chăm bé từng tháng (*ăn, ngủ, Tummy Time, vệ sinh răng miệng, tiêm chủng, an toàn nhà cửa*), nguồn CDC/WHO/Nhi Đồng 1 và video YouTube tương ứng.
  - **14 hướng dẫn thao tác chăm sóc sơ sinh & cấp cứu** (ngậm bắt vú, vỗ ợ hơi, tắm bé, vệ sinh rốn EENC, ngủ an toàn SIDS, nằm sấp Tummy Time, vệ sinh mũi và **sơ cứu sặc sữa/hóc dị vật 5 vỗ lưng – 5 ấn ngực**).
  - **10 bệnh thường gặp ở trẻ em & cách xử lý chuẩn y khoa** (*Vàng da sơ sinh, Sốt & Co giật, Viêm tiểu phế quản RSV, Tiêu chảy cấp/Oresol, Tay Chân Miệng, Trào ngược GER, Hăm tã & Chàm sữa, Tưa lưỡi, Viêm tai giữa, Táo bón*) với phác đồ chăm sóc tại nhà, điều tuyệt đối tránh, dấu hiệu nguy hiểm đi viện ngay, liên kết nguồn gốc và trình phát **Video YouTube ngay trong app**.
- **Trải nghiệm Zero-Friction:** Ghi nhanh 1 chạm (*Bú bình*, *Tã*) + Undo Snackbar 5 giây, Live Timer bú mẹ/giấc ngủ, `QuickLogBottomSheet`, biểu đồ WHO và kiểm tra cập nhật từ `yeusaigon/HellobabyAPK`.

---

## Cấu trúc mã nguồn chính

```text
├── DESIGN.md                                # Hệ thống token Marshmallow & Candy Pastel
├── app/src/main/
│   ├── assets/thaiky_data.json              # Dữ liệu thai kỳ, thực phẩm, WHO, 12 chuyên đề sơ sinh
│   ├── res/font/                            # Bộ font tĩnh Google Fonts Nunito (5 trọng số)
│   ├── java/vn/personal/thaikyba/
│   │   ├── MainActivity.kt                  # Menu 3 gạch adaptive (Modal/Permanent Drawer) & Update Dialog
│   │   ├── data/
│   │   │   ├── Models.kt                    # Data models & activeAvatarBase64() 2 chế độ
│   │   │   ├── PregnancyCalculator.kt       # Tuổi thai/bé, WHO, tìm kiếm không dấu, YouTube & mask ID
│   │   │   ├── FirebaseSyncRepository.kt    # Đồng bộ Firestore (hỗ trợ Web/Android avatar, note, video)
│   │   │   ├── LocalTrackerStore.kt         # Bộ nhớ đệm cục bộ & 2 avatar chế độ
│   │   │   └── GitHubUpdateChecker.kt       # Kiểm tra phát hành mới từ GitHub Releases API
│   │   └── ui/
│   │       ├── ThaiKyViewModel.kt           # StateFlow, Live Timer, Undo, Avatar & Gallery batch actions
│   │       ├── theme/Theme.kt               # HelloBabyTheme, Nunito FontFamily, ScreenWidthTier & Backdrop
│   │       └── screens/
│   │           ├── TodayScreen.kt           # Hôm nay: Avatar lớn duy nhất, Arc/WHO hero, 1-tap & Live Timer
│   │           ├── TrackingHubScreen.kt     # Theo dõi đa cột: Nhật ký bé, WHO, Khám thai, Vắc-xin
│   │           ├── KnowledgeHubScreen.kt    # Cẩm nang đa cột: Gợi ý ngày tuổi, Thực phẩm, Thai giáo
│   │           ├── GalleryComponents.kt     # Album Samsung Gallery vuốt liên tục & Video Player
│   │           ├── FamilyHubScreen.kt       # Kỷ niệm, Tài chính & Đồng bộ Vợ–Chồng
│   │           ├── SettingsScreen.kt        # Cài đặt tách riêng: Đổi chế độ, 2 Avatar & Khóa Y tế/CCCD
│   │           └── QuickLogBottomSheet.kt   # Bottom Sheet nhập liệu hợp nhất 10 loại
└── test/java/vn/personal/thaikyba/
    └── ThaiKyCoreTest.kt                    # 17 JUnit tests (ScreenWidthTier, Viewer, YouTube, WHO...)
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
