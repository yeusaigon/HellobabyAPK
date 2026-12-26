# Hello Baby — Native Android App (`vn.personal.thaikyba`)

Ứng dụng native Android (Kotlin + Jetpack Compose + Material 3) đồng hành cùng mẹ trong suốt **Thai kỳ (42 tuần)** và **Nuôi con sơ sinh (0–24 tháng)**, thiết kế theo hệ thống nhận diện **Marshmallow & Candy Pastel** ([`DESIGN.md`](DESIGN.md)), đồng bộ thời gian thực qua **Firebase Auth & Cloud Firestore** và tự kiểm tra cập nhật qua **GitHub Releases**.

> **Tải bản cài đặt APK mới nhất:** Xem mục [Releases](https://github.com/yeusaigon/HellobabyAPK/releases/latest) để tải file `.apk` đã ký sẵn và cài trực tiếp trên thiết bị Android (`minSdk 26` / Android 8.0+).

---

## Tính năng nổi bật (v2.5.0 — Codebase v14)

- **Chuẩn tăng trưởng Bộ Y tế Việt Nam (`QĐ 3777/QĐ-BYT`) & WHO LMS chính xác:**
  - Tích hợp đầy đủ bộ tham số **WHO Child Growth Standards (`L, M, S`)** từ CDC/WHO trong `thaiky_data.json`: **25 mốc (0–24 tháng)** cho *Cân nặng/Tuổi* & *Chiều dài/Tuổi* và **131 mốc (45.0–110.0 cm)** cho *Cân nặng/Chiều dài* (`wflBoysLms`, `wflGirlsLms`).
  - Tính **tuổi thực chính xác theo ngày** (`computeExactAgeMonths`) và nội suy tuyến tính `L, M, S` để không còn làm tròn thô giai đoạn sơ sinh (`0–15 ngày`) và luôn giữ mốc cân nặng lúc chào đời trừ khi cân trùng ngày sinh.
  - Chọn nhanh 2 chế độ ngay trong tab **Tăng trưởng & Cân mẹ** (`TrackingHubScreen.kt`, lưu vào `LocalTrackerStore`):
    - **Bộ Y tế VN (`VIETNAM_MOH` — mặc định):** Phân loại theo thang **Z-score SD** chuẩn Viện Dinh dưỡng Quốc gia (*Nhẹ cân Độ I `-3..-2 SD`*, *Độ II `< -3 SD`*, *Đạt chuẩn `-2..+2 SD`*, *Thấp còi*, *Gầy còm / Thừa cân / Béo phì* theo **Cân nặng/Chiều dài** và mốc sinh lý trẻ Việt).
    - **WHO Quốc tế (`WHO_PERCENTILE`):** Hiển thị bách phân vị `P1–P99` theo $\Phi(Z)$.
  - Biểu đồ `BabyGrowthCanvasCurve` vẽ kèm **vùng xanh an toàn `-2 SD .. +2 SD`** + **đường trung vị `0 SD`**, và `QuickLogBottomSheet` xem trước đánh giá chuẩn VN/WHO ngay khi nhập số liệu.
- **Tác giả tinh gọn & Tự kiểm tra cập nhật GitHub 2 tầng (`v2.4.1–v2.4.2`):**
  - Thẻ Tác giả trong **Cài đặt** hiển thị gọn: *Phan Minh Trí*, tên phần mềm, phiên bản, ngày cập nhật và tự kiểm tra âm thầm bản phát hành mới khi mở trang Cài đặt.
  - Cơ chế dự phòng 2 tầng (`GitHubUpdateChecker.kt`): REST API → Web Redirect `/releases/latest` + `expanded_assets` khi gặp HTTP `403`/`429` trên IP mạng di động.
- **Màn hình khởi động thương hiệu (kiểu Facebook Launch Screen):** Tích hợp `androidx.core:core-splashscreen` đồng bộ màu nền Sáng/Tối không nháy trắng, kết hợp `HelloBabySplashOverlay` chuyển cảnh mượt với logo **Hello Baby** mỗi lần mở app (chỉ chạy 1 lần khi cold start, không lặp lại khi xoay màn hình).
- **Tái cấu trúc Menu 3 gạch 6 mục rõ ràng (`MainActivity.kt`):**
  - **Hôm nay:** Tổng quan, avatar lớn duy nhất, lối tắt 1 chạm và tổng hợp chi khám & mua sắm.
  - **Theo dõi (`TrackingHubScreen.kt`):** Đã bỏ hoàn toàn tab **Ăn / Ngủ / Tã** — *Thai kỳ* (Thai máy, Huyết áp / Đường, Đồ đi sinh) · *Nuôi con* (Tăng trưởng & Cân mẹ, Tiêm chủng, Huyết áp / Đường).
  - **Sổ khám & Chi tiêu (`FinanceVisitsScreen.kt`):** Gộp riêng **Sổ khám** (Ngày, Giờ, Địa điểm, Lý do, Bác sĩ, Dặn dò & Chi phí VNĐ + 10 mốc khám thai) và **Chi tiêu** (tổng cộng gộp **Khám bệnh + Mua sắm**), đồng bộ `users/{uid}/visits`.
  - **Cẩm nang (`KnowledgeHubScreen.kt`):** 35 ảnh minh họa offline, 15 mốc tháng tuổi, 14 thao tác sơ cứu, 10 bệnh thường gặp.
  - **Kỷ niệm (`FamilyHubScreen.kt`):** Toàn màn hình cho Album kiểu Samsung Gallery & Video.
  - **Cài đặt & Đồng bộ (`SettingsScreen.kt`, `AuthAndSyncPane.kt`):** Gồm 2 tab **Hồ sơ & Giao diện** (*thẻ Tác giả tinh gọn & tự kiểm tra cập nhật khi mở trang*) và **Tài khoản & Đồng bộ Vợ–Chồng**.
- **Tinh giản giao diện Nuôi con & Nút dấu `+` gọn sạch:**
  - Bỏ mục **Nước lợi sữa** khỏi trang chủ *Hôm nay* ở chế độ *Nuôi con*.
  - Bỏ chữ thừa `"Thêm"` trong nút tròn nổi `+` (chỉ giữ biểu tượng `+` trực quan) cùng các nút `+` trong *Album/Video*, *Sổ khám & Chi tiêu* và *Giỏ đồ đi sinh*.
- **Vá lỗi & tối ưu độ mượt:**
  - Mở video trực tiếp bằng ứng dụng YouTube / trình duyệt mặc định khi bấm vào thẻ video (ở cả *Album/Video* và *Cẩm nang*).
  - Sửa lối tắt *Cảnh báo đỏ Mẹ & Bé* chế độ *Nuôi con* mở đúng tab **Cảnh báo & Kiêng kỵ** (tab `4`), cập nhật đúng số lượng chuyên đề (`14`), sửa phụ đề trùng ở ô *Đường huyết*.
  - Bổ sung bắt lỗi `onReceivedError` + timeout an toàn 4 giây cho trình phát video YouTube trong app, tối ưu `remember` cho `babyAge` & `PathEffect`, xóa 2 tài nguyên icon cũ thừa để `UnusedResources = 0`.

- **Giao diện Marshmallow & Candy Pastel (`DESIGN.md`, `Theme.kt`):**
  - Bảng màu pastel kẹo bông dịu mắt (`#FFF9FB` / `#F7FFFC`), bo góc tròn mềm mại (`22–28.dp`), họa tiết mây/ngôi sao (`CandyCloudBackdrop`), vòng hào quang cầu vồng quanh Avatar và chế độ tối **Đêm Sao Ru Bé** dịu mắt cho các cữ bú đêm.
  - Thống nhất **1 font chữ bo tròn Google Fonts Nunito** đóng gói offline trong `res/font/` trên toàn bộ ứng dụng kèm `tnum` cho bộ đếm và chỉ số y khoa.
  - Hiệu ứng tương tác sinh động: nút nảy lò xo (`bouncyClick`), vòng tiến độ cung tròn, nhịp đập tim thai máy, biểu tượng timer thở nhịp và chuyển tab/mở rộng mượt mà (`animateContentSize`).
- **Tương thích đa thiết bị (Compact Phone ↔ Tablet / Màn hình gập):**
  - Phân tầng kích thước `ScreenWidthTier` (`COMPACT_PHONE < 360dp`, `PHONE`, `TABLET 600–839dp`, `LARGE_TABLET >= 840dp`).
  - Tự động bố trí lưới **2x2 / 1x4** cho nút thao tác nhanh, **3–6 cột** ảnh, **2–4 cột** album, **1–2 cột** video, biểu mẫu căn giữa chuẩn rộng và `PermanentNavigationDrawer` cố định trên màn hình lớn `>= 840dp`.
- **Trang chủ gọn thoáng (`MainActivity.kt`, `TodayScreen.kt`):**
  - Điều hướng bằng **Menu 3 gạch**; ẩn nút chuyển chế độ ngoài trang chủ (chỉ đặt trong *Menu 3 gạch* và *Cài đặt*); gỡ Avatar trùng ở TopBar để giữ **1 Avatar trung tâm cỡ lớn (`78.dp` / `86.dp` tablet)** kèm nút tròn nổi **`+`** (`CircleShape`, `56.dp`).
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
│   ├── assets/thaiky_data.json              # Dữ liệu thai kỳ, thực phẩm, WHO LMS 0–24t & WFL, chuyên đề sơ sinh
│   ├── res/font/                            # Bộ font tĩnh Google Fonts Nunito (5 trọng số)
│   ├── java/vn/personal/thaikyba/
│   │   ├── MainActivity.kt                  # Menu 3 gạch adaptive (Modal/Permanent Drawer) & Update Dialog
│   │   ├── data/
│   │   │   ├── Models.kt                    # Data models, WhoLmsPoint, GrowthStandardMode & BabyGrowthAssessment
│   │   │   ├── PregnancyCalculator.kt       # Tuổi thực theo ngày, WHO LMS Z-score/SD, chuẩn Bộ Y tế VN, YouTube
│   │   │   ├── FirebaseSyncRepository.kt    # Đồng bộ Firestore (hỗ trợ Web/Android avatar, note, video)
│   │   │   ├── LocalTrackerStore.kt         # Bộ nhớ đệm cục bộ, 2 avatar chế độ & chuẩn tăng trưởng
│   │   │   └── GitHubUpdateChecker.kt       # Kiểm tra phát hành mới 2 tầng (REST API + Web Redirect)
│   │   └── ui/
│   │       ├── ThaiKyViewModel.kt           # StateFlow, Live Timer, Undo, Auto-update & Growth timeline
│   │       ├── theme/Theme.kt               # HelloBabyTheme, Nunito FontFamily, ScreenWidthTier & Backdrop
│   │       └── screens/
│   │           ├── TodayScreen.kt           # Hôm nay: Avatar lớn, dải -2SD..+2SD & WHO hero, 1-tap, Timer
│   │           ├── TrackingHubScreen.kt     # Theo dõi đa cột: Nhật ký bé (Bộ Y tế VN / WHO), Khám thai, Vắc-xin
│   │           ├── KnowledgeHubScreen.kt    # Cẩm nang đa cột: Gợi ý ngày tuổi, Thực phẩm, Thai giáo
│   │           ├── GalleryComponents.kt     # Album Samsung Gallery vuốt liên tục & Video Player
│   │           ├── FamilyHubScreen.kt       # Kỷ niệm & Tài nguyên gia đình
│   │           ├── FinanceVisitsScreen.kt   # Sổ khám bệnh (VNĐ) & Chi tiêu hợp nhất
│   │           ├── SettingsScreen.kt        # Cài đặt tách riêng: Tác giả, 2 Avatar, Khóa Y tế & Đồng bộ
│   │           └── QuickLogBottomSheet.kt   # Bottom Sheet nhập liệu + xem trước Z-score/SD trực tiếp
└── test/java/vn/personal/thaikyba/
    └── ThaiKyCoreTest.kt                    # 20 JUnit tests (WHO LMS, VN MOH vs WHO, ScreenWidthTier, YouTube...)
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
