# BTW Essentials 1.1.0 — Quality of Life Update

Hycrix Entertainment · Minecraft Java 1.6.4 · Better Than Wolves Community Edition 3.1.1 · Client

## Cập nhật trên Windows

1. Xác định thư mục game từ đối số `--gameDir` của lệnh đang dùng. Bạn cũng có thể vào **Options → Resource Packs → Open resource pack folder** rồi lên một cấp. Kiểm tra thư mục này có `options.txt` và `saves`.
2. Đóng game. Di chuyển JAR 1.0.1 hoặc 1.0.0 ra ngoài `mods`. Giữ thư mục `btw-essentials` và file `config/archive-essentials.properties`.
3. Đặt **BTW-Essentials-1.1.0.jar** vào `<gameDir>/mods/`. Giữ đúng một JAR BTW Essentials. Dùng lại shortcut hoặc lệnh Java đang chạy BTW. Không cần cài thêm launcher hoặc mod phía máy chủ.
4. Mở **Options → Client Enhancements...** để vào trang BTW Essentials. Nếu thiếu nút, tìm `archive_essentials` trong log. Kiểm tra đúng gameDir, Java 17–21, Fabric Loader ≥0.18.0 và đúng bản CE.
5. Lần nâng cấp đầu tiên tạo `config/archive-essentials.properties.pre110` nếu đã có cấu hình cũ và thư mục ghi được. Các giá trị cũ được giữ lại. Khi cần quay về 1.0.1, đóng game, đổi lại JAR và dùng bản sao cấu hình nếu muốn.

![Các nhóm cài đặt](docs/settings.png)

## Phím và cách dùng

| Phím mặc định | Chức năng |
| --- | --- |
| N | Mở BTW Notes trong lúc chơi. |
| Giữ C | Phóng to. Lăn chuột để thay đổi mức phóng trong lần giữ hiện tại. |
| F3 | Bật hoặc tắt thông tin gỡ lỗi. Phím 1 và 2 chuyển trang trái và phải. Giữ Shift để trở lại trang trước. |
| Ctrl trái | Sprint. Phím này cũng là Alternative Use mặc định của CE. Muốn tách hai thao tác, gán Sprint sang phím trống trong Controls. |
| Shift trái | Sneak theo phím có sẵn trong game. Nếu đã đổi Sneak từ trước, addon dùng phím đó cho tới khi gán riêng. |
| F1 | Hiện hoặc ẩn giao diện game, bao gồm HUD của addon. |

**Controls** hiển thị phím trùng màu đỏ. Rê chuột lên dòng để biết chức năng trùng. Chọn nút phím, bấm phím mới, Delete hoặc Backspace để bỏ gán, Esc để hủy. Reset khôi phục từng dòng. Reset All chỉ đổi phím của addon. F3 gốc và các tổ hợp gỡ lỗi của game vẫn dùng được. Bỏ gán Better F3 trả giao diện F3 về CE.

**Graphics** cho phép kéo Brightness và chỉnh Zoom 2×–12×, tốc độ chuột 5–100%, cuộn khi zoom và làm mượt. Mặc định là 4×, độ nhạy 35%, cuộn bật, làm mượt tắt. Dùng Shift khi bấm để giảm giá trị. Camera áp dụng trên FOV do game tính. Cấu hình FOV của người chơi được giữ nguyên.

**Gameplay** chọn Auto Jump và Hold hoặc Toggle riêng cho Sprint và Sneak. Cả hai mặc định là Hold. Bật Movement Status để hiện trạng thái thực. Khi chạy cần đi tới và thỏa điều kiện của CE. Mở GUI, mất tiêu điểm hoặc đổi thế giới sẽ hủy trạng thái bật liên tục.

