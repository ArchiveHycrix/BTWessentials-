# Kiểm thử BTW Essentials 1.0.1

Bản thử dùng Minecraft Java 1.6.4, Better Than Wolves CE 3.1.1, Fabric Loader 0.18.4 và Java 17 trên Linux x86-64. Lệnh Java gọi KnotClient trực tiếp, dùng gameDir riêng, cửa sổ 960×540, X11, Mesa llvmpipe, LWJGL 2.9.3 và OpenAL Soft ghi PCM stereo 44,1 kHz. Một addon tạm điều khiển các thao tác thử. JAR phát hành chỉ chứa BTW Essentials.

SHA-256 của JAR đã chạy là `023e7d657087bdd684d49910098674a498877044f0963381e48188ad33b9e610`.

Xem [các dòng kết quả đã lọc từ log thử nghiệm](runtime-checks.txt), [danh mục âm thanh](SOUNDS.md) và [phân tích lỗi render từ 1.0.0](TESTING-1.0.0.md).

## Biên dịch và kiểm tra độc lập

- Gradle 8.6 hoàn thành clean build, regressionChecks và remapJar trên Java 17. Bản sao sạch dùng Wrapper trong project, tải lại bảy đầu vào đã khóa SHA-256. Nội dung của từng class và resource trong JAR build sạch khớp bản chạy trong game. Thứ tự đóng gói và thời điểm ghi các mục khác nhau, nên SHA-256 của cả JAR khi build lại có thể thay đổi.
- Kiểm tra 101 mức sáng, giới hạn, độ đơn điệu, alpha, điểm đen, điểm trắng, cấu hình tùy chỉnh cũ, lưu và khôi phục tám công tắc cùng brightness. Kiểm tra danh mục, đường dẫn không hợp lệ, tệp ngắn, lỗi cùng kích thước, bảo toàn tệp tốt khi dữ liệu mới sai, sửa tệp và đọc kho objects.
- `tools/verify_index.py` xác nhận cả 354 đường dẫn, SHA-1 và dung lượng từ metadata Mojang của 1.6.4. Kiểm tra cache sau tải bằng một phép tính SHA-1 độc lập cho từng tệp. Tổng dung lượng 4.239.803 byte.
- Dùng CodecJOrbis của bản game giải mã riêng 354 tệp legacy và 34 tệp CE thành 42.078.162 byte PCM. Tất cả 388 tệp đều có dữ liệu âm thanh khác 0. Đây là kiểm tra codec. Phần dưới liệt kê phạm vi phát thử thực tế.
- Muốn lặp lại kiểm tra codec, dùng JDK 17 và các thư viện Paulscode có sẵn của game. Mở PowerShell tại thư mục project, thay các đường dẫn ví dụ cho đúng máy. Cần một cache chứa đủ 354 tệp cho phép thử độc lập này.

```powershell
java -cp "D:\Game\libs\*" tools\CheckAudio.java "D:\Game\btw-essentials\legacy\sound" "D:\Game\mods\btw-release.jar"
```

## Âm thanh trong client

| Tình huống | Quan sát |
| --- | --- |
| Cài mới, assets và cache trống | Game mở được menu. Nền tải 354 tệp, đạt Legacy 354/354 và BTW 34/34. Tải lại danh sách và refresh tài nguyên đều tải thêm 0 tệp. |
| Repair qua giao diện | Tắt tải tự động. Xóa idle1 của villager, đảo một byte trong say1 của cow. Game báo 352/354. Bấm Repair Missing Sounds, game tải đúng hai tệp, đạt 354/354. So sánh thời điểm ghi trên đĩa cho thấy 352 tệp khác giữ nguyên. |
| Tài nguyên sẵn có | Dùng một bản Ogg hợp lệ có nội dung khác hash tại assets/sound/mob/pig/say1.ogg. Giữ ba biến thể trong nhóm pig.say khi bật, một biến thể gốc khi tắt. |
| Offline đủ tệp | Chặn HTTP và HTTPS của JVM qua proxy cục bộ không lắng nghe. Bật tự động tải, phát thử với 354/354 và 34/34, tổng tải mới bằng 0. |
| Offline thiếu một tệp | Bỏ mob/pig/step5.ogg rồi khởi động với kết nối bị từ chối. Giao diện báo Offline Mode, còn 353/354 và 34/34. Game tiếp tục phát các hiệu ứng còn lại và vào thế giới. |
| Âm thanh trong thế giới | Trên luồng máy chủ tích hợp, tạo FarmerVillagerEntity bên cạnh người chơi và gọi playLivingSound. Client nhận đúng mob.villager.idle cùng vị trí. Thoát thế giới, quay lại menu và đóng game bình thường. |
| Tắt, bật và nạp lại | Tắt khôi phục gỡ các mục thêm, giữ tiếng linh mục và tiếng heo sẵn có. Nạp lại cục bộ rồi refresh cả resource manager vẫn giữ đúng ba biến thể villager.idle. |
| Mức âm và hướng | 26 lệnh phát trong SoundManager tạo nguồn OpenAL đang phát ở x=+2, mô hình suy giảm 2, gain 0,52 với âm lượng 0,8 × 0,65 và pitch 1,1. Bản ghi cài mới có đỉnh trị tuyệt đối kênh phải 15.995, trái 1. Đặt Sound về 0 không tạo nguồn mới. |

