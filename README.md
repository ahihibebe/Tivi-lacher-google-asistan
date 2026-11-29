<p align="center">
  <img src="app/src/main/res/drawable-nodpi/banner.png" width="460" alt="VietLauncher Banner" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android%20TV-minSdk%2024%20|%20targetSdk%2036-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android TV" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin & Compose" />
  <img src="https://img.shields.io/badge/Package-com.vietlaucher.tt-0A84FF?style=flat-square" alt="Package" />
  <img src="https://img.shields.io/badge/Version-3.0.2-FF9F0A?style=flat-square" alt="Version 3.0.2" />
</p>

# VietLauncher – Android TV Home

Launcher Android TV gọn nhẹ viết bằng **Kotlin + Jetpack Compose (MVVM)**, hỗ trợ **Tiếng Việt / English**, tối ưu điều khiển bằng remote D-pad, chuột bay và cảm ứng.

## Tính năng chính

- **Giao diện & Cá nhân hóa:** 3 theme (`macOS`, `Tulip Xanh`, `Tulip Tím` Liquid Glass), tùy chỉnh font/độ trong suốt nền, gửi ảnh từ điện thoại qua **QR + HTTP server nội bộ**.
- **Widget trang chủ:**
  - Đồng hồ 24h, lịch dương & **âm lịch Việt Nam**, nhắc ngày lễ và ngày âm (`Nay 14, Mai là Rằm`, `Nay 30, Mai Mùng Một`).
  - **Thời tiết** theo tỉnh/thành – phường/xã (`Open-Meteo`), tự co giãn gọn theo các widget đang bật.
  - **CẢM BIẾN** nhiệt độ & độ ẩm (đọc trực tiếp `content://sei.sensor.provider/` trên FPT Play Box S, `SensorManager`, `sysfs` hoặc dữ liệu web).
  - Theo dõi **RAM** & **Bộ nhớ**, **Now Playing**, kết nối Wi-Fi/LAN và USB.
- **TV, Ứng dụng & Tiện ích:**
  - Khung **Watch TV** (2 kênh mở nhanh FPT Play), **Dock** (`Apps`, `Vừa mở`, `Dùng nhiều`), sắp xếp/ẩn/gỡ ứng dụng.
  - Trình phát nhạc & trình chiếu ảnh từ bộ nhớ trong / USB, tìm kiếm giọng nói và đọc bảng giá (Vàng, Cà phê, Tiêu, Xăng dầu).
  - Nút **Chế độ chờ (Standby)**, gán phím remote và đặt launcher mặc định qua **ADB nội bộ** (`5555`).

## Tải APK & Build

- **GitHub Releases** *(bên phải trang chính repo)*: tải trực tiếp file `.apk` bản Release.
- **GitHub Actions → Artifacts**: tải file `.zip` chứa APK Release & Debug của từng lần chạy.
- **Keystore cố định:** APK được ký đồng nhất từ `debug.keystore.base64` / `gradle/signing-key.b64` để cài đè, cập nhật trực tiếp mà không mất dữ liệu.

```bash
# Build cục bộ (Android SDK 36, Java 17+)
gradle assembleRelease
gradle assembleDebug

# Đặt làm launcher mặc định qua ADB
adb shell cmd package set-home-activity com.vietlaucher.tt/vn.launcher.tv.MainActivity
```
