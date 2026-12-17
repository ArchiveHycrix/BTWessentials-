# BTW Essentials 1.0.1 — Legacy Sound Update

Addon phía client cho Better Than Wolves Community Edition **3.1.1** trên Minecraft Java **1.6.4**. Các thiết lập nằm trong giao diện Options của game.

## Cài vào bản đang chạy trực tiếp trên Windows

1. Mở thư mục game đang dùng. Nếu lệnh khởi động có `--gameDir`, dùng thư mục sau tham số đó. Nếu chưa rõ, trong game vào **Options → Resource Packs → Open resource pack folder**, rồi lên một cấp. Thư mục game thường chứa `options.txt` và `saves`.
2. Thoát game. Chuyển JAR 1.0.0 cũ ra ngoài thư mục mods, giữ lại `config/archive-essentials.properties`. Chép **BTW-Essentials-1.0.1.jar** vào thư mục con `mods` của game. Có thể tạo `mods` nếu thiếu. Nếu đã cài một bản thử của BTW Essentials, chỉ giữ một bản.
3. Mở lại bằng shortcut, script hoặc lệnh Java vẫn dùng cho BTW. Vào **Options → Client Enhancements…**. Chọn **Audio...** và chờ **Sound Assets Ready**. Với CE 3.1.1 nguyên bản, mục tiêu là **Legacy 354/354** và **BTW 34/34**. Trong thế giới, bấm **F3** để xem tọa độ. Trên màn hình hẹp có nhiều trang F3, phím **1** lật trang bên trái.
4. Khi cần gỡ addon, thoát game và lấy JAR khỏi `mods`. Tùy chọn riêng nằm tại `config/archive-essentials.properties`.

Điều kiện là lệnh hiện tại đã nạp Minecraft 1.6.4, Fabric Loader ≥0.18.0 và BTW CE 3.1.1 với Java 17–21. Đã chạy thử với Loader 0.18.4. Nếu game mở nhưng thiếu nút mới, tìm `archive_essentials` trong log khởi động để kiểm tra Loader có nhìn thấy JAR trong đúng gameDir hay chưa.

![Client Enhancements trong Minecraft 1.6.4](docs/settings.png)

## Âm thanh và cách khắc phục sự cố

![Trang Audio trong bản thử CE 3.1.1](docs/audio.png)

- **Mob Sound Restoration** bật mặc định. Khi tắt, addon gỡ các đăng ký do nó thêm và giữ dữ liệu trên đĩa. Âm thanh gốc đã hoạt động vẫn thuộc quyền điều khiển của game.
- **Automatic Sound Download** bật mặc định. Lần đầu cần Internet nếu thiếu tài nguyên. Tổng dung lượng tối đa của 354 tệp OGG là 4.239.803 byte, chưa tính lưu lượng HTTPS. Khi đủ tài nguyên, addon dùng lại bản đã xác minh và có thể khởi động offline.
- **Repair Missing Sounds** cho phép tải trong một lần kiểm tra, kể cả khi đã tắt tự động tải. Dùng khi thấy **Offline Mode**, **Missing Sound Assets** hoặc **Download Failed** sau khi mạng hoạt động lại. Nút chỉ khả dụng khi bật khôi phục âm thanh và lượt hiện tại đã xong.
- **Reload Restored Sounds** kiểm tra và đăng ký lại tài nguyên cục bộ, không tải qua mạng. Không cần bấm F3+A hay khởi động lại game.
- Nếu muốn tắt tải trước lần mở đầu tiên, thêm một dòng `autoDownload=false` trong `config/archive-essentials.properties` khi game đã đóng. Khóa còn lại là `mobSounds=true`.
- Thư mục lưu riêng là `<gameDir>/btw-essentials/legacy/sound/`. Ví dụ tệp đầu tiên của tiếng nói là `mob/villager/idle1.ogg`. Không phải giải nén âm thanh vào JAR. Nếu cần chuyển sang máy offline, sao chép toàn bộ thư mục cache đã tải của chính bạn cùng với addon. Giữ nguyên pack và các tài nguyên bên ngoài nếu trước đó chúng đã cung cấp một phần âm thanh.
- Nếu vẫn im tiếng, kiểm tra thanh **Sound** của game, chờ đến lần mob phát tiếng tiếp theo và xem phần tổng kết `unresolved=` trong log Java. Một số dòng hữu ích là `Validated locally`, `downloaded=`, `Size/SHA-1 mismatch` và `Playback stream failed`. Kiểm tra quyền ghi thư mục game, HTTPS đến `resources.download.minecraft.net` và thiết bị OpenAL. Nếu thiếu tài nguyên có tiền tố `btw:`, kiểm tra bản CE và pack đang bật. Máy chủ Mojang chỉ cung cấp âm vanilla.
- Muốn gỡ sạch cache, đóng game rồi xóa riêng thư mục `<gameDir>/btw-essentials/legacy/sound/`. Để tránh tải lại, tắt tải tự động trước lần chạy sau.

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

Hai tùy chọn entity và particle phụ thuộc FPS Optimization. Nút **Reset to Defaults** phục hồi bảy giá trị trên và hai tùy chọn âm thanh. **Done** hoặc **Esc** trở về Options và lưu cấu hình. Cửa sổ thiết lập trong thế giới sử dụng ngay mức sáng đang kéo.

![Tọa độ trong màn hình F3 của thế giới Survival thử nghiệm](docs/f3.png)

## Build lại trên Windows

Cần **JDK 17 hoặc 21**. Đặt `JAVA_HOME` trỏ tới thư mục JDK nếu Windows có nhiều phiên bản Java. Giải nén ZIP, mở PowerShell trong thư mục có `gradlew.bat` rồi chạy

```powershell
.\gradlew.bat clean build
```

Trên Linux hoặc macOS dùng `./gradlew clean build`. Lần đầu Gradle tải bộ công cụ và bảy dependency khóa bằng SHA-256, gồm cả Minecraft client và BTW intermediary từ nguồn phát hành. Các lần sau có thể build từ cache. Thư mục `.btw-dev` chỉ phục vụ biên dịch. JAR cài vào game nằm tại

```text
build/libs/BTW-Essentials-1.0.1.jar
```

Gradle Wrapper 8.6 và Tiny Remapper lấy từ template cộng đồng. Project dùng entrypoint `btw:addon`, `api.BTWAddon`, debug registry và client Mixins. Tác vụ `prepareClient` ghép các lớp CE lên đúng client 1.6.4 và remap sang tên của bộ mappings BTW 1.0.3. `remapJar` đưa addon cùng các selector Mixin về namespace intermediary khi phát hành. Các bước chạy trong project để tách biệt với game và cache Minecraft của người dùng. `regressionChecks` kiểm tra độ sáng, cấu hình từ 1.0.0, danh mục âm thanh, kiểm tra toàn vẹn và bộ nhớ đệm. Có thể kiểm chứng lại chỉ mục trực tuyến bằng Python 3.9+ với `python tools/verify_index.py`. Đây là bước tùy chọn cho người phát triển.

Tên hiển thị là **BTW Essentials**. Tên định danh yêu cầu **Archive.Essentials** nằm trong metadata và BTW addon prefix. Fabric Loader dùng ID **archive_essentials** vì ID kỹ thuật chỉ nhận chữ thường và các ký tự hợp lệ.

Xem [danh mục âm thanh và cơ chế đăng ký](docs/SOUNDS.md), [báo cáo kiểm thử](docs/TESTING.md), [thay đổi](CHANGELOG.md) và [nguồn tài nguyên](docs/RESOURCES.md).