Các lệnh phát có kiểm soát gồm giọng dân làng, giao dịch, bị thương, chết, đồng ý, hoạt động của linh mục, bò, heo, gà, cừu, zombie, skeleton, nhện, dịch chuyển Enderman, slime tấn công, Wither bắn, lừa, ghast, mực, phù thủy, đổi chiều của Enderman, bước chân trên đá, phá đá, cung, ngòi nổ và cánh rồng. Các bài thử này gọi đường phát của game với ID xác định. Riêng tiếng dân làng còn được kiểm tra từ entity trên máy chủ tích hợp.

Trong quá trình phát triển đã sửa hai lỗi của bộ điều khiển thử nghiệm khi rời thế giới và truy cập kích thước GUI qua lớp chưa remap. Trong một lần thử offline thiếu tệp, máy chủ tích hợp chưa gửi sự kiện dân làng trước khi hết thời gian chờ. Đã chạy lại với tùy chọn tự tạm dừng khi cửa sổ mất tiêu điểm được tắt trong môi trường thử nghiệm. Môi trường thử nghiệm có cảnh báo về launcher profile, đọc ảnh và kết nối Realms. Các cảnh báo khởi động này không chặn bài thử.

## Hồi quy năm tính năng cũ

So với source 1.0.0, chỉ ba tệp Java cũ được bổ sung tích hợp âm thanh, gồm Essentials, Settings và EnhancementsScreen. Các lớp mới tách riêng. Trên 1.0.1, bộ thử cũ chạy lại 30 kiểm tra trong game khi âm thanh đã sẵn sàng.

- Cấu hình đã lưu được nạp lại. Auto Jump nhận đúng vật cản cao một block và chặn nhảy lặp. Kiểm tra đường bằng, trần thấp, slab, cầu thang, hàng rào, vực khi chạy, nước, thang, cưỡi, bay, sneak và nhảy tay.
- Kiểm tra trạng thái khi di chuyển section, bỏ kết quả occlusion âm đã cũ và chấp nhận kết quả tiếp theo. Dựng lại display list cho kính và nước, sau đó dọn cả bốn pass khi section trống.
- F3 trả đúng tọa độ block và chunk âm, hướng Bắc, trạng thái tắt và chế độ extended.
- Đọc lại lightmap OpenGL ban ngày và ban đêm. 0% trùng bản gốc, ô sáng 0/0 được giữ nguyên ở 0%, 20% và 100%, còn vùng trung gian sáng đuốc tăng đúng thứ tự.

## Thời gian khung hình

Mỗi lượt làm nóng 100 khung rồi đo 200 khung trong cùng thế giới, giữ tính năng âm thanh bật. Đơn vị mili giây. Phép thử chỉ thay công tắc FPS Optimization.

| Lượt | FPS Optimization | Trung vị | P95 |
| --- | --- | ---: | ---: |
| 1 | ON | 48.38 | 68.92 |
| 2 | OFF | 58.75 | 87.52 |
| 3 | OFF | 68.21 | 92.79 |
| 4 | ON | 68.72 | 100.46 |

Kết quả chịu ảnh hưởng của dựng hình bằng CPU và các tiến trình kiểm thử khác. Chưa có phép đo riêng chi phí âm thanh hoặc mức tăng FPS trên Pentium G4560 và RX 550.

## Giới hạn

- Chưa chạy trên Windows 11, loa vật lý, thiết bị AMD của người dùng, server nhiều người hoặc mọi tổ hợp resource pack. Đã đo tín hiệu số của OpenAL. Chưa nghe từng mob bằng tai hoặc quan sát mọi sự kiện xuất hiện tự nhiên trong lúc chơi.
- Tài nguyên gốc của BTW được kiểm tra từ bản CE đang cài. Tải từ Mojang chỉ khôi phục phần vanilla. Nếu JAR CE hỏng, cần khôi phục bản CE hợp lệ. Tệp Ogg tùy chỉnh qua resource manager được kiểm tra tối đa 8 MiB mỗi tệp. Tệp trong cache riêng phải khớp SHA-1 của Mojang.
- Các hiệu ứng chưa có dữ liệu có thể im lặng đến khi đăng ký xong. Lỗi mạng kéo dài có thể dừng lượt tải sớm. Dùng Repair khi có mạng lại. Nếu một tệp bị thay đổi giữa phiên, dùng Reload hoặc Repair để quét lại.
- Đã thử lỗi trạng thái renderer có kiểm soát. Chưa tái hiện chính xác cảnh mất block trên máy người dùng, mọi tốc độ xoay góc nhìn hoặc mọi điều kiện địa hình của Auto Jump.
