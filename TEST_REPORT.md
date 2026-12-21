# BTW Essentials 1.2.0 · Báo cáo kiểm thử

Ngày 21/12/2026 · The Clarity Update · Ứng viên phát hành

## Kết luận

Biên dịch và kiểm thử Gradle đạt. Đã vào game thật qua Legacy Fabric trên Linux, dùng máy chủ tích hợp, máy chủ riêng trên loopback và bộ thao tác thử cô lập. Đã phát hiện và sửa lỗi ngắt kết nối do kênh kiểm tra phiên bản quá dài. Rương thử giữ tên, hướng và 17 thỏi sắt qua các lượt đặt và mở lại. Khuyến nghị thử trên bản sao thế giới trước khi dùng thường xuyên. Chưa chứng nhận hoạt động trên máy Windows đích.

- JAR cài đặt có SHA-256 `cc93b860519897ea494ee711e4c9f78aa37aa9d5eaac4b31908f73a66f967b53`.
- CE 3.1.1 release dùng để chạy có SHA-256 `ef2b16a0183d810f3c9c526758fc56a2ef3ef540346d2e1cc442f7f9f892739d`. Khi build dùng bản intermediary khóa trong `tools/dependencies.json`.
- Minecraft 1.6.4, Loader 0.18.4, Mixin 0.8.7, LWJGL 2.9.0, Corretto 17, Linux x86-64, Xvfb, Mesa llvmpipe, OpenAL Soft với đầu ra null. Chạy JVM client 1.300 MiB, giới hạn ba bộ xử lý logic. Không dùng kết quả này để suy ra FPS hoặc âm lượng trên RX 550.
- Trong Source, `docs/clarity/` chứa ảnh chụp thật và nhật ký đã lọc. Các ảnh thuộc nhiều vòng thử 1.2.0 nên có khác biệt về vị trí, ngôn ngữ và kích thước khối cầm. Ảnh/nghiệm thu cũ trực tiếp dưới `docs/` thuộc các bản trước. Các ảnh tham chiếu trong Assets chỉ dùng cho thiết kế.

## Biên dịch, ánh xạ và gói phát hành

1. Chạy `gradle --offline --max-workers=3 clean build` trên nguồn 1.1.0 với Gradle 8.6. Thành công 17 giây. So sánh 81 mục của JAR cũ theo nội dung. Đã xem mẫu Gradle gắn nhãn 3.0.0 nhưng cấu hình CE 3.1.0, mẫu API cấu hình 3.1.1, Javadoc và mã lớp CE 3.1.1 thực bằng javap và CFR.
2. Dùng cùng lệnh trên dự án 1.2.0. Thành công 11 giây trong môi trường có bộ đệm. `prepareClient` và Tiny Remapper dùng mapping BTW 1.0.3. `remapJar` tạo bản intermediary. Wrapper khóa ở Gradle 8.6. Có cảnh báo tương thích tương lai với Gradle 9.
3. `regressionChecks` là chương trình kiểm tra Java gọi từ Gradle. Đã đạt các kiểm tra lightmap 0–100, cài đặt và khóa lạ, sao lưu và đọc lại, PNG, bộ soạn thảo, UTF-8, phân vùng và phục hồi ghi chú, danh mục và cache âm thanh. Cố ý đưa escape Unicode lỗi vào cấu hình, nhận cảnh báo và xác nhận dữ liệu gốc không đổi.
4. Kiểm tra ba nền 1920×1080, alpha năm icon và 3.072 cặp điểm trên 12 cạnh của sáu mặt 256×256. Kiểm tra nội dung JAR bằng Python zipfile, bao gồm CRC, ID, phiên bản, LICENSE, NOTICE, 86 lớp, 24 Mixin khai báo, không còn đường dẫn named trong lớp Mixin và 27 PNG khớp từng byte với runtime. Không kèm JAR trò chơi, mod mẫu, OGG hay mã thăm dò.
5. Có thể chạy lại bằng `./gradlew clean build`, hoặc `gradlew.bat clean build` trên Windows. Trong lần thử ngoại tuyến đã chuẩn bị trước bảy JAR đúng SHA-256. Chưa thử tải mới toàn bộ bằng wrapper trên Windows. `--offline` của Gradle không chặn mã tải URL tùy biến khi cache thiếu.

