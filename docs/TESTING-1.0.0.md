# Kiểm thử BTW Essentials 1.0.0

## Bản đã kiểm tra

Minecraft 1.6.4, BTW CE 3.1.1 bản phát hành chính thức, Loader 0.18.4, Java 17, Linux x86-64. Client chạy trực tiếp bằng KnotClient ở 960×540, dùng X11, LWJGL 2.9.3 và Mesa llvmpipe. Test dùng thế giới Survival riêng. Các lớp kiểm thử trong game được nạp bằng một addon tạm và không nằm trong JAR phát hành.

## Biên dịch

- Giải nén và đọc cả hai project mẫu và Javadoc. Remap bản Minecraft 1.6.4 chính thức cùng BTW CE 3.1.1 intermediary bằng mappings 1.0.3. Kiểm tra bytecode và mã dịch ngược của các lớp được can thiệp.
- Chạy Gradle Wrapper 8.6 từ bản sao project sạch, với cache dependency của project trống. Wrapper tải Gradle và project tải đủ bảy dependency, kiểm tra checksum, biên dịch với Java release 17, chạy regressionChecks và remap JAR thành công.
- So sánh nội dung từng entry trong JAR build sạch với bản đã nạp trong game. Danh sách entry và nội dung tất cả class/resource trùng nhau.
- Kiểm tra 101 mức sáng, giới hạn tăng mỗi kênh, tính đơn điệu, alpha, điểm đen, điểm trắng, ô tối tùy chỉnh của resource pack và mảng đầu vào. Kiểm tra lưu rồi đọc lại sáu công tắc, brightness, giới hạn 0–100 và reset.

## Kiểm tra trong game

| Hạng mục | Kết quả quan sát |
| --- | --- |
| Nạp addon | Loader nhận archive_essentials 1.0.0. BTW gọi initialize. Bảy client Mixin áp dụng vào đúng lớp của game. |
| Giao diện và cấu hình | Mở Options → Client Enhancements từ menu chính, thấy bảy giá trị mặc định. Bật Auto Jump, thay đổi brightness, thoát bằng Done và khởi động lại. Addon đọc đúng hai giá trị đã lưu. Reset to Defaults từ trong thế giới rồi bấm Done đã ghi lại đủ bảy giá trị mặc định. |
| Thế giới và F3 | Tạo Survival, vào thế giới, đi bộ qua biên chunk, nhảy, quay về menu và nạp lại. F3 hiện XYZ, Block, Chunk và Facing cùng với các mục gốc của BTW. Tại X = −16.25 và Z = −0.5, nhận đúng block X/Z = −17/−1, chunk X/Z = −2/−1 và hướng Bắc khi yaw = 180°. Tắt tùy chọn xóa đúng các dòng addon. Extended debug giữ một dòng Block bổ sung. |
| Auto Jump | Dùng player, world và collision box của client đang chạy. Đúng tín hiệu nhảy khi gặp khối cao một block. Chặn yêu cầu trùng, đường bằng, trần thấp, slab dưới, mặt đi lên của cầu thang, hàng rào và đường chạy nước rút có vực. Kiểm tra sneak, đang bơi, đang cưỡi, đang trên thang, đang bay và input nhảy tay. |
| Kết quả occlusion cũ | Tạo WorldRenderer trong ngữ cảnh OpenGL đang hoạt động, đặt trạng thái đang chờ query, chuyển sang vị trí mới rồi đưa hai kết quả âm liên tiếp qua cùng đường xử lý của addon. Section mới hiển thị ngay, bỏ kết quả cũ, chấp nhận kết quả hợp lệ kế tiếp. Đây là phép kiểm tra trạng thái có kiểm soát. |
| Geometry trong suốt | Trong section trống của thế giới thử nghiệm, dựng display list cho kính, thay bằng nước và kiểm tra riêng pass trong suốt. Xóa nước và dựng lại khiến cả bốn pass chuyển về trống. |
| Ánh sáng trong client | Đọc lại lightmap 16×16 từ OpenGL ở giờ thế giới 6000 và 18000. Mức 0% trùng toàn bộ lightmap gốc của CE. Ô light level 0/0 giữ nguyên ở 0%, 20%, 100%. Ô sáng đuốc có sky light bằng 0 tăng dần ở cả hai thời điểm. |

