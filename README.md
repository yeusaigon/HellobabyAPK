# Hello Baby — Native Android App (`vn.personal.thaikyba`)

Ứng dụng native Android (Kotlin + Jetpack Compose + Material 3) đồng hành cùng mẹ trong suốt **Thai kỳ (42 tuần)** và **Nuôi con sơ sinh (0–24 tháng)**, hỗ trợ đồng bộ thời gian thực qua **Firebase Auth & Cloud Firestore** và kiểm tra cập nhật tự động qua **GitHub Releases**.

> **Tải bản cài đặt APK mới nhất:** Xem mục [Releases](https://github.com/yeusaigon/HellobabyAPK/releases/latest) để tải file `.apk` đã ký sẵn và cài trực tiếp trên thiết bị Android (`minSdk 26` / Android 8.0+).

---

## Tính năng nổi bật (v2.1.0 — Codebase v8)

- **Chuyển đổi liền mạch 2 chế độ:** Chế độ **Thai kỳ** (theo dõi tuần thai, đếm cử động thai, huyết áp, đường huyết, cân nặng mẹ) và chế độ **Nuôi con** (nhật ký cữ sữa, giấc ngủ, tã, biểu đồ chuẩn WHO cân nặng/chiều cao).
- **Trải nghiệm "Zero-Friction" cho mẹ bận rộn:**
  - **1-Tap Quick Log** ngay trên màn hình *Hôm nay* (Bú bình, Tã ướt, Tã bẩn) kèm thanh **Hoàn tác (Undo)** tức thì trong 5 giây.
  - **Live Timer** đếm giờ trực tiếp trên thẻ khi mẹ cho bé **Bú mẹ** hoặc bắt đầu **Giấc ngủ**, chạm 1 lần để dừng và lưu.
  - Hiển thị **thời gian tương đối** (ví dụ: vừa xong, ít phút/giờ trước) và tổng hợp nhanh *Lần gần nhất* ngay trong ngày.
- **Một Sheet Ghi nhanh duy nhất (`QuickLogBottomSheet`):** Hợp nhất 10 loại ghi chú (`Bú bình`, `Bú mẹ`, `Giấc ngủ`, `Thay tã`, `Cân/Cao bé`, `Huyết áp`, `Đường huyết`, `Cân mẹ`, `Bữa ăn`, `Chi tiêu`) vào một Bottom Sheet dùng chung.
- **Kho tri thức & Tìm kiếm tiếng Việt không dấu:**
  - Tự động ghim **Gợi ý đúng tuổi bé** theo các mốc ngày tuổi quan trọng (thể tích dạ dày sơ sinh, chăm sóc rốn, ngủ an toàn, bảo quản sữa mẹ).
  - Bảng thực phẩm Thai kỳ & Ở cữ, mốc khám thai, lịch tiêm chủng và truyện thai giáo tích hợp sẵn offline (`assets/thaiky_data.json`).
- **Đồng bộ Gia đình & Nhật ký đa phương tiện:** Đăng nhập Google (Credential Manager) / Email, đồng bộ dữ liệu hai chiều lên Cloud Firestore, chia sẻ chế độ theo dõi cho người thân, album ảnh và video kỷ niệm.
- **Tự kiểm tra cập nhật từ GitHub Releases:** `GitHubUpdateChecker` kiểm tra định kỳ `releases/latest` (12 giờ/lần hoặc thủ công trong *Gia đình* -> *Kiểm tra cập nhật APK*), hỗ trợ bỏ qua phiên bản và mở trang tải APK trực tiếp.

---

## Cấu trúc mã nguồn chính

```text
app/src/main/
├── assets/thaiky_data.json                  # Dữ liệu thai kỳ, thực phẩm, WHO, cẩm nang sơ sinh
├── java/vn/personal/thaikyba/
│   ├── MainActivity.kt                      # Scaffold Material 3 thích ứng, NavigationBar/Rail & Update Dialog
│   ├── data/
│   │   ├── Models.kt                        # Data models đồng bộ với Firestore & UI state
│   │   ├── ThaiKyDataRepository.kt          # Đọc và parse dữ liệu offline từ assets
│   │   ├── PregnancyCalculator.kt           # Tính tuổi thai, tuổi bé, WHO percentile, tìm kiếm không dấu
│   │   ├── FirebaseSyncRepository.kt        # Đồng bộ Firestore (nhật ký, sức khỏe, gia đình)
│   │   ├── LocalTrackerStore.kt             # Lưu trữ cục bộ & bộ nhớ đệm SharedPreferences
│   │   └── GitHubUpdateChecker.kt           # Kiểm tra bản phát hành mới từ GitHub Releases API
│   └── ui/
│       ├── ThaiKyViewModel.kt               # StateFlow, Live Timer, Undo Snackbar & Update Check
│       ├── theme/Theme.kt                   # Bảng màu Material 3 ấm áp (Sáng / Tối / Hệ thống)
│       └── screens/
│           ├── TodayScreen.kt               # Hôm nay: thẻ tổng quan, 1-tap log, Live Timer
│           ├── TrackingHubScreen.kt         # Theo dõi: Nhật ký bé, Biểu đồ WHO, Khám thai, Sức khỏe mẹ
│           ├── KnowledgeHubScreen.kt        # Tri thức: Sơ sinh theo tuổi, Thực phẩm, Tiêm chủng, Thai giáo
│           ├── FamilyHubScreen.kt           # Gia đình: Tài khoản, Album, Video, Tài chính, Cập nhật APK
│           └── QuickLogBottomSheet.kt       # Bottom Sheet nhập liệu hợp nhất 10 loại
└── test/java/vn/personal/thaikyba/
    └── ThaiKyCoreTest.kt                    # JUnit unit tests (logic tính toán, tìm kiếm, WHO, updater)
```

---

## Cấu hình Firebase & Build từ mã nguồn

Vì lý do bảo mật, file cấu hình Firebase thật (`app/google-services.json`) và keystore phát hành (`*.jks`, `keystore.properties`) **không được đưa lên repository công khai này** (đã cấu hình trong `.gitignore`).

### Các bước tự build:

1. Tạo dự án Firebase trên [Firebase Console](https://console.firebase.google.com/), bật **Authentication** (Google & Email/Password) và **Cloud Firestore**.
2. Thêm ứng dụng Android với package name `vn.personal.thaikyba` và khai báo SHA-1/SHA-256 của keystore bạn sử dụng.
3. Tải `google-services.json` từ Firebase Console và đặt vào `app/google-services.json` (có thể đối chiếu cấu trúc mẫu tại [`app/google-services.example.json`](app/google-services.example.json)).
4. Chạy kiểm thử và build:

```bash
./gradlew testDebugUnitTest
./gradlew lintRelease
./gradlew assembleDebug
```

> **Lưu ý khi phát hành (`assembleRelease`):** File APK ký sẵn chính thức được đính kèm trực tiếp trong mục [GitHub Releases](https://github.com/yeusaigon/HellobabyAPK/releases). Khi build từ mã nguồn nếu chưa cấu hình `_keystore/keystore.properties`, tác vụ release sẽ tạo APK chưa ký; khuyến nghị người dùng cuối tải file `.apk` chính thức ở trang Releases.

---

## Ghi chú dự án

- Ứng dụng kế thừa mô hình dữ liệu Firestore từ phiên bản web trước đây để giữ nguyên tính tương thích dữ liệu gia đình; phiên bản web cũ giữ nguyên hiện trạng và ngừng phát triển tính năng mới để tập trung hoàn toàn cho ứng dụng native Android **Hello Baby**.
