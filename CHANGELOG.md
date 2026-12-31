# Changelog — Hello Baby Android

## [3.2.0] - 2026-12-31 (versionCode: 21)
### Tách Cài đặt 3 Tab & Diệt tận gốc Giật Lag Avatar / Cuộn Vuốt
- **Tách Cài đặt thành 3 tab rõ ràng (`SettingsScreen.kt`, `ThaiKyViewModel.kt`, `MainActivity.kt`):**
  - Tab **Hồ sơ**: *Ảnh đại diện 2 chế độ*, *Hồ sơ Mẹ bầu*, *Hồ sơ Em bé* và *Thông tin Y tế & CCCD*.
  - Tab **Giao diện**: *Chế độ & Giao diện*, *Ảnh WebP & Đệm* và thẻ *Hello Baby* (phiên bản, cập nhật, *Miễn trừ Y khoa*).
  - Tab **Tài khoản**: *Đăng nhập*, *Đồng bộ Vợ – Chồng* và *Xóa tài khoản & toàn bộ dữ liệu*; nút Cloud trên thanh tiêu đề trỏ thẳng về Tab 2 (*Tài khoản*).
- **Tối ưu hiệu năng mức cao nhất cho Avatar & `HorizontalPager` (`GalleryImageCache.kt`, `Theme.kt`, `SettingsScreen.kt`, `AuthAndSyncPane.kt`, `TodayScreen.kt`):**
  - Chấm dứt hoàn toàn việc giải mã Base64 & Bitmap Avatar đồng bộ trên Main/UI Thread: tách riêng **`avatarMemoryCache` (`8 MB` RAM)** trong `GalleryImageCache`, giải mã downsample theo `targetPx` (`256 px` cho thẻ Avatar, `512 px` cho popup phóng to) trên luồng nền (`Dispatchers.Default`), gộp request trùng (`CompletableDeferred`) và nạp trước cả 2 Avatar ngay khi khởi động (`prefetchAvatars`).
  - Loại bỏ lồng thẻ `Box` + `Surface` trong suốt gây overdraw ở khung Avatar, bỏ `animateContentSize()` trong các card `LazyColumn`, gắn `key` ổn định cho từng item, `remember` cho `luminousHeroBrush()` / `rainbowAvatarRingBrush()`, và bật `beyondViewportPageCount = 1` kèm `snapshotFlow { settledPage }` để vuốt ngang giữa 3 tab mượt tuyệt đối.

## [3.1.0] - 2026-12-31 (versionCode: 20)
### Gỡ bỏ Google Drive, Xây dựng Bộ đệm Thư viện 2 tầng Bất đồng bộ & Diệt tận gốc Lag cuộn ảnh
- **Khắc phục triệt để nguyên nhân gây lag khi cuộn Kỷ niệm (`GalleryImageCache.kt`, `GalleryComponents.kt`, `Theme.kt`):**
  - Chấm dứt việc gọi `BitmapFactory.decodeByteArray` full-size (`1440 px`, ~8.3 MB/ảnh) đồng bộ trên Main/UI Thread khi cuộn lưới và chấm dứt gọi `.hashCode()` quét chuỗi Base64 250 KB trên UI Thread.
  - Xây dựng bộ đệm 2 tầng **`GalleryImageCache`**: RAM Thumbnail `LruCache 32 MB` (`320 px`, giữ ~100 ảnh lưới tức thì `0ms`), RAM Full-res `LruCache 36 MB` cho trình xem toàn màn hình, và **Disk Thumbnail Cache (`40 MB` LRU tại `filesDir/gallery_thumb_cache/`)** nén sẵn thumbnail WebP ~12–18 KB.
  - Mọi giải mã chuyển sang luồng nền (`Dispatchers.IO / Default`), gộp yêu cầu trùng bằng `CompletableDeferred`, tự nạp trước 36 ảnh lưới đầu (`prefetchThumbs`) và ảnh kế bên khi vuốt (`prefetchAdjacentFull`).
