# Thiết kế X9D (thử nghiệm)

- Eden giữ nguyên lõi Switch C++/Vulkan; phần X9D bằng Kotlin đọc thermal status, low-memory và FPS.
- Poll 10 giây, bỏ qua FPS thấp trong 60 giây đầu hoặc lúc shader compilation.
- Stable = 0,5x; Balanced = 0,75x; Quality = 1,0x **chỉ là cấu hình khuyến nghị**, chưa được nối vào renderer.
- Khi nóng, thiếu RAM hoặc FPS thấp liên tục, khuyến nghị Stable cho lượt chơi tiếp theo; không tự đổi trong game.
- Thử nghiệm thực tế trên HONOR X9d: cùng game, driver, độ phân giải, save; chạy 3 lần, trên 20 phút; so FPS trung bình, p95 frametime, thermal và crash.
- Không tuyên bố hiệu năng cao hơn Eden trước khi đo đạc và đối chiếu.
