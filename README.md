# UTH Todo

Ứng dụng quản lý công việc cho sinh viên UTH, chia việc thành hai nhóm **Học tập** và **Cuộc sống**.
Đây là đồ án giữa kỳ môn Lập trình di động, gom lại các bài tập về nhà trong học kỳ thành một app hoàn chỉnh.

> Sinh viên thực hiện: **Huỳnh Quốc Bảo** – MSSV: **087205013569**
>
> Mã nguồn trên GitHub: https://github.com/quocbao5705/UTH-Todo

| | | | |
|---|---|---|---|
| ![](screenshots/01_onboarding.png) | ![](screenshots/02_login.png) | ![](screenshots/08_home.png) | ![](screenshots/09_list.png) |
| Giới thiệu | Đăng nhập | Trang chủ | Danh sách |
| ![](screenshots/10_detail.png) | ![](screenshots/11_add_task.png) | ![](screenshots/12_notifications.png) | ![](screenshots/13_settings.png) |
| Chi tiết | Thêm việc | Thông báo | Cài đặt |
| ![](screenshots/04_forgot_email.png) | ![](screenshots/05_forgot_otp.png) | ![](screenshots/06_forgot_confirm.png) | ![](screenshots/15_home_dark.png) |
| Quên mật khẩu 1/4 | Mã xác thực 2/4 | Xác nhận 4/4 | Chế độ tối |

Toàn bộ ảnh nằm trong thư mục [`screenshots/`](screenshots).

---

## 1. Chức năng

| Màn hình | Làm được gì |
|---|---|
| Splash, Giới thiệu | Logo, 3 trang giới thiệu, nút "Bỏ qua". Chỉ hiện lần đầu mở app. |
| Đăng nhập, Đăng ký | Đăng nhập bằng Google, Email/mật khẩu hoặc dùng thử chế độ khách. Sai thông tin thì báo lỗi, đúng thì báo thành công và vào Trang chủ. |
| Quên mật khẩu (4 màn) | Nhập email → nhập mã 5 số → đặt mật khẩu mới → màn Xác nhận hiển thị lại dữ liệu đã truyền từ 3 màn trước. |
| Xin quyền | Giải thích rồi mới xin quyền Thông báo và Máy ảnh (runtime permission), có nút "Để sau". |
| Trang chủ | Lời chào, tiến độ hôm nay (vòng %), 2 thẻ nhóm, danh sách việc hôm nay, tick hoàn thành ngay trên danh sách. |
| Danh sách | Tìm kiếm, lọc Tất cả / Học tập / Cuộc sống, chia "Cần làm" và "Đã xong", nhãn "Gấp" cho việc ưu tiên cao. |
| Chi tiết | Hạn chót, nhắc nhở, ghi chú, việc nhỏ (thêm / sửa / xóa / tick) kèm thanh tiến độ, đánh dấu hoàn thành, xóa có hỏi lại. |
| Thêm / Sửa | Tên, ghi chú, nhóm, chọn nhanh Hôm nay / Ngày mai / Tuần này, chọn ngày giờ, bật nhắc, mức ưu tiên. |
| Thông báo | Tự tạo từ công việc thật: sắp đến hạn, quá hạn, nhắc trước một ngày, khen khi xong nhiều việc. Đánh dấu đã đọc, xóa từng cái, có **empty view** khi trống. |
| Hồ sơ | Ảnh đại diện (chụp hoặc chọn từ thư viện), đổi tên, thống kê, biểu đồ tuần, đăng xuất. |
| Cài đặt | Sáng / Tối / Tự động, 4 màu chủ đạo, cỡ chữ, bật tắt nhắc việc, âm thanh, tổng kết mỗi ngày, xem kết quả gọi API gần nhất, đặt lại dữ liệu mẫu. |