- **Tinh giản bỏ Google Drive, giữ trọn chuẩn Google Play (`SettingsScreen.kt`, `ThaiKyViewModel.kt`, `Models.kt`, `build.gradle.kts`):**
  - Gỡ bỏ `GoogleDriveAppDataClient`, `DrivePhotoDiskCache` và `play-services-auth` để ứng dụng gọn nhẹ, chỉ dùng **Firestore WebP 90% (`≤ 300 KB`)** + sao lưu cục bộ/đám mây.
  - Bổ sung dòng **Bộ nhớ đệm thư viện ảnh** (hiển thị số thumbnail & dung lượng trên máy + nút *Làm mới*) trong *Cài đặt*; giữ nguyên **Xóa tài khoản & toàn bộ dữ liệu** (`XOA`) và **Tuyên bố miễn trừ Y khoa & Quyền riêng tư**.
- Kiểm thử mở rộng `ThaiKyCoreTest` đạt **26/26 JUnit tests** (gồm test `GalleryThumbDiskCache` & khóa O(1) `fastPhotoKey`).

## [3.0.0] - 2026-12-31 (versionCode: 19)
### Google Drive (appDataFolder) + Disk Cache, Xóa tài khoản & Miễn trừ Y khoa chuẩn Google Play
- **Tích hợp Google Drive `drive.appdata` + Disk Cache (`GoogleDriveAppDataClient.kt`, `DrivePhotoDiskCache.kt`, `SettingsScreen.kt`, `GalleryComponents.kt`):**
  - Bổ sung công tắc tùy chọn bật/tắt **Google Drive (appDataFolder)** trong *Cài đặt*; khi bật, app dùng `AuthorizationClient` xin quyền `drive.appdata` (*Non-sensitive*), đẩy thêm bản WebP nét cao (`2048 px`, `quality = 92%`) vào vùng ẩn Drive, đồng bộ ảnh cũ còn thiếu và xóa đồng bộ khi xóa ảnh.
  - Bổ sung **`DrivePhotoDiskCache`** (`150 MB` LRU trên đĩa) giúp trình xem toàn màn hình nâng cấp sang ảnh nét Drive tức thì và xem được khi ngoại tuyến.
  - Luôn giữ nguyên bản **Firestore WebP (`≤ 300 KB`)** làm lớp mặc định/dự phòng để đảm bảo tương thích offline, đăng nhập Email và tài khoản chưa bật Drive.
- **Chuẩn kiểm duyệt Google Play (`SettingsScreen.kt`, `AuthAndSyncPane.kt`, `FirebaseSyncRepository.kt`, `ThaiKyViewModel.kt`):**
  - Bổ sung chức năng **Xóa vĩnh viễn tài khoản & toàn bộ dữ liệu** (xác nhận 2 bước nhập chữ `XOA`), tự động xóa sạch toàn bộ 14 subcollections Firestore của tài khoản, xóa dữ liệu `drive.appdata`, dọn bộ nhớ đệm/sao lưu trên máy và xóa tài khoản Firebase Auth.
  - Bổ sung thẻ **Tuyên bố miễn trừ Y khoa & Quyền riêng tư** ngay trong *Cài đặt* kèm hộp thoại chi tiết.
- Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **26/26 JUnit tests**.

## [2.9.0] - 2026-12-31 (versionCode: 18)
### Tự động chuẩn hóa ảnh WebP 90% (≤ 300 KB), Sửa xoay EXIF & Sao lưu an toàn
- **Chuẩn nén WebP chất lượng cao & Tự sửa xoay EXIF (`ImageWebpOptimizer.kt`, `ThaiKyViewModel.kt`):**
  - Toàn bộ ảnh Album tải mới được tự đọc xoay đúng chiều **EXIF Orientation**, thu cạnh dài tối đa `1440 px` và nén sang **WebP (`quality = 90`, `≤ 220 KB` nhị phân / `≤ 300 KB` lưu Firestore)** giúp nét chữ đơn thuốc & ảnh siêu âm vượt trội bản JPEG cũ.
  - Ảnh đại diện 2 chế độ (Mẹ & Bé) được nâng kích thước lên `400 × 400 px` chuẩn **WebP `90%` (`≤ 80 KB`)**.