## Phân tích lỗi render

Trong CE 3.1.1, WorldRenderer.setPosition tái sử dụng renderer và danh sách hiển thị. Nó bỏ geometry của vị trí cũ, đánh dấu section cần dựng lại nhưng vẫn giữ isVisible và trạng thái truy vấn OpenGL đang chờ. RenderGlobal.checkOcclusionQueryResult có thể áp dụng kết quả âm từ vị trí cũ vào vị trí mới. RenderGlobal.renderSortedRenderers còn đọc kết quả đã cache khi phần cứng hỗ trợ occlusion dù vòng tạo query đang bị tắt. Addon xử lý cả hai tình huống. Kết quả GPU đến muộn vẫn được thu hồi theo luồng gốc của game.

Hàng đợi dựng chunk là một vấn đề riêng. Bản gốc gom rồi sắp xếp các mục gần và giới hạn việc chọn mục xa trong từng lượt. Khi bật FPS Optimization, addon chọn section đang chờ theo tầm nhìn và khoảng cách, mỗi tám lượt ưu tiên mục chờ lâu nhất đủ điều kiện. Sau một lần dựng, nó trả quyền cho EntityRenderer để vòng ngoài kiểm tra thời gian còn lại. Không có quét toàn thế giới mới, không tạo luồng GL và không thay đổi thuật toán vẽ glass/water.

## So sánh thời gian khung hình

Đo thời gian giữa hai lần vào vòng lặp game khi đứng yên trong cùng một thế giới. Mỗi lượt có 100 frame làm nóng và 200 frame ghi nhận. Bật/tắt công tắc FPS Optimization, giữ Chunk Rendering Fix và các thiết lập còn lại. Đơn vị là mili giây, số thấp hơn tương ứng với thời gian ngắn hơn.

| Lượt | FPS Optimization | Trung vị | P95 |
| --- | --- | ---: | ---: |
| 1 | ON | 57,84 | 76,78 |
| 2 | OFF | 71,65 | 96,40 |
| 3 | OFF | 83,24 | 108,62 |
| 4 | ON | 87,59 | 100,45 |

Thời gian khung hình biến động theo lượt. Hai lần ON có kết quả khác nhau đáng kể. Phép đo software rendering này chưa chứng minh mức tăng FPS ổn định, và chưa đo được hiệu năng của Pentium G4560 + Radeon RX 550.

## Giới hạn còn lại

- Chưa tái hiện chính cảnh block biến mất trên máy Windows của người dùng. Bản sửa xử lý lỗi trạng thái xác định được trong CE 3.1.1. Driver AMD, resource pack và các addon render khác có thể tạo triệu chứng tương tự.
- Dữ liệu thể hiện đúng việc tạo và xóa display list cho kính/nước. Chưa so khớp ảnh theo pixel với mọi resource pack hoặc mọi góc camera. Một section quá phức tạp vẫn có thể mất hơn một frame để dựng.
- Auto Jump dự đoán quãng đáp gần dựa trên hướng input và trạng thái chạy. Địa hình thay đổi sau khi rời đất hoặc người chơi đổi hướng giữa cú nhảy vẫn có thể gây ngã.
- Chưa kiểm tra các máy chủ nhiều người, các bộ mod thay renderer và các phiên bản BTW khác. Nhóm kiểm tra ánh sáng trực tiếp trên GPU dùng lightmap Overworld ở giờ ngày/đêm. Các chiều khác và các pack có lightmap tùy biến chưa được khảo sát trực quan.
- Không có kết quả đo trên Windows 11, RX 550 hoặc bản direct-launch cá nhân. Các test dùng lệnh Java trực tiếp trong môi trường thử nghiệm Linux.

SHA-256 của JAR đã chạy kiểm thử

```text
ea81b880763ca44ab599b85965effbfb08fd1240caa3fcfa7e63f0ad484e08f6
```
