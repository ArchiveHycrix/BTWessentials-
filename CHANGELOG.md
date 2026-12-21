# 1.2.0 — The Clarity Update

21/12/2026 · Bản ứng viên cho Minecraft 1.6.4 và BTW CE 3.1.1

- Thêm menu Deluxe, nhân vật 3D trước khi vào thế giới, nút Chọn skin, tìm kiếm Mods và lối tắt đến cấu hình. Giữ trang chọn thế giới, chơi mạng và Options của game.
- Thêm nền động có 11 nhóm hiệu ứng, nền tĩnh và panorama sáu mặt. Có ba mức chất lượng, điều chỉnh từng hiệu ứng, trần FPS riêng và chế độ quay về menu CE.
- Thêm cửa sổ tải từ preLaunch với nền xưởng, năm cỡ biểu tượng và số đếm theo giai đoạn. Tự nhường quyền hiển thị khi đã cài Gaming32 Mod Loading Screen.
- Thêm HUD mục tiêu, phím H, giữ Sneak xem chi tiết, trạng thái lửa trại, lò, gạch, máy, cây trồng, sức khỏe và ô chứa khi có quyền.
- Thêm Carry On với xác minh phía máy chủ, NBT, phím hoàn trả, giới hạn tốc độ, nhật ký theo người chơi và chặn giao dịch không rõ trạng thái. Cho phép rương đơn và bàn chế tạo theo mặc định. Lò nguội cần bật riêng.
- Thêm năm trang Client Enhancements, nhãn tiếng Anh và tiếng Việt, sao lưu `.pre120`, kiểm tra giá trị và bảo toàn khóa cấu hình lạ. Giữ dữ liệu 1.1.0.
- Mở rộng cùng JAR cho máy chủ tùy chọn. Dùng kênh `BTE|Clarity1` hợp giới hạn tên kênh 1.6.4. Giữ ID `archive_essentials`, prefix `Archive.Essentials` và các hệ thống âm thanh, Skin Manager, Notes, Zoom, F3, FPS/XYZ và di chuyển.
- Bổ sung kiểm thử hồi quy ảnh, cấu hình, thử kích thước menu và bằng chứng chạy game. Xem TEST_REPORT.md trước khi dùng trên thế giới chính.

# 1.1.0 — Quality of Life Update

- Thêm Skin Manager với lựa chọn Wide/Slim, xem trước xoay, nhập PNG, 18 mẫu sẵn có trong CE và tùy chọn khôi phục mặc định.
- Thêm BTW Notes, phím N, ghi chú Global/World, tự lưu, phục hồi từ bản sao và chèn XYZ.
- Thêm Zoom giữ C, cuộn thay đổi mức phóng và cài đặt độ nhạy.
- Thêm Better F3, HUD FPS/XYZ độc lập, bốn vị trí và tỉ lệ chữ.
- Thêm Controls, phát hiện phím trùng, Hold/Toggle cho Sprint và Sneak.
- Chia giao diện cài đặt thành chín nhóm. Giữ ID, tự nâng cấp cấu hình và dùng lại cache âm thanh 1.0.1.
- Giữ các tính năng dựng chunk, ánh sáng, thông tin tọa độ, Auto Jump, tối ưu hiệu năng và âm thanh đã có.

# 1.0.1 — Legacy Sound Update

- Khôi phục nhóm tiếng dân làng và các mob theo sự kiện trong Minecraft 1.6.4 cùng BTW CE 3.1.1. Giữ âm bổ sung của BTW và các bản thay thế hợp lệ.
- Bổ sung danh mục SHA-1 và kích thước từ chỉ mục legacy chính thức. Tải nền, kiểm tra tệp, lưu cache theo gameDir và sửa riêng các tệp bị thiếu hoặc sai.
- Thêm trang Audio trong Client Enhancements, hai công tắc mặc định bật, trạng thái, Repair Missing Sounds và Reload Restored Sounds.
- Giữ ID, prefix, đường dẫn cấu hình và các thiết lập cũ. Mã xử lý render, ánh sáng, F3, Auto Jump và tối ưu hiệu năng giữ nguyên từ bản 1.0.0.

# 1.0.0

- Sửa trạng thái hiển thị cũ của section khi renderer đổi vị trí hoặc khi truy vấn occlusion đang tắt.
- Thêm hàng đợi dựng section theo tầm nhìn, khoảng cách và thời gian chờ. Sử dụng luồng render có sẵn của game.
- Thêm thanh chỉnh độ sáng 0–100%, mặc định 20%.
- Khôi phục thông tin vị trí và hướng trong F3 bằng API debug của CE 3.1.1.
- Thêm Auto Jump có xét collision box, chỗ trống phía trên và mặt đáp. Mặc định tắt.
- Thêm tùy chọn giảm tra chunk khi vẽ entity và bỏ quad particle ngoài camera.
- Thêm Client Enhancements, lưu cấu hình theo thư mục game và khôi phục mặc định.