- **Tự động chuyển đổi ảnh cũ kèm Sao lưu 2 tầng chống hỏng (`ImageBackupStore.kt`, `FirebaseSyncRepository.kt`, `SettingsScreen.kt`):**
  - Tự động phát hiện ảnh JPEG/PNG cũ ở hồ sơ cục bộ và trên Firestore (`users/{uid}/photos` + `settings/profile`), **sao lưu bản gốc trước khi ghi đè** cả trong bộ nhớ riêng tư ứng dụng (`filesDir/image_backups/`) lẫn Firestore (`photo_backups` & `settings/avatar_backup`), đồng thời kiểm tra giải mã WebP thành công mới thay thế.
  - Bổ sung mục **Ảnh WebP & Sao lưu an toàn** trong *Cài đặt* để theo dõi dung lượng tiết kiệm, khôi phục ảnh gốc 1 chạm khi cần hoặc dọn bản sao lưu cũ.
- **Tăng tốc hiển thị Album (`Theme.kt`, `GalleryComponents.kt`):**
  - Bổ sung bộ nhớ đệm **`LruCache` 24 MB** cho `decodeDataUrlBitmap`, đồng bộ `remember(photo.id, photo.imageDataUrl)` và hiển thị định dạng + dung lượng ảnh trong hộp thoại *Chi tiết kỷ niệm*.
- Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **25/25 JUnit tests**.

## [2.8.0] - 2026-12-29 (versionCode: 17)
### Tinh gọn toàn diện, bỏ mô tả trùng lặp & giữ trọn phần trực quan
- **Trang chủ (`TodayScreen.kt`, `GrowthVisualComponents.kt`):**
  - Bỏ trùng lặp trạng thái WHO trên `WhoThreeZoneBandStrip` trong thẻ hero (`showStatusLabel = false`), bỏ chữ phụ `"Ngưỡng thấp / Đang ở vùng này / Ngưỡng cao"` trong 3 ô `WhoZoneCell`, và rút gọn dải chiều dài thành 1 dòng ngắn (`Dài chuẩn` / `Cao chuẩn`).
  - Thay nhãn lặp `"Ghi chỉ số"` trên 2 ô Huyết áp & Đường huyết chế độ Thai kỳ bằng ngưỡng chuẩn nhanh (`Chuẩn < 120/80`, `Đói < 5.1 mmol/L`).
- **Menu 3 gạch, Đăng nhập & Cài đặt (`MainActivity.kt`, `AuthAndSyncPane.kt`, `SettingsScreen.kt`):**
  - Bỏ 6 dòng phụ đề thừa dưới các mục điều hướng trong Menu 3 gạch giúp menu gọn thoáng hơn.
  - Gỡ thẻ kỹ thuật `SHA-1 Firebase` khỏi màn hình Đăng nhập; bỏ chú thích dư dưới *Ảnh đại diện 2 chế độ* và rút gọn mô tả *Material You*.
- **Theo dõi, Sổ khám & Kỷ niệm (`TrackingHubScreen.kt`, `FinanceVisitsScreen.kt`, `GalleryComponents.kt`):**
  - Bỏ đoạn văn dài trong thẻ *Chuẩn (0–10t)*, bỏ lặp `weightRefSummary` / `lengthRefSummary` ở từng thẻ lịch sử đo tăng trưởng, thu gọn 2 ảnh hướng dẫn Huyết áp / Đường huyết thành 2 nút chip gọn gàng, và gộp thanh tiến độ tiêm chủng vào thẻ *Mũi ưu tiên* (không lặp lại mũi đang ghim trong tab *Kế tiếp*).
  - Sửa chữ sót `"Nhấn + Thêm và dán link YouTube."` thành `"Nhấn + để thêm video."` và bỏ các câu hướng dẫn thừa ở trạng thái trống của Sổ khám & Chi tiêu.

