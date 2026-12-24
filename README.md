# UTEChat

UTEChat là ứng dụng trò chuyện trên Android và trình duyệt. Bạn có thể nhắn tin với bạn bè, lập nhóm, gọi thoại hoặc video và chia sẻ ảnh trong mục **Tin**. Đây là dự án đồ án môn học.

**[Mở UTEChat trên web](https://utechat-ab9d8.web.app/)** · [Cài APK để chấm bài](#hướng-dẫn-cài-apk) · [Chức năng](#utechat-làm-được-gì) · [Chạy mã nguồn](#chạy-mã-nguồn) · [Kiểm thử](#kiểm-thử)

## Dùng thử

- **Máy tính.** Mở [UTEChat Web](https://utechat-ab9d8.web.app/) bằng trình duyệt.
- **iPhone hoặc iPad.** Mở cùng địa chỉ bằng Safari. Để có biểu tượng UTEChat trên màn hình chính, chọn **Chia sẻ → Thêm vào Màn hình chính**.
- **Android.** Tải APK ARM64 mới nhất cho Android 8 trở lên trong [GitHub Releases](https://github.com/akedam/UTECHAT/releases/latest). APK là tệp cài đặt dành cho thiết bị Android.

### Hướng dẫn cài APK

1. **Tải APK.** Trên điện thoại Android 8 trở lên dùng chip ARM64, tải [UTEChat 1.0.13](https://github.com/akedam/UTECHAT/releases/download/v1.0.13/UTEChat-1.0.13.apk).
2. **Cài ứng dụng.** Mở tệp APK vừa tải và chọn **Cài đặt**. Nếu Android chặn bước này, chọn **Cho phép từ nguồn này** cho trình duyệt hoặc ứng dụng quản lý tệp đang mở APK, rồi quay lại để cài.
3. **Khởi động máy chủ demo.** Mở [trang kiểm tra máy chủ `/healthz`](https://utechat-test-backend.onrender.com/healthz) bằng trình duyệt. Nếu thấy **Application loading**, đợi khoảng một phút rồi tải lại trang. Khi thấy `"status": "configured"`, máy chủ đã sẵn sàng và có thể đóng tab. Ai có đường dẫn cũng có thể mở trang này.
4. **Đăng nhập và kiểm tra.** Mở UTEChat, nhập số điện thoại và mật khẩu của tài khoản demo do người nộp bài cung cấp. Để thử nhắn tin, gửi tệp hoặc gọi giữa hai người, dùng một tài khoản trên Android và tài khoản thứ hai trên [UTEChat Web](https://utechat-ab9d8.web.app/). Nếu chưa là bạn bè, gửi và chấp nhận lời mời trước.

### Bắt đầu trò chuyện

1. **Đăng nhập bằng số điện thoại và mật khẩu.** Khi đăng ký, đổi mật khẩu hoặc đặt lại mật khẩu, UTEChat yêu cầu mã xác minh 6 chữ số (OTP).
2. **Kết bạn.** Mở **Tìm kiếm**, nhập tên hoặc đầy đủ số điện thoại của người bạn muốn tìm rồi gửi lời mời. Bạn cũng có thể quét mã QR kết bạn của họ.
3. **Nhắn tin hoặc gọi.** Sau khi lời mời được chấp nhận, mở cuộc trò chuyện. Bấm biểu tượng điện thoại để gọi thoại hoặc biểu tượng máy quay để gọi video. Cấp quyền micro và camera khi thiết bị hỏi.
4. **Bật thông báo nếu muốn.** Trên iPhone và iPad, thông báo web cần phiên bản 16.4 trở lên. Hãy mở UTEChat từ biểu tượng đã thêm vào màn hình chính rồi bật thông báo trong ứng dụng. [Hướng dẫn Web Push của WebKit](https://webkit.org/blog/13878/)

## UTEChat làm được gì?

| Chức năng | Bạn có thể làm gì? |
| --- | --- |
| **Tin nhắn** | Chat riêng hoặc trong nhóm. Xem lịch sử, nhận biết tin chưa đọc và giữ bản nháp theo từng cuộc trò chuyện. Nhấn giữ tin nhắn để trả lời trích dẫn, sao chép, chuyển tiếp, thả cảm xúc, ghim hoặc xóa tùy quyền và loại tin. |
| **Ảnh, giọng nói và tệp** | Gửi ảnh JPEG, PNG, WebP, ghi âm, gửi tài liệu PDF, DOCX, TXT và tạo bình chọn từ 2 đến 6 lựa chọn. Ảnh hoặc tài liệu đính kèm tối đa 8 MiB mỗi tệp. |
| **Bạn bè và hồ sơ** | Gửi và nhận lời mời, tìm bạn theo tên hoặc số điện thoại, chia sẻ mã QR, đổi ảnh đại diện, chặn hoặc báo cáo người dùng. |
| **Nhóm và cộng đồng** | Tạo nhóm từ 3 đến 5 người, tính cả người tạo. Khi nhóm đủ 5 người, trưởng nhóm có thể nâng thành cộng đồng và mời thêm người, tối đa 10 thành viên. Có ba vai trò gồm trưởng nhóm, phó nhóm và thành viên. |
| **Gọi thoại và video** | Gọi riêng, bật hoặc tắt camera trong cuộc gọi và xem cuộc gọi nhỡ trong lịch sử chat. |
| **Tin** | Chụp hoặc chọn ảnh, dùng bộ lọc, thêm chú thích, chọn người được xem, xem lại bài đã đăng và trả lời Tin qua cuộc trò chuyện. |
| **Ngôn ngữ** | Đổi giữa tiếng Việt và tiếng Anh trong **Hồ sơ** trên Android và web. |

Khi nhóm đủ người, ứng dụng gợi ý nâng lên cộng đồng. Trưởng nhóm hoặc người duy nhất còn lại có thể xóa nhóm. Nếu muốn rời nhóm còn nhiều người, trưởng nhóm cần chuyển quyền cho thành viên khác trước.

## Nếu gặp lỗi khi dùng thử

| Hiện tượng | Cách kiểm tra |
| --- | --- |
| **Không đăng nhập được hoặc báo xác thực số điện thoại chưa khả dụng** | Mở [trang kiểm tra đăng nhập](https://utechat-test-backend.onrender.com/api/phone-auth/status). Nếu thấy `"enabled": true`, kiểm tra lại số điện thoại và mật khẩu demo. Nếu thấy `"enabled": false` hoặc trang vẫn báo lỗi sau khi chờ máy chủ khởi động, liên hệ người nộp bài. |
| **Không nhận được OTP** | Nếu nhóm đã cấp số thử và mã OTP, hãy dùng đúng cặp số và mã được cấp. Nếu bạn đang chạy Firebase Emulator, xem [hướng dẫn lấy mã OTP cục bộ](#demo-otp-cục-bộ). |
| **Cuộc gọi không có tiếng hoặc hình** | Kiểm tra kết nối và quyền micro, camera trên cả hai máy. Khi gọi trên web, giữ UTEChat mở. |
| **Không thấy thông báo khi đóng ứng dụng** | Kiểm tra quyền thông báo. Trên Android, mở lại ứng dụng nếu đã chọn **Buộc dừng**. Chế độ tiết kiệm pin và quyền hiển thị cuộc gọi toàn màn hình có thể ảnh hưởng cách thiết bị báo. |
| **Không gửi được tệp** | Kiểm tra định dạng và dung lượng. Nếu gửi tệp được nhưng trả lời trích dẫn tệp bị lỗi, người quản lý cần đối chiếu [quyền đọc và ghi trên Firebase](firestore.rules) với phiên bản đang triển khai. |
| **Lần truy cập đầu mất nhiều thời gian** | Máy chủ demo trên Render có thể cần thời gian khởi động lại sau khi không có người dùng. Thử lại sau khi máy chủ sẵn sàng. [Giới hạn Render Free](https://render.com/docs/free) |
| **Web vẫn hiển thị giao diện cũ** | Tải lại trang. Nếu mở từ biểu tượng trên màn hình chính, đóng rồi mở lại UTEChat. |

## Dự án hoạt động thế nào?

Khi bạn gửi tin nhắn, ứng dụng ghi tin vào Firebase. Thiết bị của người nhận lấy tin mới từ đó. Ảnh và tài liệu được lưu riêng trong Supabase. Máy chủ UTEChat kiểm tra ai có quyền truy cập tệp, gửi thông báo và cấp quyền tham gia cuộc gọi. Agora truyền âm thanh và video giữa hai thiết bị.

| Thành phần | Làm gì? | Đọc mã ở đâu? |
| --- | --- | --- |
| Android | Ứng dụng điện thoại viết bằng Java/XML | [app/](app/) |
| Web | Giao diện React chạy trong trình duyệt | [web/](web/) |
| Máy chủ (backend) | Xác minh tài khoản, kiểm tra quyền tệp và gửi thông báo | [server/call-token/](server/call-token/) |
| Firebase | Đăng nhập, dữ liệu chat, trạng thái hoạt động, thông báo và nơi lưu bản web | [firebase.json](firebase.json) · [firestore.rules](firestore.rules) · [database.rules.json](database.rules.json) |
| Tài nguyên dùng chung | Bộ lọc và tài nguyên của mục Tin | [shared/](shared/) |

Firestore giữ nội dung tin nhắn, quan hệ bạn bè, thành viên nhóm và mốc đã đọc. Realtime Database giữ trạng thái hoạt động. Tên và ảnh đại diện dùng để tìm bạn nằm trong hồ sơ công khai. Tra cứu số điện thoại phải qua máy chủ, và kết quả chỉ trả về thông tin hồ sơ dùng để nhận diện người đó.

Mỗi cuộc gọi có một mã cố định cho bản ghi lịch sử để hai thiết bị không tạo hai dòng cho cùng một cuộc gọi. Cuộc gọi đến có thời gian đổ chuông 45 giây. Xóa người dùng trong Firebase Authentication chỉ xóa thông tin đăng nhập của tài khoản đó. Việc dọn hồ sơ, tin nhắn và tệp cần xử lý riêng.

## Chạy mã nguồn

Phần dưới dành cho người muốn chạy hoặc chỉnh sửa dự án. Nếu chỉ muốn trải nghiệm, dùng [bản web](https://utechat-ab9d8.web.app/).

### Chuẩn bị

- **Chạy web và máy chủ Node.js.** Cài Node.js **22.12 trở lên** và npm.
- **Chạy Android.** Cài Android Studio, Android SDK 37 và chọn JDK 25 cho Gradle. Android 8 trở lên có thể cài ứng dụng. Phiên bản thư viện và cấu hình build nằm trong [gradle/libs.versions.toml](gradle/libs.versions.toml) và [app/build.gradle.kts](app/build.gradle.kts).
- **Chạy Firebase giả lập hoặc triển khai.** Cài Firebase CLI và Java. Các lệnh dưới đây dùng PowerShell trên Windows. `npm.cmd` và `firebase.cmd` có thể chạy khi PowerShell chặn tệp lệnh `.ps1`.

### Web trên máy tính

Mở PowerShell ở thư mục chứa `README.md` và chạy hai lệnh. Lệnh đầu cài thư viện. Lệnh sau mở máy chủ web để phát triển.

```powershell
npm.cmd --prefix web ci
npm.cmd --prefix web run dev
```

Mở địa chỉ mà PowerShell hiển thị. Theo mặc định, web ở chế độ phát triển gửi các yêu cầu `/api` tới Render. Nếu bạn đã chạy máy chủ UTEChat trên máy mình ở cổng 8787, đặt biến sau trong cùng cửa sổ PowerShell trước khi chạy web.

```powershell
$env:UTECHAT_DEV_BACKEND = 'http://127.0.0.1:8787'
npm.cmd --prefix web run dev
```

Cấu hình Firebase dành cho trình duyệt nằm ở [web/src/firebase-config.json](web/src/firebase-config.json). Khi phát hành, `VITE_BACKEND_URL` chọn địa chỉ máy chủ và `VITE_FIREBASE_WEB_PUSH_KEY` thay khóa công khai dùng cho Web Push.

### Android trên máy thật hoặc máy ảo

1. Mở thư mục gốc của dự án trong Android Studio và chờ **Gradle Sync**.
2. Thêm ứng dụng có mã gói `com.example.utechat` vào Firebase. Tải tệp cấu hình và đặt vào `app/google-services.json`. Đăng ký dấu vân tay SHA-1 và SHA-256 của chứng thư ký app để thiết lập xác thực điện thoại.
3. Tạo tệp `agora.local.properties` ở thư mục gốc. Thay `YOUR_AGORA_APP_ID` bằng App ID của dự án Agora đang được máy chủ sử dụng.

   ```properties
   utechatAgoraAppId=YOUR_AGORA_APP_ID
   utechatAgoraTokenServerUrl=https://utechat-test-backend.onrender.com/api/rtc-token
   utechatUseBackendMedia=true
   ```

4. Kết nối điện thoại qua USB và bật **USB debugging**, hoặc chọn máy ảo trong Android Studio. Chọn cấu hình **app** rồi bấm **Run**.

Điện thoại thật dùng địa chỉ HTTPS của máy chủ. Máy ảo Android có thể truy cập máy chủ chạy trên laptop qua `http://10.0.2.2:8787/api/rtc-token`. Khi thiếu cấu hình Firebase, một số màn hình có thể chạy với dữ liệu mẫu. Kết bạn, thông báo, tệp và cuộc gọi cần dịch vụ tương ứng.

### Máy chủ UTEChat trên máy tính

Từ thư mục gốc, cài thư viện rồi chạy script cấu hình. Script hỏi Agora App ID, Agora App Certificate và đường dẫn đến tệp Firebase Admin của dự án UTEChat.

```powershell
npm.cmd --prefix server/call-token ci
Set-Location server/call-token
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\configure.ps1
```

Script tạo `server/call-token/.env` cho máy chủ và `agora.local.properties` cho Android. Trong `.env`, bổ sung các biến cần thiết theo bảng hoặc dùng [tệp cấu hình mẫu](server/call-token/.env.example). Sau đó chạy `npm.cmd start` tại `server/call-token` và kiểm tra [địa chỉ sức khỏe máy chủ cục bộ](http://localhost:8787/healthz).

| Biến | Dùng để làm gì? |
| --- | --- |
| `PORT`, `FIREBASE_PROJECT_ID` | Chọn cổng chạy, mặc định 8787, và dự án Firebase. Dự án demo công khai dùng mã `utechat-ab9d8`. |
| `GOOGLE_APPLICATION_CREDENTIALS` | Trỏ tới tệp JSON tài khoản dịch vụ Firebase. Máy chủ dùng tệp này để ký phiên đăng nhập khi bật xác thực điện thoại. |
| `AGORA_APP_ID`, `AGORA_APP_CERTIFICATE` | Cho máy chủ cấp quyền truy cập cuộc gọi Agora. |
| `SUPABASE_URL`, `SUPABASE_SECRET_KEY` hoặc `SUPABASE_SERVICE_ROLE_KEY` | Cho máy chủ lưu và lấy tệp trong Supabase. |
| `SUPABASE_STORAGE_BUCKET` | Tên kho tệp, mặc định `utechat-media`. |
| `UTECHAT_PHONE_AUTH_ENABLED=true` | Bật đăng ký, đăng nhập và đặt lại mật khẩu bằng số điện thoại. |
| `UTECHAT_LEGACY_EMAIL_ACCESS` | Cờ tương thích với bản cũ. Để tắt khi chỉ dùng số điện thoại. |

Giữ tệp Firebase Admin JSON, Agora App Certificate, khóa Supabase, `.env` và tệp ký ứng dụng ngoài Git và các gói chia sẻ. [Danh sách tệp Git bỏ qua](.gitignore)

### Các địa chỉ API thường dùng

Mã khai báo và xử lý các địa chỉ này nằm trong [backend.js](server/call-token/backend.js).

| Địa chỉ | Công dụng |
| --- | --- |
| `GET /healthz`, `GET /api/phone-auth/status` | Kiểm tra máy chủ và trạng thái xác thực số điện thoại. |
| `POST /api/phone-auth/login`, `/api/phone-auth/register`, `/api/phone-auth/reset` | Đăng nhập, đăng ký và đặt lại mật khẩu. |
| `POST /api/friends/lookup`, `POST /api/group-delete` | Tìm bạn theo số điện thoại và xóa nhóm theo quyền. |
| `POST /api/rtc-token`, `/api/call-invite`, `/api/message-notify` | Cấp quyền vào cuộc gọi, báo cuộc gọi đến và báo tin nhắn. |
| `GET/PUT /api/media`, `/api/voice`, `/api/avatar`, `/api/attachment` | Gửi hoặc tải ảnh chat, tin nhắn thoại, ảnh đại diện và tệp đính kèm. |
| `/api/moments`, `/api/moment`, `/api/moment-photo` | Đăng, xem và quản lý Tin. |

Máy chủ mặc định giới hạn tổng dung lượng tải lên 32 MiB mỗi tài khoản mỗi ngày. Tin dùng ảnh JPEG tối đa 512 KiB. Máy chủ kiểm tra định dạng, kích thước và quyền truy cập trước khi xử lý tệp.

## Kiểm thử

Từ thư mục gốc, cài các thư viện JavaScript cần để chạy kiểm thử.

```powershell
npm.cmd ci
npm.cmd --prefix web ci
npm.cmd --prefix server/call-token ci
```

### Demo OTP cục bộ

Firebase Emulator tạo mã để thử luồng đăng ký và đổi mật khẩu. Sau khi cài thư viện bằng các lệnh ở trên, chạy lệnh sau từ thư mục gốc và giữ cửa sổ PowerShell mở.

```powershell
npm.cmd run demo:otp
```

- **Web.** Mở [UTEChat OTP Demo](http://127.0.0.1:5178/).
- **Android.** Trong Android Studio, chọn biến thể `otpDemo` cho module `app` ở **Build Variants** rồi bấm **Run** trên máy ảo. Ứng dụng hiển thị tên **UTEChat OTP Demo**. Trên Android 17, chọn **Cho phép** khi bản demo hỏi quyền truy cập mạng cục bộ để kết nối Firebase trên laptop.

Nếu thử trên điện thoại Android qua USB, thêm `utechatOtpDemoHost=127.0.0.1` vào `local.properties`, đồng bộ Gradle và chuyển tiếp các cổng từ điện thoại về laptop.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
foreach ($otpPort in 9099, 8080, 9000, 8879) {
    & $adb reverse "tcp:$otpPort" "tcp:$otpPort"
}
```

1. **Đăng ký.** Nhập số thử `+16505550101`, tên và mật khẩu rồi bấm **Gửi mã OTP**.
2. **Lấy mã.** Tìm dòng mới nhất có số đó và cụm `use the code` trong PowerShell. Nhập mã 6 chữ số và bấm **Xác minh và tiếp tục**.
3. **Đổi mật khẩu.** Vào **Hồ sơ → Đổi mật khẩu**, điền mật khẩu mới và bấm **Gửi mã OTP**. Lấy mã mới theo bước 2. Bạn cũng có thể thử **Quên mật khẩu** từ màn hình đăng nhập.

Web cục bộ và biến thể Android `otpDemo` dùng chung tài khoản trong phiên chạy. Dữ liệu giả lập sẽ mất khi dừng lệnh. Nếu ứng dụng vẫn hiển thị phiên đăng nhập cũ, hãy đăng xuất rồi đăng ký lại bằng số thử.

### Kiểm thử tự động

Biên dịch Android, chạy kiểm thử tự động và tạo bản web để kiểm tra.

```powershell
.\gradlew.bat :app:compileDebugJavaWithJavac :app:testDebugUnitTest
npm.cmd --prefix web test
npm.cmd --prefix server/call-token test
npm.cmd --prefix web run build
```

Hai lệnh dưới kiểm tra quyền dữ liệu và luồng OTP bằng môi trường giả lập `demo-utechat`.

```powershell
firebase.cmd emulators:exec --only 'database,firestore,storage' --config firebase.rules-test.json --project demo-utechat 'node --test tests/firebase-rules.test.mjs'
firebase.cmd emulators:exec --only 'auth,firestore' --config firebase.rules-test.json --project demo-utechat 'node server/call-token/test/phone-auth-emulator.cjs'
```

Nếu chỉ cần thử đường lưu ảnh qua Firebase Storage trên Android, chạy lệnh dưới đây với [cấu hình Storage Emulator](firebase.storage-emulator.json).

```powershell
firebase.cmd emulators:start --only 'auth,storage' --config firebase.storage-emulator.json --project demo-utechat
```

Android debug mặc định gọi `10.0.2.2:19199` khi chọn đường lưu này. Trên điện thoại cùng mạng nội bộ, có thể chỉ định máy chạy giả lập bằng thuộc tính Gradle `utechatStorageEmulatorHost`. Việc chạy Storage Emulator riêng không chuyển đăng nhập và dữ liệu chat sang môi trường giả lập.

## Phát hành bản cập nhật

### Web và quyền dữ liệu trên Firebase

Đăng nhập Firebase CLI hoặc cấu hình tài khoản dịch vụ có quyền triển khai. Trong Firebase Authentication, bật đăng nhập bằng số điện thoại, thêm tên miền web vào danh sách được phép và cấu hình vùng cùng số thử cho bản demo. Xác nhận đúng mã dự án trước khi chạy lệnh. [Hướng dẫn xác thực điện thoại](https://firebase.google.com/docs/auth/web/phone-auth)

```powershell
npm.cmd --prefix web run build
firebase.cmd deploy --only hosting --project utechat-ab9d8
```

Nếu thay đổi cách kiểm tra quyền trong chat hoặc cấu hình truy vấn, chạy kiểm thử Firebase Emulator trước rồi triển khai các quy tắc và chỉ mục.

```powershell
firebase.cmd deploy --only 'firestore:rules,firestore:indexes,database' --project utechat-ab9d8
```

### Máy chủ và kho tệp

- **Render.** Dịch vụ `utechat-test-backend` dùng thư mục `server/call-token` và kiểm tra `/healthz`. Xem [render.yaml](render.yaml) để lấy lệnh build, lệnh chạy và danh sách biến. Đặt Firebase Admin JSON trong Secret Files và trỏ `GOOGLE_APPLICATION_CREDENTIALS` tới `/etc/secrets/firebase-admin.json`.
- **Supabase.** Dùng kho tệp riêng tư `utechat-media`. Cho phép đúng định dạng ảnh và tài liệu mà ứng dụng hỗ trợ, với dung lượng tối đa 8 MiB mỗi tệp. Đường lưu tệp của bản demo đi qua máy chủ UTEChat. [Quy tắc Firebase Storage](storage.rules) áp dụng khi sử dụng kho Firebase riêng.
- **Kiểm tra sau khi triển khai.** Chọn đúng commit trên Render, đợi dịch vụ báo **Live**, rồi mở [trạng thái máy chủ](https://utechat-test-backend.onrender.com/healthz). Cách kiểm tra đăng nhập nằm trong mục [Nếu gặp lỗi khi dùng thử](#nếu-gặp-lỗi-khi-dùng-thử). Nếu đổi địa chỉ trang web, cập nhật danh sách địa chỉ được phép gọi API trong [backend.js](server/call-token/backend.js).

### Tạo APK để chia sẻ trên Android

Từ thư mục gốc, chạy script sau khi đã cấu hình khóa ký Android và máy chủ hoạt động. Script kiểm tra máy chủ, chạy kiểm thử và tạo `build/UTEChat-test.apk` cho điện thoại Android ARM64.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\build-tester.ps1 -BackendUrl https://utechat-test-backend.onrender.com
```

Để tạo APK debug cho nhu cầu phát triển, chạy `.\gradlew.bat assembleDebug`. Các tệp nằm ở `app/build/outputs/apk/debug/` và được tách theo kiến trúc `arm64-v8a` hoặc `x86_64`. Dùng cùng khóa ký cho các bản cập nhật để người dùng có thể cài đè lên bản trước.

## Phạm vi hiện tại
   
UTEChat hỗ trợ cuộc gọi giữa hai người. Gọi nhóm, chia sẻ màn hình và mã hóa đầu cuối chưa được triển khai. Ảnh cũ đã lưu trong Firebase Storage cần được chuyển riêng nếu muốn dùng Supabase.

Thông báo có thể đến trễ khi mất mạng, bị hệ điều hành hạn chế chạy nền hoặc khi máy chủ miễn phí đang khởi động. Nếu bỏ lỡ thông báo, người dùng có thể mở lại hội thoại để xem tin và lịch sử cuộc gọi.
 
## Tài khoản demo

01. Nguyễn Minh An
    Số điện thoại: +14155550111
    Mật khẩu: UHOKWBCAaQniNQhKhCaWhNMd

02. Trần Ngọc Bảo Anh
    Số điện thoại: +14155550177
    Mật khẩu: -E8CQZmQJngJeqowY-77ou8f

03. Lê Hoàng Gia Huy
    Số điện thoại: +14155550191
    Mật khẩu: dDEhO7p7PKLXNyhvpqEFr1_d

04. Phạm Khánh Linh
    Số điện thoại: +14155550154
    Mật khẩu: Un90-BdHOAjlCEBrbSwtni2j

05. Võ Quốc Bảo
    Số điện thoại: +14155550151
    Mật khẩu: D-NexSV57GBqw2Gm8BMaSNni

06. Huỳnh Hải Yến
    Số điện thoại: +14155550110
    Mật khẩu: SIYeupNxKjam4KoXeSo-CmeY

07. Đặng Tuấn Kiệt
    Số điện thoại: +14155550152
    Mật khẩu: mOerHqacm_4TDo0gLQ_Lk2cF

08. Bùi Thảo Nguyên
    Số điện thoại: +14155550176
    Mật khẩu: oFjDw-gxKvCizTj0bcHUrhfy

09. Phan Nhật Minh
    Số điện thoại: +14155550138
    Mật khẩu: Ar337K67RfKeGe3j__oytcrw

10. Đỗ Phương Thảo
    Số điện thoại: +14155550167
    Mật khẩu: Z2j78EMXQCi4pZ9u4ZXnG35i