**HUD Settings** bật riêng FPS và XYZ. Mặc định góc trên trái, chữ trắng có bóng, nền trong, tọa độ block tại chân. Chọn góc, nền, tỉ lệ 50–200% và 0–3 chữ số thập phân. HUD ẩn khi mở F3 hoặc GUI. **Debug Settings** chỉnh vị trí trong F3, FPS và thời gian khung hình, bộ nhớ, renderer, thế giới, phiên bản và nền chữ. Trang F3 giữ các mục riêng của CE, gồm khoảng cách đến biên chunk, thông tin mục tiêu khi có, trợ giúp và biểu đồ.

## Skin Manager

1. Mở **Skin Manager** và chọn Wide (tay 4 pixel) hoặc Slim (tay 3 pixel).
2. Bấm **Import Skin**, chọn PNG 64×64, tối đa 2 MiB. PNG cũ 64×32 được chuyển sang Wide khi hiển thị. Có thể chép PNG vào `<gameDir>/btw-essentials/skins/wide/` hoặc `slim/` rồi bấm **Refresh Skin List**. Hai thư mục nằm cạnh nhau.
3. Chọn skin từ cột trái. Kéo ngang khung nhân vật để xoay. Đổi Wide/Slim nếu cần rồi bấm **Apply Skin**. Các mẫu `btw/...` dùng trực tiếp tài nguyên trong CE. **Reset to Default** trả quyền chọn skin cho game.
4. Tệp trùng nội dung được dùng lại. Nếu khác nội dung và trùng tên, addon thêm hậu tố. Lựa chọn được lưu theo đường dẫn tương đối và kiểu tay. Đổi ảnh khi game đang chạy cần Refresh rồi Apply. Skin chỉ hiển thị cục bộ. Addon không gửi skin đến máy chủ, không đăng nhập và không can thiệp xác thực.

## BTW Notes

- Bấm **N** hoặc mở **BTW Notes** trong trang cài đặt. Chọn Global hoặc World ở góc trái. World chỉ khả dụng khi nhận diện được thế giới hoặc máy chủ hiện tại. Định danh thư mục được tạo từ thư mục save hoặc địa chỉ máy chủ đã băm.
- **New Note** tạo ghi chú và chọn tiêu đề. Enter hoặc Tab chuyển sang nội dung. **Rename** chọn lại tiêu đề. **Insert XYZ** chèn tọa độ block thực ở vị trí con trỏ khi đang trong thế giới.
- Chọn bằng kéo chuột hoặc Shift + phím mũi tên. Hỗ trợ Home, End, Page Up, Page Down, Ctrl + mũi tên, Ctrl+A/C/X/V, cuộn chuột và nhiều dòng. Với bộ gõ tiếng Việt, nếu LWJGL nhận dấu sai, soạn ngoài rồi dán bằng Ctrl+V.
- Bấm Save hoặc Ctrl+S. Sau khoảng 24 tick không sửa hoặc khi rời ghi chú, nội dung được lưu tự động. Delete cần xác nhận. Giới hạn 80 ký tự tiêu đề và 65.536 đơn vị UTF-16 cho nội dung mỗi ghi chú.
- Dữ liệu UTF-8 lưu ở `<gameDir>/btw-essentials/notes/global/` và `notes/worlds/<id>/`. Mỗi tệp văn bản có dòng kiểm tra CRC, tiêu đề và nội dung. Khi bản chính hỏng, addon thử đọc bản .bak. Tệp lỗi được giữ lại khi ghi bản khôi phục. Để sao lưu, đóng game và sao chép cả thư mục notes. Ghi chú chỉ lưu trên máy.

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

## Thiết lập từ các phiên bản trước

