# X9D Switch Android — experimental fork integration

**Mục tiêu:** nghiên cứu bản Android dựa trên [Eden](https://git.eden-emu.dev/eden-emu/eden) với mô-đun gợi ý cấu hình cho HONOR X9d (Snapdragon 6 Gen 4).

**Trạng thái hiện tại:** mô-đun chính sách Kotlin đã qua 10 bài kiểm thử logic trên máy phát triển; **chưa kiểm chứng APK hoặc hiệu năng game trên điện thoại**. Chưa có bằng chứng dự án chạy nhanh hơn Eden. Chế độ Stable / Balanced / Quality hiện chỉ là **khuyến nghị**, không tự thay đổi độ phân giải khi game đang chạy.

## Biên dịch bằng GitHub Actions

1. Mở tab **Actions** của repo này.
2. Chọn **Build X9D Switch Android (experimental)** → **Run workflow** (hoặc xem lượt chạy tự động khi push workflow).
3. Nếu thành công: mở workflow run → **Artifacts** → tải `X9D-Android-APK-experimental`.
4. Nếu lỗi: xem nhật ký chạy và artifact `X9D-build-diagnostics`.

Workflow dùng Ubuntu 24.04, JDK 17, NDK 27, CMake và tải source Eden từ chính repo upstream. Vì upstream thay đổi liên tục, bản build có thể hỏng và cần điều chỉnh patch. Không có APK đã được xác minh ở thời điểm commit này.

## Tài liệu / mã nguồn

- `src/org/yuzu/yuzu_emu/x9d/X9dPolicyEngine.kt`: chính sách nhiệt, RAM, FPS
- `src/org/yuzu/yuzu_emu/x9d/X9dSessionAdvisor.kt`: lấy thông tin Android
- `tools/apply_to_eden.py`: thử áp patch (mặc định dry-run), `--apply` để ghi
- `tests/PolicyTest.kt`: 10 bài kiểm thử logic
- `docs/DESIGN.md`: ý tưởng và phép thử benchmark

## An toàn và bản quyền

- Chỉ dùng game, firmware, key mà bạn có quyền sử dụng. Không đưa key hoặc game vào repo.
- Dự án áp dụng GPL-3.0-or-later, ghi nhận các tác giả Eden/Yuzu và tuân thủ các điều kiện phân phối.
- APK tự build có thể xung đột chữ ký/package với Eden đang cài; sao lưu dữ liệu game trước khi thử.
- Không ép xung, vô hiệu hoá bảo vệ nhiệt, hoặc đổi driver động.
