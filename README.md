# Hello Baby — Native Android App (`vn.personal.thaikyba`)

Ứng dụng native Android (Kotlin + Jetpack Compose + Material 3) đồng hành cùng mẹ trong suốt **Thai kỳ (42 tuần)** và **Nuôi con (0 – 10 tuổi)**, thiết kế theo hệ thống nhận diện **Marshmallow & Candy Pastel** ([`DESIGN.md`](DESIGN.md)), đồng bộ thời gian thực qua **Firebase Auth & Cloud Firestore** và tự kiểm tra cập nhật qua **GitHub Releases**.

> **Tải bản cài đặt APK mới nhất:** Xem mục [Releases](https://github.com/yeusaigon/HellobabyAPK/releases/latest) để tải file `.apk` đã ký sẵn và cài trực tiếp trên thiết bị Android (`minSdk 26` / Android 8.0+).

---

## Tính năng nổi bật (v3.2.0 — Codebase v21)

- **Cài đặt 3 Tab & Cuộn/Vuốt Siêu Mượt (`SettingsScreen.kt`, `GalleryImageCache.kt`, `Theme.kt`):** Tách Cài đặt thành 3 tab gọn gàng (**Hồ sơ** · **Giao diện** · **Tài khoản**); loại bỏ giải mã Avatar đồng bộ trên UI Thread bằng `avatarMemoryCache` `8 MB` giải mã nền kèm `prefetchAvatars` khi mở app, bật `beyondViewportPageCount = 1`, `key` ổn định và loại bỏ nested overdraw / `animateContentSize()` thừa.
- **Thư viện ảnh mượt mà 2 tầng Cache (`GalleryImageCache.kt`, `GalleryComponents.kt`, `Theme.kt`):** Loại bỏ hoàn toàn giải mã đồng bộ trên Main Thread; sử dụng RAM Thumbnail `LruCache 32 MB` (`320 px`) + RAM Full-res `36 MB` + Disk Thumbnail Cache `40 MB` kèm nạp trước ngầm (`prefetchThumbs` / `prefetchAdjacentFull`) và khóa O(1).
- **Chuẩn phát hành Google Play (`SettingsScreen.kt`, `AuthAndSyncPane.kt`, `FirebaseSyncRepository.kt`):** Xóa vĩnh viễn tài khoản & toàn bộ dữ liệu đám mây (xác nhận nhập `XOA`), kèm **Tuyên bố miễn trừ Y khoa & Quyền riêng tư** ngay trong *Cài đặt*.
- **Chuẩn ảnh WebP 90% (≤ 300 KB) & Tự động chuyển đổi có Sao lưu (`ImageWebpOptimizer.kt`, `ImageBackupStore.kt`, `SettingsScreen.kt`):** Tự sửa xoay EXIF và nén ảnh Album `1440 px` / Avatar `400 px` sang WebP `90%` với trần `≤ 300 KB` Firestore; tự động chuyển đổi ảnh JPEG/PNG cũ kèm bản sao lưu gốc 2 tầng (trên máy & `photo_backups` Firestore) cho phép khôi phục 1 chạm.
- **Giao diện tinh gọn, không trùng lặp (`v2.8.0`):** Loại bỏ toàn bộ dòng giải thích lặp lại ở Trang chủ WHO, Menu 3 gạch, thẻ *SHA-1 Firebase* kỹ thuật trên màn hình Đăng nhập, lịch sử đo tăng trưởng, gộp tiến độ Tiêm chủng vào thẻ ưu tiên và thu gọn 2 hướng dẫn đo Huyết áp / Đường huyết thành nút chip.
- **Avatar phóng to & Tùy chọn ẩn/hiện Ghi nhanh (`TodayScreen.kt`, `SettingsScreen.kt`, `QuickLogBottomSheet.kt`):**
  - Tăng cỡ Avatar Trang chủ (`92dp` / `102dp` tablet) kèm hiệu ứng **Spring bounce** phóng to `210dp` khi chạm vào ảnh.
  - Trang chủ *Nuôi con* mặc định ẩn phần ghi nhanh *Bú bình, Bú mẹ, Thay tã, Giấc ngủ* (chuyển ô thống kê sang **Huyết áp / Đường** và rút gọn nút `+`); bật lại qua công tắc **`Ghi nhanh Bú / Tã / Giấc ngủ`** trong *Cài đặt → Chế độ & Giao diện*.
- **Cẩm nang Infographic & Theo dõi/Sổ khám 1 chạm (`KnowledgeVisualComponents.kt`, `TrackingHubScreen.kt`, `FinanceVisitsScreen.kt`):**
  - Ghim **Mốc hiện tại của bé** kèm vòng tròn **E.A.S.Y 24h**, **Thước nhiệt kế Sốt**, **Timeline `1 → 2 → 3`**, **Thẻ 2 cột Dân gian vs Y khoa** và **Thanh 3 Tam cá nguyệt**.
  - Ghim **Mũi tiêm ưu tiên theo tuổi** với nút **`Đã tiêm hôm nay`** 1 chạm, thước màu Huyết áp/Đường huyết, lọc 4 nhóm Giỏ đồ đi sinh và form Sổ khám 1 chạm.

- **Chuẩn tăng trưởng Bộ Y tế Việt Nam (`QĐ 3777/QĐ-BYT`) & WHO LMS 0 – 10 tuổi trực quan:**
  - Hợp nhất bộ tham số **WHO 2006 (0–60 tháng)** + **WHO Reference 2007 (5–10 tuổi)** trong `thaiky_data.json`: `weight*` (**121 mốc `0–120` tháng**), `height*` (`0–24` tháng đo nằm), `heightStanding*` (`24–120` tháng đo đứng chênh `0.7 cm` ở mốc `24t`), `wfl*` (`45–110 cm`), `wfh*` (`65–120 cm`) và `bmi*` (`5–10 tuổi`).
  - **Thẻ 3 ngưỡng `-2 SD | TB chuẩn | +2 SD` (`WhoThreeZoneBandStrip`):** Chạm mắt 1 giây biết ngay bé đang ở vùng Nhẹ cân/Thấp còi, Bình thường hay Vượt `+2 SD` kèm thanh kim Z-score ngay ở *Hôm nay*, *Theo dõi* và khung nhập *Đo bé*.
  - **Bảng chuẩn WHO `0 – 10 tuổi` mở 1 chạm (`WhoReferenceTableSheet`):** Đầy đủ **41 mốc** (*Sơ sinh → 24 tháng → 2,5–10 tuổi*), chuyển *Bé trai* / *Bé gái*, lọc nhóm tuổi, tự đánh dấu dòng tuổi hiện tại của bé.
  - **Hình minh họa tự vẽ bằng Compose Canvas (`PostureAndProportionIllustrations`):** Minh họa trực quan tư thế *Đo nằm (< 2 tuổi)* vs *Đo đứng (≥ 2 tuổi)* và quy tắc *Nặng > +2 SD kèm cao vượt → To cao cân đối, không coi là béo phì*.
  - Chọn nhanh 2 chế độ **Bộ Y tế VN (`VIETNAM_MOH`)** và **WHO Quốc tế (`WHO_PERCENTILE`)** trong tab *Tăng trưởng & Cân mẹ* (`LocalTrackerStore`), kết hợp **Cân nặng/Chiều dài (`< 2t`)**, **Cân nặng/Chiều cao (`2–5t`)** và **BMI theo tuổi (`5–10t`)**.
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
│   ├── assets/thaiky_data.json              # Dữ liệu thai kỳ, thực phẩm, WHO LMS 0–10 tuổi, WFL/WFH/BMI, sơ sinh
│   ├── res/font/                            # Bộ font tĩnh Google Fonts Nunito (5 trọng số)
│   ├── java/vn/personal/thaikyba/
│   │   ├── MainActivity.kt                  # Menu 3 gạch adaptive (Modal/Permanent Drawer) & Update Dialog
│   │   ├── data/
│   │   │   ├── Models.kt                    # Data models, WhoLmsPoint, WhoReferenceRow & BabyGrowthAssessment
│   │   │   ├── PregnancyCalculator.kt       # Tuổi thực theo ngày, WHO LMS 0–10 tuổi, VN MOH, Bảng 41 mốc, YouTube
│   │   │   ├── FirebaseSyncRepository.kt    # Đồng bộ Firestore (hỗ trợ Web/Android avatar, note, video)
│   │   │   ├── LocalTrackerStore.kt         # Bộ nhớ đệm cục bộ, 2 avatar chế độ & chuẩn tăng trưởng
│   │   │   └── GitHubUpdateChecker.kt       # Kiểm tra phát hành mới 2 tầng (REST API + Web Redirect)
│   │   └── ui/
│   │       ├── ThaiKyViewModel.kt           # StateFlow, Live Timer, Undo, Auto-update & Growth timeline
│   │       ├── theme/Theme.kt               # HelloBabyTheme, Nunito FontFamily, ScreenWidthTier & Backdrop
│   │       └── screens/
│   │           ├── TodayScreen.kt           # Hôm nay: Avatar lớn, dải -2SD..+2SD, nút Bảng WHO & Timer
│   │           ├── TrackingHubScreen.kt     # Theo dõi: Dải 3 vùng, hình minh họa, biểu đồ, vắc-xin & huyết áp
│   │           ├── GrowthVisualComponents.kt # Dải -2SD|TB|+2SD, Bảng WHO 0–10 tuổi & hình minh họa Canvas
│   │           ├── KnowledgeHubScreen.kt    # Cẩm nang đa cột: E.A.S.Y 24h, Timeline, Thực phẩm & 42 tuần
│   │           ├── KnowledgeVisualComponents.kt # Vòng tròn E.A.S.Y, Thước sốt, Timeline & Dân gian vs Y khoa
│   │           ├── GalleryComponents.kt     # Album Samsung Gallery vuốt liên tục & Video Player
│   │           ├── FamilyHubScreen.kt       # Kỷ niệm & Tài nguyên gia đình
│   │           ├── FinanceVisitsScreen.kt   # Sổ khám bệnh (VNĐ) & Chi tiêu hợp nhất
│   │           ├── SettingsScreen.kt        # Cài đặt tách riêng: Tác giả, 2 Avatar, Khóa Y tế & Đồng bộ
│   │           └── QuickLogBottomSheet.kt   # Bottom Sheet nhập liệu + xem trước dải -2SD|TB|+2SD trực tiếp
└── test/java/vn/personal/thaikyba/
    └── ThaiKyCoreTest.kt                    # 23 JUnit tests (WHO 0–10t LMS, Vaccine priority, QuickCare...)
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
