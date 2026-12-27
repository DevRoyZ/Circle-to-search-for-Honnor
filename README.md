# Gesture Search Rebuilt 0.1
Dự án Android Java độc lập, package vn.gesture.rebuilt. Có thể cài cùng bản gốc; chỉ bật một thanh overlay tại một thời điểm.

## Build
GitHub Actions > Build Android APK > Run workflow. Download artifact GestureSearch-Rebuilt-APK and extract the APK.
Java 17, SDK 35, Gradle 8.9, AGP 8.7.3.

## Thiết kế
WindowManager overlay có width/height trùng với View thực tế; khi thanh thu ngắn cập nhật chiều rộng cửa sổ. Góc bo có thể vẫn chặn thao tác bên dưới do Android. Offset tính theo vùng cửa sổ hệ thống.
Circle to Search qua ACTION_ASSIST chỉ là thử nghiệm, không đảm bảo mở đúng tính năng Google/OEM. Gemini ưu tiên mở ứng dụng. Chưa tái tạo được ẩn theo bàn phím/toàn màn hình, prewarm, phiên VoiceInteraction riêng và giao diện 1:1. Chưa kiểm thử Android thực tế.
