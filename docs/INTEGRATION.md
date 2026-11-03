# Tích hợp thử vào Eden Android

1. Clone Eden chính thức kèm submodule: `git clone --recursive https://git.eden-emu.dev/eden-emu/eden.git`.
2. Chạy `python3 tools/apply_to_eden.py /path/to/eden` để xem diff và xác minh các điểm neo.
3. Chạy `python3 tools/apply_to_eden.py /path/to/eden --apply` để chép hai file Kotlin và patch `EmulationActivity.kt`; bản gốc được sao lưu `.kt.x9d.bak`.
4. Biên dịch tại `eden/src/android` với `./gradlew assembleRelWithDebInfo` (JDK 17, Android SDK, NDK 27+, CMake 3.22.1+).
5. Nếu upstream thay đổi và patch báo không khớp: dừng và sửa theo phiên bản source, không thay chuỗi đoán mò.

Mã nguồn này không cài key, firmware hoặc trò chơi. Đây là phần khuyến nghị nhiệt/FPS, chưa phải cải tiến hiệu năng lõi máy ảo.