## [2.7.0] - 2026-12-29 (versionCode: 16)
### Tinh giản toàn diện cho mẹ bận, Avatar nảy phóng to & Cẩm nang Infographic
- **Tùy chọn ẩn/hiện Ghi nhanh Bú / Tã / Giấc ngủ trong Cài đặt (`SettingsScreen.kt`, `TodayScreen.kt`, `QuickLogBottomSheet.kt`):**
  - Mặc định ẩn mục *Ghi nhanh* (*Bú bình, Bú mẹ, Thay tã, Giấc ngủ*), thanh hẹn giờ sống và dòng nhắc *"Chưa ghi cữ bú"* khỏi Trang chủ; ô thống kê đầu tiên đổi sang **Huyết áp / Đường** theo dõi sức khỏe mẹ; nút `+` lọc gọn còn 6 mục cốt lõi (`3×2`).
  - Bổ sung công tắc **`Ghi nhanh Bú / Tã / Giấc ngủ`** trong *Cài đặt → Chế độ & Giao diện* (`KEY_SHOW_QUICK_CARE_LOG`).
- **Vùng Avatar lớn hơn & Hiệu ứng nảy phóng to (`TodayScreen.kt`):**
  - Tăng cỡ Avatar Trang chủ (`82dp` / `92dp` / `102dp` tablet), chạm trực tiếp vào ảnh để bật hộp thoại **Spring bounce** phóng to `210dp` kèm nút `Đổi ảnh` / `Đóng`.
- **Cẩm nang đồ họa hóa thành Infographic (`KnowledgeVisualComponents.kt`, `KnowledgeHubScreen.kt`):**
  - Ghim & mở sẵn **Mốc hiện tại của bé** kèm **Vòng tròn nhịp sinh hoạt 24h E.A.S.Y** + lưới kỹ năng `2×2`; bệnh **Sốt** có **Thước nhiệt kế 3 vùng màu** (`<37.5` · `37.5–38.4` · `≥38.5°C`), các bước xử lý dạng **Timeline `1 → 2 → 3`** và bảng tách đôi **Nhận biết vs Tuyệt đối tránh**; *42 tuần* có **Thanh 3 Tam cá nguyệt**; *Dinh dưỡng* có **thanh phân bố 3 màu**; *Kiêng kỵ* chuyển thành **thẻ so sánh 2 cột Dân gian vs Y khoa**.
- **Theo dõi & Sổ khám 1 chạm (`TrackingHubScreen.kt`, `FinanceVisitsScreen.kt`, `PregnancyCalculator.kt`):**
  - Ghim thẻ **Mũi tiêm ưu tiên theo tuổi bé** kèm nút **`✓ Đã tiêm hôm nay`** 1 chạm (`pickPriorityVaccines`), thước màu **Huyết áp + xu hướng mini + dải ngưỡng Đường huyết** hiện trực tiếp, lọc **4 nhóm Giỏ đồ đi sinh** (`Giấy tờ · Cho Mẹ · Cho Bé · Khác`).
  - Rút gọn form **Thêm phiếu khám** còn 2 ô cốt lõi + chip lý do/mệnh giá nhanh (`200k / 500k / 1tr / 1.5tr`) và thanh tỷ lệ đồ họa **Khám bệnh vs Mua sắm**.
- Mở rộng `ThaiKyCoreTest` lên **23/23 JUnit tests**.

## [2.6.0] - 2026-12-26 (versionCode: 15)
### Mở rộng chuẩn WHO 0 – 10 tuổi, Thẻ 3 ngưỡng (-2SD | TB | +2SD) & Hình minh họa trực quan
- **Mở rộng dữ liệu chuẩn WHO chính thức đến `10 tuổi` (`0–120 tháng`, `thaiky_data.json`):**
  - Hợp nhất bộ LMS **WHO Child Growth Standards (0–60 tháng)** và **WHO Reference 2007 (5–10 tuổi)**: `weightBoysLms`/`weightGirlsLms` (**121 mốc** `0–120` tháng), `heightBoysLms`/`heightGirlsLms` (**25 mốc `0–24` tháng đo nằm**), `heightStandingBoysLms`/`heightStandingGirlsLms` (**97 mốc `24–120` tháng đo đứng**, phân biệt rõ chênh lệch `0.7 cm` tại mốc `24 tháng`).
  - Hỗ trợ đánh giá tỷ lệ cơ thể theo từng độ tuổi: **CN/Dài** (`< 2 tuổi`, `wfl*`), **CN/Cao** (`2–5 tuổi`, `wfh*` `65–120 cm`) và **BMI theo tuổi** (`5–10 tuổi`, `bmi*` với ngưỡng thừa cân `> +1 SD`, béo phì `> +2 SD` chuẩn WHO/Bộ Y tế).
