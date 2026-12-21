# Kiểm thử menu trong game

Chỉ dành cho thư mục game thử nghiệm tách biệt với màn hình từ 2560×1440. Tiện ích này tự đổi kích thước, tỉ lệ GUI, chất lượng, thay nền và thoát game. Nó không thuộc bản cài đặt. Không dùng trong thư mục chơi chính.

1. Trên Linux với JDK 17, chạy `./gradlew clean build` rồi `bash tools/menu-test/build.sh` tại gốc dự án.
2. Chép `build/menu-test/clarity-menu-probe.jar` vào mods của môi trường thử riêng đã có BTW CE 3.1.1 cùng JAR Essentials 1.2.0. Để menu Deluxe bật. Khởi động như thường lệ. Không bấm vào menu trong khi thử.
3. Cần đủ 32 dòng `QA bounds PASS` rồi `QA matrix done`, không có AssertionError. So sánh với `docs/clarity/matrix.txt`. Test kiểm tra số nút, vùng bấm, tọa độ và giao nhau. Cần xem ảnh riêng để đánh giá font và hiệu ứng.
4. Gỡ JAR thử khỏi mods sau khi kết thúc. Không phát hành JAR này.
