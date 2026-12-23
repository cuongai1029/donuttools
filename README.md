# DonutTools (Fabric 26.1.2)

Mod client gồm: **Spending Safety** (cảnh báo /pay và mua đồ đắt), **menu đẹp có animation**, và **20 mini game** trong Tools.

## Build
Cần Java 25 và Gradle 9.4 trở lên.

    gradle build

File jar nằm trong `build/libs/` (bỏ file `-sources`). Bỏ vào `mods/` cùng Fabric API 26.1.2.

Không muốn cài gì: đưa toàn bộ thư mục này lên một repo GitHub, mở tab Actions, chờ chạy xong rồi tải jar ở mục Artifacts.

## Dùng
- Phím **Right Shift** hoặc lệnh `/dt` mở menu.
- Tab **Safety**: bật/tắt, giới hạn mua / pay, thời gian chờ Confirm.
- Tab **Tools > Mini Games**: chọn game > thêm người chơi (gõ tên, hoặc người chơi gõ `!join <IGN>` trong chat) > chọn prize (Item/Money) > Start.
- Tab **Style**: đổi màu chủ đạo, bật/tắt hạt nền.
- Lệnh: `/dtsafe`, `/dtsafe buy 50m`, `/dtsafe pay 100m`, `/dtsafe delay 5`, `/dtsafe on|off`.

## 20 mini game
Tug of War, Horse Race, Duck Derby, Rocket Race, Snail Marathon, Battle Royale, Hot Potato, Musical Chairs,
Red Light Green Light, Floor is Lava, Dice Duel, Coin Flip, Rock Paper Scissors, Arm Wrestling, Sumo Ring,
Plinko, Lucky Slots, High Card, Lucky Number, Treasure Hunt.

Logic game nằm trong `com.mrdon.donuttools.games` (thuần Java, không phụ thuộc Minecraft).