## Thử trực tiếp

Lệnh dưới mô tả môi trường thử riêng. Các biến trỏ tới thư mục game sạch, thư viện CE và Minecraft cài hợp lệ. Không sao chép hồ sơ người dùng thật. Trên Windows dùng BAT đang chạy được và thay JAR như hướng dẫn README.

```bash
java -Xmx1300m -XX:ActiveProcessorCount=3 -Djava.library.path="$PWD/natives" \
  -cp "$DEV/loader.jar:$DEV/mixin.jar:$DEV/inter.jar:$DEV/mc.jar:lib/*" \
  net.fabricmc.loader.impl.launch.knot.KnotClient --username Test --session dummy \
  --version 1.6.4 --gameDir "$PWD" --assetsDir "$PWD/assets" --width 1280 --height 720
java -Xmx960m -XX:ActiveProcessorCount=3 -Djava.awt.headless=true \
  -cp "$DEV/loader.jar:$DEV/mixin.jar:$DEV/inter.jar:$SERVER_JAR:$GAME/lib/*" \
  net.fabricmc.loader.impl.launch.knot.KnotServer nogui
```

Harness dùng thế giới phẳng riêng, tạo khối, đặt camera, thay chế độ và đọc kết quả phía máy chủ. Một số thao tác dùng Robot gửi phím, chuột vào màn hình thử. Một số gọi trực tiếp hàm addon trên luồng game để kiểm tra đường mạng. Không đóng gói công cụ thay đổi thế giới. Có mã thử menu độc lập trong `tools/menu-test`. Các lượt `run2`, `run3` và thử mạng dùng bản remap trong quá trình phát triển. Các lượt `finalplay`, `safety`, `resume`, `pending`, `regress` dùng JAR Gradle đúng hash ở trên. Xem `docs/clarity/runtime.txt`.

