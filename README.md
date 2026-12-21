# BTW Essentials 1.2.0 — The Clarity Update

Hycrix Entertainment · Hỗ trợ phát triển bởi OpenAI ChatGPT (Astra) · 21/12/2026

Bản thử nghiệm phát hành cho Minecraft Java 1.6.4, Better Than Wolves Community Edition 3.1.1, Legacy Fabric với Fabric Loader từ 0.18.0 và Java 17–21. Đã chạy với Loader 0.18.4 và Java 17. Phần giao diện chạy trên máy khách. Máy chủ có thể cài cùng JAR để cung cấp thêm thông tin và quản lý Carry On.

![Menu thực tế](docs/clarity/title-vi.png)

## Cập nhật trên Windows 11

1. Xác định thư mục game từ `--gameDir` của lệnh đang dùng hoặc mở thư mục gói tài nguyên trong Options rồi lên một cấp. Kiểm tra đúng thư mục chứa `options.txt`, `mods` và `saves`.
2. Thoát game và dừng máy chủ nếu có. Sao lưu thế giới, `config/archive-essentials.properties` và `btw-essentials/`. Chuyển JAR Essentials cũ ra ngoài mods. Giữ nguyên các tệp của Minecraft, Loader và BTW CE.
3. Đặt duy nhất `BTW-Essentials-1.2.0.jar` vào `<gameDir>/mods/`. Dùng lệnh Java hoặc tệp BAT đang chạy được CE 3.1.1. Không giải nén JAR. Bộ Assets chỉ dành cho chỉnh sửa. Không cần launcher mới, Jade, OptiFine hoặc mod tải màn hình riêng.
4. Mở **Options → Client Enhancements** hoặc **Mods → BTW Essentials → Configure**. Nếu muốn chơi hoàn toàn ngoại tuyến, xem phần âm thanh. Addon vẫn hoạt động với dữ liệu âm thanh cục bộ chưa đủ.
5. Lần chuyển cấu hình cũ tạo `.pre120` nếu chưa có. Các giá trị hợp lệ, phím đã gán và khóa lạ được giữ lại. Tệp không đọc được sẽ được giữ nguyên và tạm ngừng ghi. Khi gặp cảnh báo, đóng game, sao lưu tệp đó rồi khôi phục bản đọc được. Không xóa thư mục skin hay ghi chú.

Trước khi gỡ, hạ phiên bản hoặc đổi tên người chơi, đặt xuống mọi khối đang mang. Nếu gặp trục trặc khi mở menu, đóng game rồi sửa `DELUXE=0` trong tệp cấu hình để trở về menu CE. Dùng `LOADING=0` để tắt cửa sổ tải từ lần khởi động sau.

## Các trang mới

| Trang | Cách dùng |
| --- | --- |
| Main Menu | Bật giao diện Deluxe, nhân vật, hướng nhìn, chuyển động nhẹ, nền nút, vùng mờ và giới hạn FPS menu 30–120, mặc định 60. Kéo nhân vật để xoay. Dùng Tab, phím mũi tên, Enter hoặc Space. Nhấn L để chọn ngôn ngữ. |
| Animated Background | Chọn Deluxe Animated, Deluxe Static hoặc Classic Panorama. Mặc định Medium. Thử Low hoặc nền tĩnh khi tải GPU cao. Có thể tắt chuyển động và từng nhóm hiệu ứng. |
| Information HUD | H bật hoặc tắt bảng mục tiêu. Giữ phím cúi để xem thêm. Chỉnh độ lệch từ trên xuống, cỡ 60–150%, độ đậm 35–100% và từng nhóm thông tin. Tên và biểu tượng lấy từ game. Trường thiếu dữ liệu được ẩn. |
| Carry On | Bật nhấc khối và danh sách ba loại cho phép. Máy chủ quyết định loại khối và tốc độ, mặc định còn 65% đầu vào di chuyển. |
| Loading Screen | Thay đổi có hiệu lực lần mở tiếp theo. Phần trăm chỉ tính trong lượt khởi tạo addon đo được. Nếu có Gaming32 `mod-loading-screen`, cửa sổ riêng của Essentials sẽ nhường chỗ. |

Bấm để tăng, giữ Shift và bấm để giảm giá trị. Đóng bằng Done hoặc Esc để lưu. Trang Mods tìm theo tên hoặc ID, cuộn riêng danh sách và mô tả. Nút cấu hình chỉ mở cho BTW Essentials. Không thể gỡ mod khi game đang chạy.

![Lửa trại và thông tin món đang nướng trong game](docs/clarity/heat.png)

## Carry On và chơi mạng