- **Thiết kế trực quan, ít thao tác (`GrowthVisualComponents.kt`, `TodayScreen.kt`, `TrackingHubScreen.kt`, `QuickLogBottomSheet.kt`):**
  - **Thẻ 3 ngưỡng `-2 SD | TB chuẩn | +2 SD` (`WhoThreeZoneBandStrip`):** Tô nổi vùng đang đứng + thanh kim Z-score ngay tại màn hình *Hôm nay*, *Theo dõi* và khung nhập *Đo bé*.
  - **Bảng chuẩn WHO `0 – 10 tuổi` mở 1 chạm (`WhoReferenceTableSheet`):** Đầy đủ **41 mốc** (*Sơ sinh → 24 tháng → 2,5–10 tuổi*), chuyển *Bé trai* / *Bé gái*, lọc nhóm tuổi, tự đánh dấu dòng tuổi hiện tại của bé và giải thích ngắn khi chạm.
  - **Hình minh họa tự vẽ (`PostureAndProportionIllustrations`):** Minh họa trực quan tư thế *Đo nằm (< 2 tuổi)* vs *Đo đứng (≥ 2 tuổi)* và quy tắc *Nặng > +2 SD kèm cao vượt → To cao cân đối, không coi là béo phì*.
- Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **21/21 JUnit tests** đối chiếu chính xác từng mốc chuẩn (Sơ sinh, 10 tháng, 24 tháng, 4 tuổi, 8 tuổi, 10 tuổi).

## [2.5.0] - 2026-12-26 (versionCode: 14)
### Chuẩn tăng trưởng Bộ Y tế Việt Nam (QĐ 3777/QĐ-BYT) & Nâng cấp WHO LMS Chính xác
- **Bổ sung bộ tham số WHO Child Growth Standards chính thức (`L, M, S`) từ CDC/WHO (`thaiky_data.json`):**
  - Đầy đủ **25 mốc (0–24 tháng)** cho *Cân nặng/Tuổi* & *Chiều dài/Tuổi* và **131 mốc (45.0–110.0 cm bước 0.5 cm)** cho *Cân nặng/Chiều dài* (`wflBoysLms`, `wflGirlsLms`), chuẩn hóa lại các ngưỡng SD.
  - Tính **tuổi thực chính xác theo ngày** (`computeExactAgeMonths`, nội suy tuyến tính `L, M, S`) thay cho làm tròn `.roundToInt()` vốn gây lệch giai đoạn sơ sinh.
- **Tích hợp 2 chế độ chuẩn đánh giá (`GrowthStandardMode`, chọn 1 chạm trong *Theo dõi* & lưu vào `LocalTrackerStore`):**
  - **Bộ Y tế VN (`VIETNAM_MOH` — mặc định):** Phân loại theo thang Z-score SD chuẩn Bộ Y tế / Viện Dinh dưỡng Quốc gia (*Sổ Mẹ & Bé*, QĐ 3777/QĐ-BYT): tách rõ *Nhẹ cân vừa Độ I (`-3..-2 SD`)*, *Nhẹ cân nặng Độ II (`< -3 SD`)*, *Đạt chuẩn Bộ Y tế (`-2..+2 SD`)*, *Thấp còi*, *Gầy còm / Thừa cân / Béo phì* theo **Cân nặng/Chiều dài** và ghi nhận mốc sinh học VN (*sụt cân sinh lý 7–14 ngày, tăng ≥ 2x lúc 5–6 tháng, ≥ 3x lúc 12 tháng*).
  - **WHO Quốc tế (`WHO_PERCENTILE`):** Tính bách phân vị chính xác bằng phân phối chuẩn $\Phi(Z)$ (`P1–P99`).
