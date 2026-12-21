# BTW Essentials 1.2.0 • nhật ký triển khai

## 1. Bản gốc và cấu hình
Giữ ZIP 1.1.0 và JAR ngoài cây build. Gradle 8.6, Corretto 17, `gradle --offline --max-workers=3 clean build` thành công 17 giây, so sánh nội dung 81 mục trùng khớp. Đã đối chiếu ví dụ Gradle, API, Javadoc và lớp thực thi CE 3.1.1 qua javap/CFR. Không có Mods list hay Carry On trong source này. Giữ archive_essentials và Archive.Essentials. Settings.java giữ khóa lạ, .pre120, bảo vệ tệp hỏng. Tiếp theo kiểm tra vận chuyển và tín hiệu HUD.

## 2. Carry On
Đã thêm carry/, ServerMixin, PacketMixin, ChunkAccess, CarryRenderMixin và móc input/render. Kiểm tra bằng javap các đường breakBlock, inventory, tile NBT và lưu chunk. Lần compileJava đầu báo trùng Path, đã chỉ rõ java.nio.file.Path. Journal TAKING/HELD/PLACING khóa phục hồi không chắc chắn. Mặc định rương đơn và bàn, lò nguội tùy chọn. Cần thử trong game. Tiếp theo HUD và kiểm tra gói mạng.

## 3. HUD
Providers, TargetHud, DisplayInfo, Authority và Link. Giao thức dùng gói số nguyên có độ dài cố định.
Đã kiểm tra nguồn fcCookCounter, fcBurnCounter, fcCookBurning, getCookTimeForCurrentItem, getCookProgressScaled, getPowerLevelFromMetadata, isFullyGrown. Không ước tính thời gian thực. Kiểm tra javac release 17. Tiếp theo lifecycle preLaunch.

## 4. Khởi động
Đã đọc metadata, adapter và preLaunch của mod mẫu 1.0.5. Startup, Splash, AddonMixin và ClientMixin dùng preLaunch và các bước thật. Cửa sổ bỏ qua khi có mod-loading-screen. Không dùng lại mã hoặc JAR tham khảo. Chờ kiểm tra các cửa sổ. Tiếp theo dựng tài nguyên.

## 5. Tài nguyên
Đã chạy bash art/tools/bake.sh, Java Bake.java và ImageMagick. Giữ ảnh gốc riêng. Sáu mặt 256 từ một môi trường cầu bổ sung dựa trên ảnh hồ. Kiểm tra plate thu nhỏ cho thấy còn vệt cánh cũ, đã nới mask. Cần kiểm tra lại khi ghép hình học. Tiếp theo menu, góc quay và cache.

## 6–7. Menu và nhân vật
Scene, Deluxe, TitleMixin, ModsScreen, Layers.pose. Dùng texture và lớp áo cũ, không tạo World hoặc người chơi giả. Giữ menu CE dự phòng và phím L. Sắp thử runtime. Menu cần kiểm tra nút và co giãn. Tiếp theo trang cài đặt.

## 8. Cài đặt và ngôn ngữ
ClarityOptions, Text, UI cũ, HUD và Controls. Java 17 biên dịch được. Đã chụp trang tiếng Việt, kiểm tra Notes, F3 theo các bước trong TEST_REPORT. Giảm kích thước mô hình khối trước camera sau thử nghiệm và chỉnh vùng hiển thị HUD. 
## 9. Thử thực tế
KnotClient qua Xvfb, CE 3.1.1 release. Thử menu ở 8 độ phân giải × GUI scale 0–3, 32 lần kiểm tra biên và hitbox đạt. Mở Notes và Better F3. Thử hoàn trả, chặn rương đôi và đặt lại rương qua hai lần chạy. Phát hiện Survival cần dụng cụ, thêm kiểm tra công cụ trên thanh nhanh bằng ItemStack.canHarvestBlock. Thử dedicated bằng KnotServer. Máy chủ không addon cho vào được. Máy chủ cùng bản gặp lỗi kênh archive_essentials|VC 21 ký tự. Đã tắt hai cờ mặc định riêng của addon này vì tính năng máy chủ là tùy chọn. Tiếp theo thử lại kết nối, kiểm tra đóng gói.

## 10. Kết quả sau sửa và bàn giao

