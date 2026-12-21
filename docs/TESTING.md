# Báo cáo tương thích và kiểm thử 1.1.0

## Môi trường

Đã mở Minecraft 1.6.4 bằng lệnh Java gọi trực tiếp KnotClient. Bản phát hành BTW CE 3.1.1, Fabric Loader 0.18.4, Java 17, LWJGL 2, Linux x86-64, X11, Mesa llvmpipe và OpenAL Soft. Dùng gameDir và bản sao thế giới Survival riêng. Tắt truy cập HTTP/HTTPS trong JVM thử nghiệm. Các thao tác thử trong game dùng addon kiểm tra tạm, sự kiện chuột và bàn phím của cửa sổ thử. Gói phát hành không chứa addon kiểm tra tạm hay thế giới.

JAR thử nghiệm có SHA-256 `b70c1f27ed047aa731bf005d100d470b30687b02766b895f7e905979b491d022`. Xem [kết quả đã lọc](runtime-checks.txt) và [tài nguyên phát triển](RESOURCES.md).

## Kiểm tra bằng Gradle

Đã biên dịch Java release 17, chạy regressionChecks và remap sang intermediary. Bộ thử trong src/test kiểm tra khôi phục cấu hình cũ, giá trị sai, phím, tên Unicode, giữ thuộc tính lạ, sao lưu và đọc lại. Bao gồm PNG Wide/Slim, alpha, lỗi CRC, sai kích thước, trùng tên, trùng nội dung và đường dẫn không hợp lệ. Có thử ghi chú UTF-8, xuống dòng, vùng chọn, giới hạn con trỏ, khôi phục tệp lỗi và tách hai thế giới với kho chung. Bộ thử cũ tiếp tục kiểm tra lightmap, cấu hình, danh mục âm thanh, cache và SHA-1.

## Thử trực tiếp trong game

| Hạng mục | Kết quả quan sát |
| --- | --- |
| Nâng cấp | Mở bản thử với cấu hình 1.0.1. Giữ brightness 92%, Auto Jump bật, các khóa audio, tạo bản sao và thêm giá trị mới. |
| Skin Manager | Nhập qua hàm xử lý PNG ngay trong game, thử ảnh Wide và Slim 64×64, tài nguyên CE, áp dụng, bỏ lựa chọn, khởi động lại offline. Quan sát góc thứ nhất, góc thứ ba, kho đồ, giáp ngực và vật phẩm cầm tay. Đã sửa lỗi tỉ lệ lớp áo khi mở preview trước khi chơi. Đã kiểm tra thêm chuyển PNG 64×32 sang Wide qua ImageBufferDownload của CE. |
| BTW Notes | Phím N mở giao diện. Thử tạo, đổi tên, tự lưu trước khi đóng, Ctrl+A/C/X/V, tiêu đề và nội dung tiếng Việt, xuống dòng, chèn tọa độ, đổi Global/World, xác nhận và hủy xóa. Lỗi nhả Ctrl trong cùng khung hình với thao tác dán đã được sửa và kiểm tra lại. |
| Zoom | Giữ và nhả C, xác nhận mức FOV qua renderer, điều chỉnh bằng cuộn và kiểm tra slot không đổi. Thử hệ số 6×, độ nhạy, làm mượt và trả FOV khi vào GUI hoặc cửa sổ mất tiêu điểm. |
| HUD và F3 | Kiểm tra FPS và XYZ độc lập, F1, F3, tránh hiện HUD trùng, vị trí góc, nền, tỉ lệ, độ chính xác và GUI scale. Thu cửa sổ từ 960×540 xuống 700×490 bằng trình quản lý cửa sổ X11. Kiểm tra lại giao diện skin và ghi chú sau khi thu nhỏ. |
| Controls | Phát hiện trùng phím Ctrl với Alternative Use, trùng giữa hai phím addon, bỏ gán, đặt lại, nhập trong GUI. Thử Hold và Toggle cho cả Sprint và Sneak. Mở GUI hủy trạng thái Sneak. |
| Âm thanh | 38 kiểm tra qua client, gồm 26 nguồn OpenAL đang phát với âm lượng, cao độ và vị trí mong đợi. 354/354 legacy, 34/34 tài nguyên riêng của CE, tải mới 0 tệp. Kiểm tra tắt, bật, reload, refresh, tiếng dân làng từ máy chủ tích hợp và thoát thế giới. |
| Hồi quy | 30 kiểm tra cho cấu hình, Auto Jump, trạng thái occlusion, dựng kính/nước, dọn display list, tọa độ âm và hướng trong F3, ánh sáng giờ 6000 và 18000, giữ nguyên ô tối. |

![HUD độc lập](hud.png)

![Better F3](f3.png)

![Kiểm tra ghi chú và tọa độ](notes.png)

## Thời gian khung hình

Dùng cùng phép đo 100 frame làm nóng rồi thu 200 frame mỗi lượt trên cùng thế giới. Phép thử đổi FPS Optimization, đơn vị mili giây.

| Lượt | FPS Optimization | Trung vị | P95 |
| --- | --- | ---: | ---: |
| 1 | ON | 43,03 | 61,22 |
| 2 | OFF | 57,45 | 78,78 |
| 3 | OFF | 72,18 | 92,22 |
| 4 | ON | 79,75 | 110,74 |

Dựng hình bằng CPU và có các bài thử khác cùng chạy. Số đo dao động, chưa đủ để kết luận mức tăng hoặc giảm FPS trên máy thật.

## Giới hạn đã biết

- Chưa chạy trực tiếp trên Windows 11, Pentium G4560, RX 550, màn hình fullscreen, máy chủ nhiều người hoặc mọi tổ hợp addon. Cần Java desktop với AWT để mở hộp chọn tệp. Việc nhập PNG và hiển thị đã được thử trong game. Hộp thoại chọn tệp và mở Explorer trên Windows chưa được kiểm tra trực tiếp. Khi cần, dùng thư mục skins và Refresh Skin List.
- CE có thể tiếp tục thử tải profile gốc và ghi cảnh báo skins.minecraft.net khi mất mạng. Skin cục bộ vẫn hoạt động. Bản thử không thay đổi đăng nhập hoặc gửi skin. Các hiệu ứng Ears mở rộng ngoài lớp quần áo tiêu chuẩn không áp dụng cho skin cục bộ.
- Đã hiển thị và lưu được các cụm tiếng Việt thử nghiệm, gồm “Mỏ sắt” và “Đường về nhà”. Chưa kiểm tra UniKey/EVKey hay mọi tổ hợp Unicode. Minecraft 1.6.4 phụ thuộc bộ glyph của game và resource pack. Không dùng ký tự § trong nội dung để tránh mã định dạng.
- Chưa xác minh toàn bộ trạng thái đói, chấn thương, sprint và mọi điều kiện môi trường thực tế. Cơ chế kiểm tra quyền chạy vẫn do CE xử lý. Các pack hoặc mod khác có thể đặt HUD ở cùng góc. Có thể chuyển góc hoặc giảm tỉ lệ.
- Cache âm thanh đã có sẵn ở lần thử 1.1.0. Việc tải mới toàn bộ, sửa tệp thiếu và tệp hỏng đã được thử trên [1.0.1](TESTING-1.0.1.md). Kiểm tra mã nguồn xác nhận giữ lại cơ chế này.
- Log thử có cảnh báo profile, Realms, ảnh biểu tượng môi trường và mức Java của Mixin cũ. Quá trình vào game và chạy bài thử vẫn hoàn thành. Mọi phép đo liên quan đến âm thanh dùng đầu ra số OpenAL.