- **Sửa lỗi đồng bộ & nâng cấp biểu đồ (`BabyGrowthCanvasCurve`, `QuickLogBottomSheet`, `ThaiKyViewModel`):**
  - Tự tính lại `ageMonths` và `exactAgeMonths` khi đổi ngày sinh / giới tính bé; không để mất cân nặng lúc chào đời khi cân bé trong 15 ngày đầu; cảnh báo rõ nếu chưa nhập ngày sinh bé.
  - Vẽ nền **vùng xanh an toàn `-2 SD .. +2 SD`** & **đường trung vị `0 SD`** trên biểu đồ cân nặng; hiển thị xem trước chỉ số Z-score/chuẩn ngay trong `QuickLogBottomSheet`.
  - Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **20/20 JUnit tests**.

## [2.4.2] - 2026-12-26 (versionCode: 13)
### Tinh gọn mục Tác giả & Tự kiểm tra cập nhật khi mở Cài đặt
- **Thiết kế lại thẻ Tác giả & Thông tin phần mềm (`SettingsScreen.kt`):**
  - Bố cục tinh gọn, chuyên nghiệp: logo & tên phần mềm (**Hello Baby**), **Tác giả** (*Phan Minh Trí*), **Phiên bản** (`v2.4.2`), **Ngày cập nhật** (`26/12/2026` từ `BuildConfig.UPDATE_DATE`) và 1 nút cập nhật duy nhất.
  - Lược bỏ liên kết repo và nút phụ thừa.
- **Tự động kiểm tra cập nhật khi mở Cài đặt (`ThaiKyViewModel.kt`, `GitHubUpdateChecker.kt`):**
  - Khi mở trang *Cài đặt*, app tự kiểm tra âm thầm bản phát hành mới nhất (bỏ qua giới hạn 12 giờ nhưng vẫn tôn trọng phiên bản đã chọn *Bỏ qua*) và tự động bật hộp thoại cập nhật ngay khi có bản mới.

## [2.4.1] - 2026-12-25 (versionCode: 12)
### Khắc phục kiểm tra cập nhật GitHub Releases
- **Bổ sung cơ chế 2 tầng chống lỗi `"vui lòng thử lại sau"` (`GitHubUpdateChecker.kt`):**
  - Tầng 1 gọi GitHub REST API (`/releases/latest`) với timeout nâng lên **`12s`**, tắt cache cũ.
  - Tầng 2 tự động chuyển sang **Web Redirect `github.com/yeusaigon/HellobabyAPK/releases/latest`** + `expanded_assets/<tag>` khi API gặp HTTP `403`/`429` (giới hạn 60 lượt/giờ trên IP mạng di động CGNAT) hoặc lỗi mạng tạm thời — **không phụ thuộc quota API**.
  - Hiển thị rõ nguyên nhân lỗi thay vì thông báo chung chung; bỏ chặn sớm `isNetworkAvailable` dễ báo nhầm trên VPN/Private DNS.
- **Thêm nút `"Mở GitHub"`** trực tiếp cạnh nút *Kiểm tra cập nhật* trong `SettingsScreen.kt` để mở trang Releases trong 1 chạm.
- Mở rộng bộ kiểm thử `ThaiKyCoreTest` lên **19/19 JUnit tests**.

## [2.4.0] - 2026-12-25 (versionCode: 11)
### Màn hình khởi động, Sổ khám Nuôi con & Tinh giản giao diện
- **Màn hình khởi động mang dấu ấn Hello Baby (kiểu Facebook Launch Screen):**
  - Tích hợp `androidx.core:core-splashscreen:1.0.1` với icon `splash_logo_icon.png` vừa vùng an toàn Android 12+ và nền khớp chế độ Sáng/Tối (`#FFF9FB` / `#14111D`).
  - Bổ sung `HelloBabySplashOverlay` chuyển cảnh lò xo mượt mà (~1s) chỉ chạy 1 lần khi mở ứng dụng.
