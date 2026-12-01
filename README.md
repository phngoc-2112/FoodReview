# FoodReview

Ứng dụng Android giúp lưu và khám phá thông tin nhà hàng, món ăn và đánh giá.
Dữ liệu được lưu cục bộ trên thiết bị bằng Room.

## Tính năng

- Xem danh sách nhà hàng; tìm kiếm theo tên, địa chỉ hoặc món ăn.
- Lọc theo loại món và danh sách yêu thích; sắp xếp theo gợi ý, tên hoặc thời gian thêm.
- Thêm nhà hàng với địa chỉ, số điện thoại, khu vực và giờ mở cửa.
- Xem chi tiết quán, món ăn, giá và điểm đánh giá trung bình.
- Lưu yêu thích và viết đánh giá từ 1 đến 5 sao.
- Thêm dữ liệu mẫu để trải nghiệm nhanh.

## Công nghệ

- Java, AndroidX, Material Components và ViewBinding.
- Navigation, Lifecycle ViewModel/LiveData và RecyclerView.
- Room cho cơ sở dữ liệu cục bộ.
- Gradle Wrapper 9.6.0 và Android Gradle Plugin 9.5.3.

## Yêu cầu

- Android Studio và Android SDK Platform 37.
- JDK 25 (được cấu hình trong Gradle toolchain của dự án).
- Thiết bị hoặc emulator chạy Android 13 trở lên (API 33+).

## Chạy dự án

Clone repository và mở thư mục dự án bằng Android Studio:

```bash
git clone https://github.com/phngoc-2112/FoodReview.git
cd FoodReview
```

Đồng bộ Gradle rồi chạy cấu hình `app` trên emulator hoặc thiết bị Android.

Trên Windows, build APK debug và chạy unit test bằng:

```powershell
./gradlew.bat assembleDebug
./gradlew.bat test
```

Trên macOS/Linux, dùng `./gradlew assembleDebug` và `./gradlew test`.

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`.
