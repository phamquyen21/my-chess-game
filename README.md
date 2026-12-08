# Aurum Chess — Game Cờ Vua 2D (Java Swing)

**Aurum Chess** là game cờ vua 2 người chơi trên cùng một máy, được viết hoàn toàn bằng **Java 17 (Swing / Graphics2D)** và không phụ thuộc bất kỳ thư viện ngoài nào. Quân cờ, bàn cờ và hiệu ứng âm thanh đều được dựng trực tiếp bằng code nên có thể tải về và chạy ngay.

| Chọn quân & gợi ý | Ăn quân | Chiếu |
|---|---|---|
| ![](docs/screenshots/01-select.png) | ![](docs/screenshots/02-capture.png) | ![](docs/screenshots/03-check.png) |
| **Phong cấp** | **Chiếu hết** | **Nhập thành** |
| ![](docs/screenshots/04-promotion.png) | ![](docs/screenshots/05-checkmate.png) | ![](docs/screenshots/06-castling.png) |

## Tính năng nổi bật

- **Đầy đủ luật cờ vua chuẩn:** Nhập thành, bắt tốt qua đường (en passant), phong cấp, chiếu, chiếu hết và các trường hợp hòa cờ (hết nước đi, lặp thế cờ 3 lần, luật 50 nước, không đủ quân chiếu hết).
- **Trực quan & mượt mà:** Gợi ý nước đi hợp lệ, lịch sử nước đi chuẩn ký hiệu SAN, hiệu ứng chuyển động 60 FPS, âm thanh sống động và 4 giao diện (theme) bàn cờ.
- **Tiện ích đầy đủ:** Hỗ trợ đi lại (**Undo**), lật bàn cờ, bật/tắt âm thanh, chơi ván mới hoặc khởi động lại nhanh.

---


## Hướng dẫn sử dụng

| Thao tác | Cách thực hiện |
|---|---|
| **Đi quân** | Click chọn quân cờ rồi click vào ô đích, hoặc **kéo - thả** quân cờ |
| **Bỏ chọn quân** | Click lại quân đang chọn, click chuột phải hoặc nhấn `Esc` |
| **Phong cấp** | Đưa Tốt đến hàng cuối bàn cờ và chọn quân muốn phong trong bảng hiện ra |
| **Đi lại (Undo)** | Nhấn nút **Undo**, tổ hợp `Ctrl + Z` hoặc phím mũi tên `←` |
| **Ván mới** | Nhấn nút **New Game** hoặc `Ctrl + N` (đặt tên người chơi, đổi màu bàn cờ...) |
| **Chơi lại từ đầu** | Nhấn nút **Restart** hoặc `Ctrl + R` |
| **Lật bàn cờ** | Nhấn phím `F` |
| **Bật / Tắt âm thanh** | Nhấn phím `M` |

---

## Cấu trúc thư mục chính

```text
├── src/          Mã nguồn chính (main, model, logic, controller, ui, graphics, animation, audio)
├── test/         Bộ test tự động kiểm tra luật cờ
├── resources/    Thư mục chứa ảnh/âm thanh tùy chỉnh (tùy chọn)
├── docs/         Ảnh chụp màn hình và sơ đồ UML thiết kế hệ thống
├── run.bat/.sh   Script biên dịch và chạy nhanh game
└── test.bat/.sh  Script chạy kiểm thử
```

## Yêu cầu hệ thống

- **Java JDK 17** trở lên.

---

## Cách cài đặt & chạy game

### Cách 1: Chạy trực tiếp (không cần IDE)

Mở terminal / Command Prompt tại thư mục gốc của project:

- **Windows:**
  ```bat
  run.bat
  ```
- **macOS / Linux:**
  ```bash
  ./run.sh
  ```

*(Để chạy bộ kiểm thử tự động: dùng `test.bat` trên Windows hoặc `./test.sh` trên macOS/Linux).*

### Cách 2: Chạy bằng IntelliJ IDEA

1. Mở IntelliJ IDEA → chọn **File → Open...** và trỏ tới thư mục project.
2. Đảm bảo Project SDK đang chọn **JDK 17+**.
3. Chọn cấu hình **Aurum Chess** ở góc trên bên phải (hoặc mở `src/main/Main.java`) và nhấn **Run (▶)**.

---