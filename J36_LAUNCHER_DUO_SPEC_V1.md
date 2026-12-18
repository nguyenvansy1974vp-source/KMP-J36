# J36 Launcher Duo — v1

Mục tiêu: tạo HAI APK độc lập cho J36 Ultra Plus, ưu tiên Android 5.1 (API 22), màn hình ngang 3.5 inch.

## APK A — Retro Gaming Launcher
- Giao diện retro tối, điểm nhấn đỏ/tím theo ảnh GarlicOS 1.2.0 người dùng cung cấp.
- Trang chính: Recent, Favorites, Consoles, RetroArch.
- Thư viện game dạng thẻ bìa; lọc theo hệ máy; đánh dấu yêu thích.
- Quét ROM trong thư mục do người dùng chọn trên thẻ SD.
- Mở game bằng ứng dụng giả lập đã cài; không đóng gói ROM, BIOS hoặc ứng dụng giả lập có bản quyền.
- Có hướng dẫn nút điều khiển; phím vật lý cần kiểm thử trên J36 thật.

## APK B — Android App Grid Launcher
- Màn hình nền đen, biểu tượng ứng dụng dạng lưới như ảnh tham chiếu thứ hai.
- Trang Platform / Widgets / Apps / Settings.
- Mở ứng dụng đã cài; sắp xếp tên ứng dụng; hỗ trợ màn hình ngang và biểu tượng lớn.
- Có thể đặt làm Home mặc định nếu Android 5.1 cho phép.

## Tương thích và lưu trữ
- minSdkVersion 22 (Android 5.1); không khẳng định tương thích trước khi build và thử trên máy.
- Thiết kế cho màn hình nhỏ 3.5 inch, landscape.
- Dữ liệu ROM, ảnh bìa và cấu hình ưu tiên lưu trên thẻ SD khi Android cấp quyền.
- APK vẫn cần cài một phần vào bộ nhớ trong.

## Giới hạn
- Đây là launcher, không phải hệ điều hành GarlicOS/ArkOS và không thay đổi firmware.
- Không thể bảo đảm mọi phím cứng hoạt động nếu chưa đo keycode trên J36.
- Chưa phải APK đã build; cần hoàn thiện mã nguồn, chạy build CI và thử cài thực tế.
