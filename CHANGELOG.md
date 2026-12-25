# Changelog — Hello Baby Android

## [2.1.0] - 2026-12-25 (versionCode: 8)
### Tối ưu trải nghiệm (Zero-Friction UI cho mẹ bận rộn)
- Bổ sung thao tác ghi nhanh **1 chạm** (*Bú bình*, *Tã ướt*, *Tã bẩn*) ngay trên tab **Hôm nay** kèm thanh **Hoàn tác (Undo)** tức thì.
- Bổ sung **Live Timer** đếm giờ trực tiếp cho *Bú mẹ* và *Giấc ngủ bé*, hỗ trợ bấm Dừng & Lưu nhanh hoặc Hủy bỏ.
- Bổ sung định dạng thời gian tương đối (*Lần gần nhất*, cữ vừa ghi) giúp theo dõi nhịp sinh hoạt bé trực quan hơn.
- Hợp nhất 9 hộp thoại nhập liệu rải rác thành một `QuickLogBottomSheet` dùng chung trên toàn ứng dụng.
- Làm phẳng cấu trúc điều hướng lồng nhau, giảm thao tác chạm thừa ở các màn hình *Theo dõi* và *Tri thức*.
- Ghim **Gợi ý chăm sóc đúng tuổi bé** (theo ngày tuổi) ở đầu mục *Cẩm nang sơ sinh*.

### Tính năng mới & Phát hành
- Bổ sung `GitHubUpdateChecker` tự động kiểm tra bản phát hành mới từ `yeusaigon/HellobabyAPK` (Releases API), tích hợp badge thông báo trên thanh điều hướng dưới và nút kiểm tra thủ công trong mục *Gia đình*.
- Mở rộng bộ unit test `ThaiKyCoreTest` (12 test cases đạt 100% PASS) kiểm tra logic parse GitHub Release JSON, so sánh semantic version, chọn gợi ý sơ sinh theo tuổi và định dạng thời gian tương đối.
- Chuẩn hóa `.gitignore` và `app/google-services.example.json` cho kho mã nguồn công khai trên GitHub.
