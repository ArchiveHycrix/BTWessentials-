# Danh mục âm thanh 1.0.1

## Vì sao dân làng im tiếng

Bản CE 3.1.1 được kiểm tra có thư mục `assets/btw/sound/entity/villager/` trong JAR. Hai tệp priest_infuse và một tệp priest_level phục vụ nội dung riêng của linh mục. Nhóm sự kiện âm thanh đăng ký trực tiếp ở đây là `btw:entity.villager.priest_infuse`. Dân làng thông thường gọi `mob.villager.idle`, `haggle`, `hit`, `death`, `yes` và `no` với 17 biến thể. Phần âm thanh chung cần tài nguyên vanilla.

Khi mở game trực tiếp, SoundManager.loadSounds quét tệp dưới `<assetsDir>/sound/`. Sau đó API của BTW bổ sung các hiệu ứng riêng. Trong pack, tên logic tương ứng là `assets/minecraft/sound/mob/villager/idle1.ogg`. Một tệp trong pack có thể đọc được nhưng chưa có tên trong SoundPool. Ngược lại, một đăng ký cũng có thể trỏ đến tài nguyên hỏng. Trong lần khởi động thử với thư mục asset trống, game có 34 âm BTW cần kiểm tra và chưa có 354 âm legacy trong danh mục. Tình huống này tái hiện hiện tượng thiếu giọng dân làng. Đường dẫn thực tế trên máy người chơi phụ thuộc lệnh khởi động.

## Đường đi của âm thanh

1. Entity hoặc sự kiện game chọn ID. Ví dụ FarmerVillagerEntity phát `mob.villager.idle`. Máy chủ tích hợp chuyển sự kiện đến client với vị trí, âm lượng và cao độ.
2. Khi SoundManager.onResourceManagerReload hoàn tất, addon kiểm tra pool hiệu ứng bằng URL `mcsounddomain` của CE. Các tệp có sẵn qua resource manager được ưu tiên. Biến thể tùy chỉnh được kiểm tra cấu trúc Ogg, nhận dạng Vorbis và CRC từng trang.
3. Với phần thiếu, luồng nền kiểm tra cache trong gameDir, `sound/`, `virtual/legacy/sound/`, `minecraft/sound/` và kho `objects/` theo hash. Bản gốc phải khớp kích thước và SHA-1. Chỉ dữ liệu thiếu mới được tải khi được phép. Lượt tải dùng tối đa bốn luồng tạm, tối đa ba lần thử mỗi tệp, timeout kết nối 6 giây và đọc 12 giây. Lỗi mất kết nối có thể dừng sớm. Tệp tạm .part được kiểm tra trước khi đổi tên.
4. Client cập nhật map của SoundPool theo nhóm và khóa đánh số. Ví dụ `mob/cow/say2.ogg` phục vụ cả `mob.cow.say` và `mob.cow.say2`. Game chọn biến thể ngẫu nhiên và dùng Paulscode, codec OGG và OpenAL như cũ. Addon không phát chồng một bản nữa, không thay đổi AI, không quét liên tục trong thế giới.
5. Khi tắt hoặc reload, addon hoàn tác các mục do nó thêm hoặc thay tạm. Mỗi lần CE tạo lại danh sách âm thanh, addon kiểm tra lại sau CE. Các luồng tải cũ ngừng cung cấp kết quả khi đổi lượt.

## Phạm vi

Có **319 biến thể mob** và **35 hiệu ứng dùng chung** trong chỉ mục Mojang đã chọn. **34 tệp riêng của BTW** được đọc từ CE hoặc pack. Các số dưới đây là số tệp, không phải số mob. Ghép tiền tố và tên bằng dấu chấm để có ID sự kiện. Tên gốc, SHA-1 và kích thước nằm trong [legacy.tsv](../src/main/resources/archive_essentials/legacy.tsv). Các tệp CE nằm trong [native.txt](../src/main/resources/archive_essentials/native.txt).