Chạy nền:
- **Nhắc việc** bằng WorkManager: báo trước 15 phút so với hạn chót. Bấm vào thông báo sẽ mở thẳng màn Chi tiết.
- **Tổng kết mỗi ngày** lúc 20:00.
- **Cloud Messaging**: nhận thông báo đẩy gửi từ Firebase Console (chủ đề `uth_todo_all`).

## 2. Đối chiếu với bài tập về nhà

| Bài tập | Nằm ở đâu trong app |
|---|---|
| Navigation + OOP, mọi dữ liệu là class | `ui/navigation/Routes.kt` (route có kiểu), `domain/model/*` |
| Truyền dữ liệu giữa các màn (quên mật khẩu) | `Route.ForgotOtp(email)` → `ForgotNewPassword(email, otp)` → `ForgotConfirm(email, otp, password)` |
| Firebase Authentication: lỗi thì báo lỗi, thành công thì vào Home, Home → Profile | `data/auth/FirebaseAuthRepository.kt`, `LoginScreen.kt`, `ProfileScreen.kt` |
| Tích hợp các dịch vụ Firebase | Auth, Firestore, Storage, Cloud Messaging, Analytics, Crashlytics, Remote Config |
| Tuần 4: Home, List, Detail, Add theo MVVM, gọi API | `ui/screens/` (home, list, detail, edit), `data/remote/TaskApi.kt` |
| Màn Thông báo MVVM có empty view | `ui/screens/notifications/*` |
| Xin quyền lúc chạy | `ui/screens/permissions/PermissionsScreen.kt`, quyền máy ảnh trong Hồ sơ |

## 3. Công nghệ

- Kotlin, Jetpack Compose, Material 3
- Navigation Compose với route có kiểu (`@Serializable`)
- MVVM: `ViewModel` + `StateFlow`, giao diện chỉ đọc trạng thái và gửi sự kiện
- Retrofit + Kotlinx Serialization + OkHttp (gọi mock API của thầy)
- DataStore (cài đặt), WorkManager (nhắc việc), Coil (ảnh đại diện)
- Credential Manager (đăng nhập Google)
- Firebase: Authentication, Cloud Firestore, Storage, Cloud Messaging, Analytics, Crashlytics, Remote Config
- JUnit cho unit test

## 4. Cấu trúc thư mục

```
app/src/main/java/com/example/uthtodo/
├── domain/model/     Các lớp dữ liệu và logic thuần: Task, SubTask, BaseItem, TaskStats,
│                     AppNotification, NotificationGenerator, TaskDraft, UserProfile...
├── data/
│   ├── remote/       Retrofit: TaskApi, TaskDto, ApiClient
│   ├── task/         TaskRepository, nơi lưu trên máy (LocalTaskStore), dữ liệu mẫu
│   ├── auth/         AuthRepository (Firebase / trên máy), OTP, kiểm tra email & mật khẩu
│   ├── firebase/     Firestore, Analytics + Crashlytics, Remote Config
│   ├── notification/ Tạo thông báo, nhắc việc WorkManager, FCM
│   └── local/        SettingsStore (DataStore)
├── di/AppContainer   Tạo và nối các đối tượng với nhau (dependency injection thủ công)
├── ui/
│   ├── navigation/   Routes, NavHost, thanh điều hướng dưới
│   ├── screens/      Mỗi màn một thư mục: XxxScreen.kt + XxxViewModel.kt
│   ├── components/   Thành phần dùng chung: nút, ô nhập, dòng công việc...
│   └── theme/        Màu, chữ, chế độ sáng/tối
└── util/             Định dạng ngày giờ, xử lý ảnh
```

Luồng dữ liệu (MVVM):

```
Screen (Compose)  --sự kiện-->  ViewModel  -->  Repository  -->  API của thầy (Retrofit)
       ^                            |                   └------>  Firestore hoặc file trên máy
       └------ StateFlow <----------┘
```