| Tùy chọn | Mặc định | Tác dụng |
| --- | --- | --- |
| Chunk Rendering Fix | ON | Khi renderer chuyển sang vùng mới, bỏ kết quả occlusion thuộc vị trí cũ. Dùng trạng thái hiển thị phù hợp khi game tạm ngưng truy vấn occlusion. |
| Brightness | 20% | Kéo thanh 0–100%. 0% phục hồi lightmap gốc. Các mức cao hơn nâng vùng trung gian. Điểm đen, ô có cả hai nguồn sáng bằng 0 và điểm trắng được giữ nguyên. |
| Restore XYZ Coordinates | ON | Hiện tọa độ tại chân nhân vật, ô block, chunk X/Z và hướng nhìn trong F3. Khi bật extended debug của BTW, addon chỉ bổ sung dòng Block. |
| Auto Jump | OFF | Yêu cầu nhảy qua vật cản bằng input của người chơi khi có chỗ cho đầu và mặt đáp. |
| FPS Optimization | ON | Ưu tiên section đang nhìn thấy, dành lượt định kỳ cho mục chờ lâu và trả lại quyền điều khiển cho vòng render sau mỗi lần dựng một section. |
| Entity Rendering Optimization | ON | Dùng lại kết quả tra chunk cho các entity liên tiếp trong cùng chunk của một lượt render. Trên màn hình hẹp có thể hiện là **Optimize Entities**. |
| Particle Optimization | ON | Bỏ phần vẽ quad của particle chuẩn khi toàn bộ quad ở ngoài camera. Particle vẫn cập nhật trạng thái và tuổi. |

Hai tùy chọn entity và particle phụ thuộc FPS Optimization. Nút **Reset to Defaults** trong từng trang chỉ đặt lại trang đó. Nút cùng tên ở màn hình chính đặt lại toàn bộ tùy chọn và bỏ lựa chọn skin. Các file skin và ghi chú vẫn còn nguyên. **Done** hoặc **Esc** trở về Options và lưu cấu hình. Cửa sổ thiết lập trong thế giới sử dụng ngay mức sáng đang kéo.



## Build lại trên Windows

Cần **JDK 17 hoặc 21**. Đặt `JAVA_HOME` trỏ tới thư mục JDK nếu Windows có nhiều phiên bản Java. Giải nén ZIP, mở PowerShell trong thư mục có `gradlew.bat` rồi chạy

```powershell
.\gradlew.bat clean build
```

Trên Linux hoặc macOS dùng `./gradlew clean build`. Lần đầu Gradle tải bộ công cụ và bảy dependency khóa bằng SHA-256, gồm cả Minecraft client và BTW intermediary từ nguồn phát hành. Các lần sau có thể build từ cache. Thư mục `.btw-dev` chỉ phục vụ biên dịch. JAR cài vào game nằm tại

```text
build/libs/BTW-Essentials-1.1.0.jar
```

Gradle Wrapper 8.6 và Tiny Remapper lấy từ template cộng đồng. Project dùng entrypoint `btw:addon`, `api.BTWAddon`, debug registry và client Mixins. Tác vụ `prepareClient` ghép các lớp CE lên đúng client 1.6.4 và remap sang tên của bộ mappings BTW 1.0.3. `remapJar` đưa addon cùng các selector Mixin về namespace intermediary khi phát hành. Các bước chạy trong project để tách biệt với game và cache Minecraft của người dùng. `regressionChecks` kiểm tra độ sáng, cấu hình cũ, xử lý PNG, ghi chú, trình soạn thảo, danh mục âm thanh, kiểm tra toàn vẹn và bộ nhớ đệm. Có thể kiểm chứng lại chỉ mục trực tuyến bằng Python 3.9+ với `python tools/verify_index.py`. Đây là bước tùy chọn cho người phát triển.

Tên hiển thị là **BTW Essentials**. Tên định danh yêu cầu **Archive.Essentials** nằm trong metadata và BTW addon prefix. Fabric Loader dùng ID **archive_essentials** vì ID kỹ thuật chỉ nhận chữ thường và các ký tự hợp lệ.

Xem [danh mục âm thanh và cơ chế đăng ký](docs/SOUNDS.md), [báo cáo kiểm thử](docs/TESTING.md), [thay đổi](CHANGELOG.md) và [nguồn tài nguyên](docs/RESOURCES.md).

## Giấy phép

Mã riêng của addon dùng [MPL-2.0](LICENSE). Xem [NOTICE.txt](NOTICE.txt) và [giấy phép công cụ phát triển](tools/licenses/). Phát triển bởi Hycrix Entertainment với sự hỗ trợ của OpenAI ChatGPT (Astra).
