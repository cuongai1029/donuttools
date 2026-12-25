# GambleKeybind (Fabric, Minecraft 26.1.2)

Mod phía client với ba phím:

- F6: chọn Trái (`selectedSide = 1`)
- F7: chọn Phải (`selectedSide = 2`)
- F8: về Ngẫu nhiên (`selectedSide = 0`)

Mod chỉ lưu một biến cục bộ: không hiện giao diện/tin nhắn, không gửi gói tin, không đổi kết quả trên server.

## Build trên máy (Windows)

1. Cài JDK 25.
2. Cài Gradle 9.5.1 và thêm thư mục `bin` vào PATH.
3. Chạy `build.bat` (hoặc `gradle build`). Lần đầu cần Internet để tải Minecraft và thư viện.
4. Lấy `build/libs/gamblekeybind-1.0.0.jar`.

Muốn có `gradlew`: chạy `gradle wrapper` một lần trong thư mục này.

## Build bằng GitHub Actions (không cần cài gì)

Đưa toàn bộ nội dung thư mục này (kể cả `.github`) lên một repository, mở tab Actions, chạy `build`, rồi tải artifact `GambleKeybind` (giải nén để lấy jar).

## Cài vào game

Cần Fabric Loader 0.19.3 trở lên và Fabric API cho 26.1.2. Chép jar và Fabric API vào thư mục `mods`.