- Đã kết nối lại hai phía cùng bản qua 127.0.0.1, không còn lỗi chiều dài kênh. Chỉ tắt kiểm tra bắt buộc của riêng addon này. Phía client chờ STATE phiên bản BTE|Clarity1 rồi mới gửi yêu cầu. Không can thiệp đăng nhập.
- Đã chạy JAR Gradle với Minecraft 1.6.4 và CE 3.1.1 release. Thử lỗi đặt, hoàn trả, chết, hồi sinh, đổi chiều, thoát, phục hồi HELD, nhấp phải đặt lại và chặn nhật ký PLACING trên bản sao thử. Đã thử tải lại tài nguyên và fullscreen qua LWJGL trong Xvfb. Kiểm tra lửa trại với NBT thử và bước nấu thực của CE. Chụp trạng thái đang nướng 41%, chín và nguy cơ khét bằng tiếng Việt.
- Chạy lại `bash tools/menu-test/build.sh` từ dự án đã build. Cả 32 tổ hợp menu qua kiểm tra trên JAR Gradle. Thử menu lần cuối không dùng mã thăm dò, đã kiểm tra sáu nút và L. Cả hai gói ZIP đã được kiểm tra CRC. Giải nén nguồn rồi chạy `gradle --offline --max-workers=3 clean build` với bảy thư viện đầu vào theo khóa. 136 mục trùng nội dung với JAR cài đặt. Bổ sung ảnh và tài liệu bàn giao sau lần build này.
- Giữ LICENSE, NOTICE.txt và công cụ build từ bản cũ. Không gửi bản phát hành lên mạng, không đưa mod tham khảo hoặc game vào gói. Mã có thể tiếp tục từ Source. Bộ Assets tách riêng phần ảnh gốc, mã dựng và các lớp biên tập. Xem README.md để cài và khôi phục. TEST_REPORT.md ghi rõ phạm vi đã xác nhận. Các mục “tiếp theo” ở trên là nhật ký theo thời điểm.

## Bản đồ mã

Tất cả đường dẫn Java bên dưới tính từ `src/main/java/archive/essentials/`.

| Khu vực | Điểm vào và trách nhiệm |
| --- | --- |
| Khởi động | Startup đọc tệp sớm, Splash quản lý Swing, AddonMixin và ClientMixin theo dõi giai đoạn. Essentials phân tách hai môi trường. Client giữ phần chỉ dùng ở máy khách. |
| Menu | TitleMixin → menu/Deluxe và Scene. ui/ModsScreen đọc FabricLoader. skin/Skins và Layers phục vụ cả menu và game. PNG dưới src/main/resources/assets/archive_essentials. |
| HUD | OverlayMixin → overlay/DisplayInfo → TargetHud → Providers. Xem bảng trong báo cáo trước khi thêm loại khối. Luôn bỏ dữ liệu thiếu hoặc không có quyền. |
| Máy chủ | ServerMixin tạo Authority theo kết nối. Channel đóng gói số nguyên. Cargo sở hữu nhật ký. PacketMixin và Link xử lý client. HeldModel vẽ tại CarryRenderMixin và ArmsMixin. |
| Tùy chọn | Settings.Opt và Settings.Option quản lý giá trị. ui/EnhancementsScreen, ClarityOptions, ControlsScreen, Text và input/Keys nối điều khiển. Giữ các khóa cũ ổn định. |
| Build và kiểm thử | build.gradle, tools/dependencies.json, tools/Remap.java, src/test/java, tools/menu-test và docs/clarity. Các tệp .btw-dev và build là kết quả cục bộ, không đưa vào kho nguồn. |

## Thứ tự thử tiếp

1. Giữ nguyên hash JAR trong TEST_REPORT để kiểm tra trực tiếp Windows 11, 1080p 75 Hz, DPI, âm thanh và chuột. Đo chi phí CPU/GPU trước khi tăng độ phức tạp cảnh.
2. Dùng máy chủ thử có xác thực, hai người, rồi thử mất kết nối và dỡ chunk trong khi giữ khối. Ưu tiên thử lỗi đĩa và chứng minh khôi phục đúng trước khi mở rộng danh sách. Không tự phát lại giao dịch dở.
3. Mở bản đồ máy cơ của CE để đối chiếu từng trạng thái, kiểm tra biến thể vật phẩm và chuỗi dịch còn thiếu. Đo lưu lượng với nhiều người. Chưa bật mang máy, rương ghép hoặc máy đang hoạt động.
4. Nếu thay hình, chạy lại script trong Assets rồi so sánh 27 PNG với tài nguyên dự án. Chạy lại build, menu-test và kiểm tra nội dung JAR. Chỉ đăng bản mới sau khi chủ dự án duyệt và rà soát quyền ảnh.