| Hạng mục | Kết quả và giới hạn |
| --- | --- |
| Khởi động | Có ảnh cửa sổ xưởng 960×540 trước bàn giao cho game. Khi có Gaming32 1.0.5, các mẫu cây cửa sổ chỉ thấy Gaming32. Server headless chạy tới Done. `preLaunch` đã sau discovery. Bộ đếm dựa trên lượt khởi tạo BTW. Chưa thử mọi lỗi Swing, đồ họa hoặc crash sớm. |
| Menu | Ba nền được mở, có ảnh tiếng Việt và tiếng Anh. Đổi Low, Medium, High khi thay đổi kích thước. Kiểm tra 6 nút, nằm trong màn hình, có hitbox và không giao nhau ở cả 32 tổ hợp. Không suy rộng sang tất cả trang con. |
| Độ phân giải | 854×480, 1024×768, 1280×720, 1366×768, 1600×900, 1920×1080, 2560×1440 và 2520×1080, mỗi cỡ thử GUI scale 0, 1, 2 và 3. Xem `matrix.txt`. Tải lại tài nguyên thành công, LWJGL báo fullscreen true rồi false trên Xvfb. |
| Giao diện | Có ảnh Mods, Options, Skin Manager, phím và năm trang cài đặt. Nút cấu hình có đích cho Essentials. Bộ thử không xác nhận mọi trường metadata bị thiếu, mọi phím xung đột hay mọi đường quay lại. |
| Skin | Gọi nhập thực từ PNG thử Wide, Slim 64×64 và Wide 64×32, xem trước, áp dụng và reset về null. Đã tải lại mẫu Slim khi mở game, xem tay và nhân vật trong inventory. Kiểm tra CRC, alpha, trùng tên và trùng nội dung tự động. Chưa thử hộp chọn tệp Windows, mọi góc xoay, áo giáp hoặc mọi lớp phủ. |
| Notes | N mở đúng màn hình, Esc quay lại. Bộ thử Java kiểm tra chọn, dán, xuống dòng, di chuyển con trỏ, lưu, khôi phục, xóa, tiếng Việt và tách kho thế giới. Chưa kiểm tra lại từng nút GUI, clipboard hệ điều hành hay bộ gõ tiếng Việt trên Windows. |
| Zoom | Giữ C, cuộn rồi nhả. Hàm zoom được lấy mẫu với đầu vào chuẩn 80 trong game, đi qua 39,73 → 20 → 16 → 80 và ô chọn vẫn là 0. Đây là mẫu chức năng zoom, không đo góc qua ống kính. Chưa lặp đủ cúi, kéo cung, Alt+Tab. |
| F3 và HUD | F3 mở trang debug thật, FPS/XYZ góc trái và bảng mục tiêu ẩn theo giao diện. Có mẫu H bật tắt và F1 true/false. Đã thấy chỉ số khi nhìn bò, rương, đá, lửa trại, lò và gạch. Chưa thử mọi phối hợp cỡ chữ và góc HUD. |
| Di chuyển | Gửi W, Ctrl và Shift trong chế độ sinh tồn. Ghi nhận sprint và sneak true/false ở Hold và Toggle. Auto Jump bật, chỉ giữ W, chân nhân vật đi từ Y 90 lên hơn 91 rồi đáp trên khối đá Y 91. Chưa đo với tất cả trạng thái chấn thương, đói và hiệu ứng. |
| Tối ưu và sáng | Thế giới và F3 vẽ được, đổi chiều và tải lại tài nguyên không làm dừng thử. Lightmap qua hồi quy. Chưa có đo đối chứng từng tùy chọn chunk, entity, particle, độ sáng hoặc thử lâu với GPU thật. |
| Âm thanh | Thử không có cache và chế độ tự tải tắt, game vẫn vào được. Sau đó cache được chuẩn bị riêng. Client xác minh cục bộ 354/354 legacy và 34/34 BTW, thêm 660 mục kể cả khóa đánh số, 0 chưa giải quyết. Tải lại tài nguyên vẫn đủ. Chưa nghe qua loa thật. |
| Carry On | Trong Survival, rương đôi bị từ chối, rương đơn cần dụng cụ phù hợp. Với rìu sắt ở thanh nhanh, Shift + chuột phải nhấc rương. Khối gốc về 0. Đặt được ở vị trí mới, giữ tên QA Iron và 17 thỏi. Có ảnh góc nhìn thứ nhất và thứ ba. |
| Va chạm, hoàn trả | Nhắm ngay dưới chân bị từ chối, vẫn giữ ID 54. Thử hoàn trả qua hàm Link với đích ban đầu thành công. Rương ID 54, metadata 2, tên và 17 thỏi còn nguyên. |
| Chết, đổi chiều, lưu | Dùng sát thương void, hồi sinh và xác nhận trạng thái mang được phục hồi. Chuyển sang -1 và về 0, CE đưa người chơi về nhanh. Chưa xác minh đặt trực tiếp tại -1. Tay đang cầm vật khác không đặt được. Đóng game, vào lại, chọn ô 9 trống rồi nhấp phải. Đúng một rương tại ô kiểm tra với metadata 2 và 17 thỏi, nhật ký đã xóa. |
| Gián đoạn | Trên bản sao riêng của thế giới đã lưu, thay trường pha HELD bằng PLACING trong NBT để mô phỏng giao dịch dở. Vào game nhận mã 3, held=0, yêu cầu đặt trả false, ô vẫn trống và tệp vẫn tồn tại. Chưa cắt điện thật, ép lỗi đĩa hay ép unload chunk tại đúng từng bước. |
| Máy chủ | KnotServer riêng khởi động headless. Client có addon vào được server CE thiếu addon. Ban đầu hai phía cùng mod bị ngắt do `archive_essentials\|VC` dài 21 ký tự. Tắt hai cờ bắt buộc/kiểm phiên bản riêng của Essentials, giữ nguyên ID, thử lại vào được. Hai lượt kết nối trên 127.0.0.1 với máy chủ thử không xác thực, sau đó harness đóng client. Chưa kiểm tra OP trên server có xác thực hay thao tác đồng thời nhiều người. |