| Tiền tố | Sự kiện và số biến thể | Tổng |
| --- | --- | ---: |
| `mob.villager` | `death` ×1, `haggle` ×3, `hit` ×4, `idle` ×3, `no` ×3, `yes` ×3 | 17 |
| `mob.bat` | `death` ×1, `hurt` ×4, `idle` ×4, `takeoff` ×1 | 10 |
| `mob.blaze` | `breathe` ×4, `death` ×1, `hit` ×4 | 9 |
| `mob.cat` | `hitt` ×3, `meow` ×4, `purr` ×3, `purreow` ×2 | 12 |
| `mob.chicken` | `hurt` ×2, `say` ×3 | 5 |
| `mob.cow` | `hurt` ×3, `say` ×4, `step` ×4 | 11 |
| `mob.creeper` | `death` ×1, `say` ×4 | 5 |
| `mob.enderdragon` | `end` ×1, `growl` ×4, `hit` ×4, `wings` ×6 | 15 |
| `mob.endermen` | `death` ×1, `hit` ×4, `idle` ×5, `portal` ×2, `scream` ×4, `stare` ×1 | 17 |
| `mob.ghast` | `affectionate_scream` ×1, `charge` ×1, `death` ×1, `fireball` ×1, `moan` ×7, `scream` ×5 | 16 |
| `mob.horse` | `angry` ×1, `armor` ×1, `breathe` ×3, `death` ×1, `gallop` ×4, `hit` ×4, `idle` ×3, `jump` ×1, `land` ×1, `leather` ×1, `soft` ×6, `wood` ×6 | 32 |
| `mob.horse.donkey` | `angry` ×2, `death` ×1, `hit` ×3, `idle` ×3 | 9 |
| `mob.horse.skeleton` | `death` ×1, `hit` ×4, `idle` ×3 | 8 |
| `mob.horse.zombie` | `death` ×1, `hit` ×4, `idle` ×3 | 8 |
| `mob.irongolem` | `death` ×1, `hit` ×4, `throw` ×1, `walk` ×4 | 10 |
| `mob.magmacube` | `big` ×4, `small` ×5 | 9 |
| `mob.pig` | `death` ×1, `say` ×3, `step` ×5 | 9 |
| `mob.sheep` | `say` ×3, `shear` ×1, `step` ×5 | 9 |
| `mob.silverfish` | `hit` ×3, `kill` ×1, `say` ×4, `step` ×4 | 12 |
| `mob.skeleton` | `death` ×1, `hurt` ×4, `say` ×3, `step` ×4 | 12 |
| `mob.slime` | `attack` ×2, `big` ×4, `small` ×5 | 11 |
| `mob.spider` | `death` ×1, `say` ×4, `step` ×4 | 9 |
| `mob.wither` | `death` ×1, `hurt` ×4, `idle` ×4, `shoot` ×1, `spawn` ×1 | 11 |
| `mob.wolf` | `bark` ×3, `death` ×1, `growl` ×3, `howl` ×2, `hurt` ×3, `panting` ×1, `shake` ×1, `step` ×5, `whine` ×1 | 20 |
| `mob.zombie` | `death` ×1, `hurt` ×2, `infect` ×1, `metal` ×3, `remedy` ×1, `say` ×3, `step` ×5, `unfect` ×1, `wood` ×4, `woodbreak` ×1 | 22 |
| `mob.zombiepig` | `zpig` ×4, `zpigangry` ×4, `zpigdeath` ×1, `zpighurt` ×2 | 11 |
| `ambient.weather` | `thunder` ×3 | 3 |
| `damage` | `fallbig` ×1, `fallsmall` ×1, `hit` ×3 | 5 |
| `fire` | `fire` ×1 | 1 |
| `liquid` | `splash` ×2, `swim` ×4 | 6 |
| `portal` | `portal` ×1 | 1 |
| `random` | `anvil_land` ×1, `bow` ×1, `bowhit` ×4, `break` ×1, `classic_hurt` ×1, `eat` ×3, `explode` ×4, `fizz` ×1, `fuse` ×1, `levelup` ×1, `pop` ×1 | 19 |
| `btw:entity.enderman` | `change_dimension` ×2 | 2 |
| `btw:entity.squid` | `death` ×3, `hurt` ×4, `idle` ×5 | 12 |
| `btw:entity.villager` | `priest_infuse` ×2 | 2 |
| `btw:entity.witch` | `death` ×3, `drink` ×4, `hurt` ×3, `idle` ×5, `throw` ×3 | 18 |

## Trường hợp dùng chung

- Mooshroom dùng nhóm cow, cave spider dùng spider. Mule dùng nhóm donkey. Ocelot và mèo dùng cat. Zombie Pigman dùng zombiepig. Các biến thể sói của BTW có thể dùng wolf. Các biến thể ngựa zombie và skeleton giữ ID của ngựa khi game gọi chúng.
- CE có lệnh gọi cụ thể `mob.wolf.howl1`, `mob.cow.say2` và `mob.cow.say4`. Hai tên thiếu ánh xạ được nối với âm cùng phiên bản khi khóa chưa có sẵn. `mob.villager.hurt` dùng nhóm `mob.villager.hit`. `mob.ghast.affectionate scream` dùng `mob.ghast.affectionate_scream`.
- Squid và witch có âm riêng của BTW. Enderman có thêm hiệu ứng đổi chiều không gian. Không tự tạo sự kiện cho entity im lặng. Không thêm tiếng từ phiên bản mới hoặc đổi hành vi để ép mob phát tiếng.
- Hiệu ứng dùng chung phục vụ các thao tác như bắn cung, nổ, tiếp nước và rơi. Nhạc, đĩa nhạc và nhóm bước chân hay phá khối riêng của BTW tiếp tục qua hệ thống gốc.
