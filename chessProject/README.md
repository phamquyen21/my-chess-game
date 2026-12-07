# Game Cờ Vua Quốc Tế (Java OOP)

Dự án bài tập môn Lập trình Hướng đối tượng (OOP) xây dựng trò chơi Cờ Vua bằng **Java 21** và **Java Swing** thuần (không sử dụng thư viện ngoài).

## Tính năng chính
- **Giao diện Tiếng Việt** trực quan trên 1 cửa sổ: vẽ bàn cờ & quân cờ bằng `Graphics2D`, gợi ý nước đi hợp lệ, cảnh báo đỏ khi Vua bị chiếu, bảng lịch sử nước đi và nút **Đi lại (Undo)**.
- **2 chế độ chơi**:
  - **Chơi 2 Người**: Luân phiên đi quân trên cùng một máy.
  - **Đấu với Máy (AI Local)**: Người chơi cầm quân Trắng, Máy cầm quân Đen sử dụng thuật toán tham lam ưu tiên ăn quân giá trị cao nhất.
- **Luật cờ vua**:
  - Di chuyển chuẩn 6 loại quân (`King`, `Queen`, `Rook`, `Bishop`, `Knight`, `Pawn`), chặn các nước đi tự làm Vua bị chiếu.
  - Phát hiện **Chiếu**, **Chiếu hết (Checkmate)** và **Hòa cờ hết nước đi (Stalemate)**.
  - Hỗ trợ **Nhập thành** (cánh Vua & cánh Hậu) và **Phong cấp Tốt** (chọn Hậu, Xe, Tượng, Mã).

## Cấu trúc thư mục
```text
src/
└── chess/
    ├── Main.java                 # Điểm khởi chạy chương trình
    ├── model/                    # Xử lý dữ liệu, luật cờ và AI (OOP)
    │   ├── Piece.java            # Lớp trừu tượng quân cờ
    │   ├── King.java, Queen.java, Rook.java, Bishop.java, Knight.java, Pawn.java
    │   ├── PieceColor.java, PieceType.java, GameState.java
    │   ├── Move.java             # Thông tin một nước đi
    │   ├── Board.java            # Bàn cờ 8x8 và kiểm tra luật hợp lệ
    │   ├── SimpleAI.java         # AI tham lam đơn giản
    │   └── Game.java             # Quản lý lượt đi, lịch sử và Đi lại (Undo)
    └── ui/                       # Giao diện người dùng Java Swing
        ├── BoardPanel.java       # Vẽ bàn cờ, quân cờ và xử lý chuột
        └── ChessFrame.java       # Cửa sổ chính và bảng điều khiển
```

## Hướng dẫn chạy và biên dịch

Yêu cầu: **Java (JRE hoặc JDK) 17 trở lên** (đã kiểm thử trên **JDK 21**).

### Cách 1: Chạy trực tiếp file `ChessGame.jar` (Khuyên dùng)

Nếu chỉ muốn mở trò chơi mà không cần biên dịch mã nguồn:
- **Click đúp** trực tiếp vào file `ChessGame.jar` tại thư mục gốc dự án; **hoặc**
- Mở Terminal / PowerShell tại thư mục chứa file `ChessGame.jar` và chạy:

```powershell
java -jar ChessGame.jar
```

### Cách 2: Tự biên dịch từ mã nguồn và đóng gói `.jar`

> **Lưu ý:** Phải mở Terminal / PowerShell tại **thư mục gốc dự án** (thư mục chứa `src/`), không chạy `javac` trực tiếp bên trong `src/chess/`.

```powershell
# 1. Biên dịch mã nguồn ra thư mục out (tương thích Java 17+)
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/chess/Main.java

# 2. Chạy trò chơi từ thư mục out
java -cp out chess.Main

# 3. Đóng gói thành file ChessGame.jar độc lập để chia sẻ cho người khác
jar cfe ChessGame.jar chess.Main -C out .
# (Trên Windows nếu chưa thêm thư mục JDK\bin vào PATH, dùng lệnh tương đương sau):
java -m jdk.jartool/sun.tools.jar.Main cfe ChessGame.jar chess.Main -C out .
```