## Đối chiếu giao diện và nguồn thông tin

Ảnh `title-vi.png` và `title.png` có logo trên trái, cụm năm nút, nhân vật 3D, bóng và nút đổi skin ở bên phải như bố cục full concept. Mô hình và chữ là kết quả render thật. Đã bấm Singleplayer, Multiplayer, Mods, Options, Options Skin, phím L và xác nhận Esc quay lại từng trang. Gõ archive trong Mods lọc được một kết quả có ID, phiên bản, tác giả và phụ thuộc. Nút Quit Game dẫn tới Stopping và đóng hệ thống âm thanh. Xem các ảnh nav-*.png. Cảnh tỷ lệ khác 16:9 có cắt viền. Thị sai dùng lưới độ sâu liên tục, chuyển động cây và nước dùng vùng cục bộ. Cánh quạt và guồng quay là hình học chiếu theo mặt phẳng. Kiểm tra ảnh không chứng minh mọi vòng lặp hoàn toàn không có vệt hay mọi góc nhìn khớp ảnh gốc.

Đối chiếu hai mẫu HUD với `fire.png`, `brick.png`, `furnace.png`, `expand.png` và `cow.png`. Chỉ một bảng thay đổi chiều cao. Trạng thái dùng chấm màu hoặc dụng cụ kèm chữ. Tên nguồn phụ thuộc lớp của game. Vật phẩm có biến thể đặc biệt có thể dùng tên mặc định vì bản tin máy chủ chỉ mang ID vật phẩm. Với mục tiêu có quá nhiều tim, bảng chuyển sang thanh tỉ lệ kèm số HP.

| Mục tiêu | Nguồn dữ liệu trong CE 3.1.1 và giới hạn |
| --- | --- |
| Trỏ mục tiêu | Minecraft.objectMouseOver, World.getBlockId và metadata. Xóa khi đổi mục tiêu, chiều hoặc thế giới. Làm mới khoảng 120 ms. Gửi LOOK cách ít nhất 320 ms khi có STATE, server cách ít nhất 5 tick, hết hạn 900 ms. So khớp số lượt, tọa độ, chiều và ID. |
| Lửa trại | fireLevel, getFuelState, getCookStack, isValidCookItem, getIsCooking, getIsFoodBurning, burnedMeat. Dữ liệu ghi NBT phía server gồm fcCookCounter trên 4.800, fcBurnCounter và fcCookBurning trên 1.200. Khi thiếu server chỉ có mức nhiên liệu và trạng thái quan sát được. |
| Lò | furnaceBurnTime, furnaceCookTime, canSmelt, getCookTimeForCurrentItem, FurnaceRecipes và ba ô. Ước lượng theo 20 tick/giây nếu nhiên liệu đủ. Không đo thời gian treo máy chủ. |
| Gạch | getCookLevel, fcCookCounter trên 11.900, ánh sáng tự nhiên trừ skylightSubtracted, isGroundCover, isRainingAtPos và placedBrick. Khi thiếu số đếm chỉ hiện giai đoạn. |
| Nồi, nồi nung, kiln và lửa | CookingVesselTileEntity.getCookProgressScaled và getCurrentFireFactor, StokedFireBlock, KilnBlock.getCookCounter. Không dự đoán sản phẩm hoặc thời điểm hoàn tất khi thiếu dữ liệu. |
| Máy xay và máy cơ | getIsMechanicalOn, getGrindProgressScaled, ô đầu máy xay. Saw, Pulley và Hopper dùng isBlockOn. Turntable và Bellows dùng isBlockMechanicalOn. Gear Box dùng isGearBoxOn. Axle dùng getPowerLevelFromMetadata. MechanicalPowerSourceEntity dùng getRotationSpeed. Không suy ra nguyên nhân tắc, hướng gió hay tốc độ nước. |
| Đất và cây | isBlockHydratedForPlantGrowthOn, getGrowthLevel, isFullyGrown, phần trên cây lúa hoặc 3 bit cấp cây vanilla khi phù hợp. Chưa có kiểm tra trực tiếp mọi loài cây và máy. |
| Kho | Chỉ đếm các ô có vật phẩm bằng getSizeInventory và getStackInSlot khi có quyền và isUseableByPlayer. Bỏ qua rương ghép. |
| Sinh vật | getTranslatedEntityName, getHealth, getMaxHealth, isChild, isBurning. Hai HP tương ứng một tim. Đã thấy bò 15/15. Chưa kiểm chứng từng mob thù địch. |

