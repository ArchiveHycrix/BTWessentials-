# BTW Essentials 1.0.0

Addon phía client cho Better Than Wolves Community Edition **3.1.1** trên Minecraft Java **1.6.4**. Các thiết lập nằm trong giao diện Options của game.

## Cài vào bản đang chạy trực tiếp trên Windows

1. Mở thư mục game đang dùng. Nếu lệnh khởi động có `--gameDir`, dùng thư mục sau tham số đó. Nếu chưa rõ, trong game vào **Options → Resource Packs → Open resource pack folder**, rồi lên một cấp. Thư mục game thường chứa `options.txt` và `saves`.
2. Thoát game. Chép **BTW-Deluxe-Client-Enhancements-1.0.0.jar** vào thư mục con `mods` của game. Có thể tạo `mods` nếu thiếu. Nếu đã cài một bản thử của BTW Essentials, chỉ giữ một bản.
3. Mở lại bằng shortcut, script hoặc lệnh Java vẫn dùng cho BTW. Vào **Options → Client Enhancements…**. Trong thế giới, bấm **F3** để xem tọa độ. Trên màn hình hẹp có nhiều trang F3, phím **1** lật trang bên trái.
4. Khi cần gỡ addon, thoát game và lấy JAR khỏi `mods`. Tùy chọn riêng nằm tại `config/archive-essentials.properties`.

Điều kiện là lệnh hiện tại đã nạp Minecraft 1.6.4, Fabric Loader ≥0.18.0 và BTW CE 3.1.1 với Java 17–21. Đã chạy thử với Loader 0.18.4. Nếu game mở nhưng thiếu nút mới, tìm `archive_essentials` trong log khởi động để kiểm tra Loader có nhìn thấy JAR trong đúng gameDir hay chưa.

![Client Enhancements trong Minecraft 1.6.4](docs/settings.png)

## Thiết lập

| Tùy chọn | Mặc định | Tác dụng |
| --- | --- | --- |
| Chunk Rendering Fix | ON | Khi renderer chuyển sang vùng mới, bỏ kết quả occlusion thuộc vị trí cũ. Dùng trạng thái hiển thị phù hợp khi game tạm ngưng truy vấn occlusion. |
| Brightness | 20% | Kéo thanh 0–100%. 0% phục hồi lightmap gốc. Các mức cao hơn nâng vùng trung gian. Điểm đen, ô có cả hai nguồn sáng bằng 0 và điểm trắng được giữ nguyên. |
| Restore XYZ Coordinates | ON | Hiện tọa độ tại chân nhân vật, ô block, chunk X/Z và hướng nhìn trong F3. Khi bật extended debug của BTW, addon chỉ bổ sung dòng Block. |
| Auto Jump | OFF | Yêu cầu nhảy qua vật cản bằng input của người chơi khi có chỗ cho đầu và mặt đáp. |
| FPS Optimization | ON | Ưu tiên section đang nhìn thấy, dành lượt định kỳ cho mục chờ lâu và trả lại quyền điều khiển cho vòng render sau mỗi lần dựng một section. |
| Entity Rendering Optimization | ON | Dùng lại kết quả tra chunk cho các entity liên tiếp trong cùng chunk của một lượt render. Trên màn hình hẹp có thể hiện là **Optimize Entities**. |
| Particle Optimization | ON | Bỏ phần vẽ quad của particle chuẩn khi toàn bộ quad ở ngoài camera. Particle vẫn cập nhật trạng thái và tuổi. |

Hai tùy chọn entity và particle phụ thuộc FPS Optimization. Nút **Reset to Defaults** phục hồi cả bảy giá trị. **Done** hoặc **Esc** trở về Options và lưu cấu hình. Cửa sổ thiết lập trong thế giới sử dụng ngay mức sáng đang kéo.

![Tọa độ trong màn hình F3 của thế giới Survival thử nghiệm](docs/f3.png)

## Build lại trên Windows

Cần **JDK 17 hoặc 21**. Đặt `JAVA_HOME` trỏ tới thư mục JDK nếu Windows có nhiều phiên bản Java. Giải nén ZIP, mở PowerShell trong thư mục có `gradlew.bat` rồi chạy

```powershell
.\gradlew.bat clean build
```

Trên Linux hoặc macOS dùng `./gradlew clean build`. Lần đầu Gradle tải bộ công cụ và bảy dependency khóa bằng SHA-256, gồm cả Minecraft client và BTW intermediary từ nguồn phát hành. Các lần sau có thể build từ cache. Thư mục `.btw-dev` chỉ phục vụ biên dịch. JAR cài vào game nằm tại

```text
build/libs/BTW-Deluxe-Client-Enhancements-1.0.0.jar
```

Gradle Wrapper 8.6 và Tiny Remapper lấy từ template cộng đồng. Project dùng entrypoint `btw:addon`, `api.BTWAddon`, debug registry và client Mixins. Tác vụ `prepareClient` ghép các lớp CE lên đúng client 1.6.4 và remap sang tên của bộ mappings BTW 1.0.3. `remapJar` đưa addon cùng các selector Mixin về namespace intermediary khi phát hành. Các bước chạy trong project để tách biệt với game và cache Minecraft của người dùng. `regressionChecks` kiểm tra đường cong sáng và lưu/đọc/reset cấu hình.

Tên hiển thị là **BTW Essentials**. Tên định danh yêu cầu **Archive.Essentials** nằm trong metadata và BTW addon prefix. Fabric Loader dùng ID **archive_essentials** vì ID kỹ thuật chỉ nhận chữ thường và các ký tự hợp lệ.

Xem [báo cáo kiểm thử](docs/TESTING.md), [thay đổi](CHANGELOG.md) và [nguồn tài nguyên](docs/RESOURCES.md).