- **Tái cấu trúc menu điều hướng 6 mục rõ ràng & khoa học:**
  - **Sổ khám & Chi tiêu (`FinanceVisitsScreen.kt`):** Gộp *Sổ khám bệnh* (đầy đủ ngày, giờ, địa điểm/phòng khám, lý do, bác sĩ, dặn dò & chi phí VNĐ + 10 mốc khám chuẩn khi ở chế độ *Thai kỳ*) và *Chi tiêu* vào chung 1 khu vực riêng có tổng hợp chi phí toàn bộ (**Khám bệnh + Mua sắm**).
  - **Cài đặt & Đồng bộ (`SettingsScreen.kt` + `AuthAndSyncPane.kt`):** Đưa mục *Tài khoản & Đồng bộ Vợ–Chồng* vào tab thứ 2 ngay trong *Cài đặt*; nút trạng thái đám mây ở TopBar mở thẳng vào tab này.
  - **Theo dõi (`TrackingHubScreen.kt`):** Gỡ bỏ hoàn toàn tab **Ăn / Ngủ / Tã** và tách *Sổ khám*, chỉ giữ 3 tab gọn sạch cho mỗi chế độ (*Thai kỳ:* Thai máy, Huyết áp / Đường, Đồ đi sinh · *Nuôi con:* WHO & Cân mẹ, Tiêm chủng, Huyết áp / Đường).
  - **Kỷ niệm (`FamilyHubScreen.kt` + `GalleryComponents.kt`):** Toàn màn hình cho **Album ảnh kiểu Samsung Gallery & Video**; thiết kế lại toàn bộ thanh nút bấm cân đối (*3 pill bằng nhau `Ảnh` / `Album` / `Video` kèm badge số lượng gọn đẹp, nút tròn `+` đồng cỡ `46.dp`, dải lọc danh mục đồng cỡ `36.dp` thẳng hàng nút đổi lưới ảnh*).
- **Loại bỏ mục Nước lợi sữa & chữ thừa trên nút `+`:**
  - Gỡ bỏ hoàn toàn thẻ **Nước lợi sữa** khỏi trang chủ *Nuôi con* (`TodayScreen.kt`).
  - Bỏ chữ `"Thêm"` trong nút nổi tròn `+` (`MainActivity.kt`, `56.dp`), rút gọn nút `+` thành icon-only gọn đẹp trong `GalleryComponents.kt`, `FinanceVisitsScreen.kt` (*Sổ khám & Chi tiêu*) và `TrackingHubScreen.kt` (*Giỏ đồ đi sinh*), đổi `"+ Đo bé"` → `"Đo bé"`.
- **Nâng cấp `VisitNote` & đồng bộ Firestore tương thích ngược:**
  - Mở rộng `VisitNote` với `timeLabel`, `location`, `doctorName`, `costVnd`, `visitIsoDate`, đồng bộ `LocalTrackerStore` và Cloud Firestore `users/{uid}/visits`.
- **Mở video trực tiếp bằng app YouTube / trình duyệt mặc định:**
  - Khi bấm vào bất kỳ video nào ở mục *Album / Video* (`GalleryComponents.kt`) hoặc *Cẩm nang Nhi khoa* (`KnowledgeHubScreen.kt`), app mở thẳng link ra ngoài bằng ứng dụng YouTube hoặc trình duyệt để xem mượt và không bị giới hạn nhúng.
- **Rà soát ổn định & sửa lỗi giao diện:**
  - Sửa lối tắt *Cảnh báo đỏ Mẹ & Bé* ở chế độ *Nuôi con* chuyển đúng tab **Cảnh báo & Kiêng kỵ** (`4`).
  - Sửa phụ đề trùng lặp `"Đường huyết"` → `"Ghi chỉ số"`, sửa số chuyên đề dự phòng `12` → động (`14`).
  - Bọc `key(isPostpartum)` quanh `HorizontalPager` khi đổi giữa 4 tab (*Thai kỳ*) và 5 tab (*Nuôi con*) để tránh lệch chỉ mục trang.
  - Bổ sung `onReceivedError` + timeout an toàn 4 giây cho `InAppVideoPlayerDialog` để không treo vòng xoay tải.
  - Tối ưu `remember` cho `babyAge` và `PathEffect` trong `BabyGrowthCanvasCurve`; xóa 2 file XML icon cũ không dùng (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`).
  - Mở rộng `ThaiKyCoreTest` lên **18/18 JUnit tests**.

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
