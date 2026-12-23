# DonutTools (Fabric 1.21.4)

Mod client gồm: **Spending Safety** (cảnh báo /pay và mua đồ đắt), **menu đẹp có animation**, và **20 mini game** trong Tools.

## Build
Cần Java 21 và Gradle 8.11+ (hoặc copy `gradlew` + thư mục `gradle/` từ Fabric example mod).

    gradle wrapper --gradle-version 8.12
    ./gradlew build

File jar nằm ở `build/libs/donuttools-safety-1.0.0.jar` (bỏ file `-sources`). Bỏ vào `mods/` cùng Fabric API.
Nếu Gradle báo không tìm thấy `fabric_version`, mở https://fabricmc.net/develop và sửa `gradle.properties`.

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