### Kiểm tra lửa trại bằng tiếng Việt

Trên thế giới thử riêng, đặt trước bộ đếm NBT của CE để đi tới các ngưỡng cần kiểm tra. Sau đó để server cập nhật thật. Ở 1.985/4.800, HUD hiện Đang nướng và 41%. Từ 4.785, CE chuyển thịt sống sang chín và HUD báo Có thể lấy. Với 5.800 tick nhiên liệu khởi tạo, CE tăng lửa và getIsFoodBurning chuyển sang true, HUD báo Dễ cháy khét. Xem heat.png, near.png, burn.png và sáu dòng QA fire trong runtime.txt. Không phải thử đủ chu kỳ nấu từ lúc nhóm lửa.

## Hạn chế và cách thử tiếp

- Đã giải nén dự án sang thư mục riêng, chỉ nạp bảy JAR đầu vào theo khóa rồi chạy lại Gradle 8.6 clean build trong 22 giây. So sánh nội dung SHA-256 của 136 mục JAR với bản cài, không thấy khác biệt. Sau lượt này chỉ cập nhật ảnh và tài liệu. Không cam kết thời gian ZIP hay thứ tự ghi giống nhau.
- Có cảnh báo thiếu launcher_profiles.json, tệp biểu tượng cửa sổ game mặc định ở assets/icons, tra cứu dịch vụ skin Mojang khi offline, và dò LAN trong mạng cô lập. Cửa sổ khởi động riêng dùng bộ icon trong JAR. Dedicated có cảnh báo lớp class_319 ở cả lượt đối chứng không có Essentials. Không quan sát lỗi này chặn khởi động. Hệ thống thử kết nối bị dừng có thể để lại cảnh báo socket hoặc OpenAL khi kết thúc tiến trình.
- Trong Windows 11, thử bản sao game trên Pentium G4560, RAM 8 GB, RX 550 4 GB 1080p 75 Hz. Kiểm tra DPI 100/125/150%, icon, đổi màn hình, cửa sổ nhỏ, F11, Alt+Tab, tải lại tài nguyên và đóng lúc tải. Đo FPS, khung chậm và bộ nhớ trong cùng cảnh ít nhất 5 phút mỗi preset với cùng giới hạn FPS và VSync. Chưa có số liệu phần cứng thực.
- Thử thêm rương chứa NBT đặc biệt, bàn chế tạo, lò nguội, hai người đồng thời, OP và thường trên server xác thực, thế giới có bảo vệ, tháo chunk, mất kết nối đúng lúc ghi, lỗi quyền tệp và mất điện mô phỏng trên bản sao bỏ được. Đối chiếu ô nguồn, đích, các vật rơi và nhật ký sau từng bước. Đang khóa thì dừng và giữ bản sao trước khi xử lý.
- Kiểm tra Việt hóa còn thiếu ở tên do CE hoặc mod khác cung cấp, một số nhãn cũ, chữ dài, IME, phím tùy biến, menu với gói texture ngoài và nhiều addon. Thử Gaming32 cả bật lẫn tắt với Windows, nghe mob và kiểm tra lớp skin cùng giáp trong thế giới thật.