- **Đọc**: luôn đọc từ nơi lưu (Firestore khi đăng nhập Firebase, file JSON trên máy khi offline/khách), nên màn hình cập nhật ngay.
- **Ghi**: lưu trước, sau đó gọi `POST` / `PATCH` / `DELETE` lên API ở nền. Mock API luôn trả về dữ liệu mẫu cố định nên không dùng làm nơi lưu thật.
- **Lần đầu**: `GET /mock/teach/tasks` để nạp dữ liệu mẫu (ngày được dời về hôm nay). Không gọi được thì dùng dữ liệu mẫu có sẵn trong app.
- Mở màn Chi tiết sẽ gọi `GET /mock/teach/tasks/{id}`. Kết quả lần gọi API gần nhất hiện ở **Cài đặt → Kết nối API**.

## 5. Bốn tính chất OOP

| Tính chất | Ví dụ trong code |
|---|---|
| **Đóng gói** | `Task` chỉ có thuộc tính `val`; muốn đổi phải gọi `toggleDone()`, `addSubtask()`... (trả về bản sao mới). `TaskStats` tự tính tiến độ, chuỗi ngày, biểu đồ tuần bên trong. |
| **Kế thừa** | `Task` và `SubTask` cùng kế thừa lớp trừu tượng `BaseItem`. Các thông báo `DueSoon`, `Overdue`, `Congrats`, `Reminder` kế thừa `AppNotification`. |
| **Đa hình** | Mỗi lớp con của `AppNotification` tự `override` tiêu đề, nội dung, loại; màn hình chỉ gọi `notification.title`. `AuthRepository` có 2 bản `FirebaseAuthRepository` và `LocalAuthRepository`, `TaskStore` có `FirestoreTaskStore` và `LocalTaskStore`. |
| **Trừu tượng** | `BaseItem`, `AppNotification` là lớp trừu tượng. ViewModel chỉ biết interface `TaskRepository`, `AuthRepository`, `AppAnalytics`, không biết dữ liệu thật nằm ở đâu. |

## 6. Cách chạy

1. Clone repo về rồi mở thư mục gốc bằng Android Studio (bản mới, JDK 17 trở lên). Chờ Gradle sync xong.
2. Chọn máy ảo hoặc điện thoại Android 8.0 (API 26) trở lên, bấm **Run**.

App chạy được ngay cả khi **chưa cấu hình Firebase**: khi đó tài khoản và công việc được lưu trên máy, màn Đăng nhập hiện dòng "Chế độ offline".

### Token của mock API

API của thầy cần Bearer token. Thêm dòng sau vào file `local.properties` (file này không đưa lên GitHub):

```
mock.api.token=TOKEN_THẦY_ĐƯA
```

Chưa có token thì app vẫn chạy với dữ liệu mẫu có sẵn, và Cài đặt sẽ hiện `401 Unauthorized`.

### Bật Firebase

1. Vào [Firebase Console](https://console.firebase.google.com), tạo project, thêm app Android với package `com.example.uthtodo`.
2. Tải `google-services.json`, đặt vào thư mục `app/`. Gradle tự bật plugin Google Services và Crashlytics khi thấy file này.
3. Trong Console bật:
   - **Authentication**: Email/Password, Google, Anonymous. Với Google cần thêm SHA-1 của máy build (`./gradlew signingReport`).
   - **Firestore Database** và **Storage**.
   - **Remote Config** (không bắt buộc): khóa `home_motivation` (câu động viên ở Trang chủ) và `home_greeting` (lời chào).
4. Gửi thử thông báo đẩy: **Messaging → New campaign → chủ đề `uth_todo_all`**.

Dữ liệu trên Firestore: `users/{uid}/tasks/{id}`. Ảnh đại diện trên Storage: `avatars/{uid}.jpg`.

## 7. Kiểm thử

```
./gradlew testDebugUnitTest
```

27 unit test cho `Task`, `TaskStats`, `NotificationGenerator`, tìm kiếm không dấu, OTP, kiểm tra email/mật khẩu và chuyển đổi JSON của API (`app/src/test`).