**Thử trên bản sao thế giới trước.** Chọn ô tay trống. Trong sinh tồn cần có khả năng thu khối hoặc dụng cụ phù hợp trên thanh nhanh. Cúi và nhấp phải lên rương đơn đã đóng hoặc bàn chế tạo. Nhấp phải vào mặt đỡ để đặt ở ô trống, cùng chiều không gian. Để trả về, gán phím hoàn trả trong Controls rồi nhắm mặt đỡ của vị trí ban đầu. Khi đã gán phím nhấc riêng, dùng phím đó trong lúc cúi. Hai phím riêng mặc định chưa gán. Chỉ máy khách của người mang dựng mô hình khối.

- Chủ thế giới tích hợp được phép dùng. Trên máy chủ riêng cần cùng bản, `online-mode=true` và quyền OP. Khách LAN, người chơi thường và máy chủ không xác thực không được nhấc. Khi máy chủ thiếu addon, không gửi yêu cầu Carry On hoặc dò thông tin bổ sung. Các phần menu và tiện ích cá nhân vẫn dùng được.
- Máy chủ riêng đọc `config/archive-essentials.properties` khi khởi động. Khi thiếu tệp có thể tạo thủ công bằng UTF-8. Các dòng mặc định cho tính năng này nằm dưới đây. Đặt 0 để chặn từng loại. Chỉ bật lò nguội sau khi thử trên bản sao. Lò đang cháy hoặc còn tiến trình, rương đôi, khối có người truy cập, máy đang chạy, cấu trúc nhiều khối và loại chưa kiểm chứng đều bị chặn. Không có cơ chế ép cho phép ID tùy ý.
- Máy chủ xem lại tầm với, góc nhìn, mặt, quyền sửa, khối đỡ và va chạm. Máy chủ lưu NBT, không nhận nội dung rương từ máy khách. Tốc độ là điều chỉnh điều khiển ở client, không phải biện pháp chống gian lận. Chưa kiểm chứng với mod phân quyền hoặc bảo vệ đất bên thứ ba.

```properties
CARRY=1
CHESTS=1
BENCHES=1
FURNACES=0
SPEED=65
```

**Khôi phục an toàn.** Mỗi người có nhật ký `<world>/data/essentials-<UUID theo tên>.dat` khi di chuyển khối. Trạng thái `HELD` tiếp tục khi đăng nhập cùng tên. Nếu đổi chiều, quay về chiều ban đầu để đặt. Nếu có thông báo khóa, đóng game hoặc dừng máy chủ rồi sao chép toàn bộ thế giới, gồm cả data và region. Không xóa nhật ký và không đặt bản sao vật phẩm. Trạng thái `TAKING` hoặc `PLACING` bị ngắt phải đối chiếu dữ liệu các ô nguồn và đích, hoặc khôi phục toàn bộ thế giới từ cùng bản sao lưu. Ghi chunk và nhật ký là hai thao tác riêng, chưa bảo đảm an toàn tuyệt đối khi mất điện. Việc chờ ghi có thể gây khựng trên ổ chậm.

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
build/libs/BTW-Essentials-1.2.0.jar
```

Gradle Wrapper 8.6 và Tiny Remapper lấy từ template cộng đồng. Project dùng entrypoint `btw:addon`, `api.BTWAddon`, debug registry và Mixins chung cùng Mixins riêng cho máy khách. Tác vụ `prepareClient` ghép các lớp CE lên đúng client 1.6.4 và remap sang tên của bộ mappings BTW 1.0.3. `remapJar` đưa addon cùng các selector Mixin về namespace intermediary khi phát hành. Các bước chạy trong project để tách biệt với game và cache Minecraft của người dùng. `regressionChecks` kiểm tra độ sáng, cấu hình cũ, xử lý PNG, ghi chú, trình soạn thảo, danh mục âm thanh, kiểm tra toàn vẹn và bộ nhớ đệm. Có thể kiểm chứng lại chỉ mục trực tuyến bằng Python 3.9+ với `python tools/verify_index.py`. Đây là bước tùy chọn cho người phát triển.

Tên hiển thị là **BTW Essentials**. Tên định danh yêu cầu **Archive.Essentials** nằm trong metadata và BTW addon prefix. Fabric Loader dùng ID **archive_essentials** vì ID kỹ thuật chỉ nhận chữ thường và các ký tự hợp lệ.

Xem [danh mục âm thanh và cơ chế đăng ký](docs/SOUNDS.md), [báo cáo kiểm thử](TEST_REPORT.md), [thay đổi](CHANGELOG.md) và [nguồn tài nguyên](docs/RESOURCES.md).

## Giấy phép

Mã riêng của addon dùng [MPL-2.0](LICENSE). Xem [NOTICE.txt](NOTICE.txt) và [giấy phép công cụ phát triển](tools/licenses/). Phát triển bởi Hycrix Entertainment với sự hỗ trợ của OpenAI ChatGPT (Astra).
