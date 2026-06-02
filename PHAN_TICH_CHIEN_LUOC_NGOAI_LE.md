# Phân tích 4 – So sánh chiến lược xử lý ngoại lệ

## 1. Đề xuất & So sánh

### Bảng phân tích ưu nhược điểm

| Tiêu chí | `@RestControllerAdvice` | `@AfterThrowing` (AOP) |
|---|---|---|
| **Phạm vi hoạt động** | Chỉ hoạt động ở **tầng Web (Controller)**; bắt exception sau khi nó nổi lên qua toàn bộ call-stack tới Dispatcher Servlet | Hoạt động ở **bất kỳ tầng nào** (Service, Repository, …) được khai báo trong pointcut; can thiệp ngay tại nơi exception được ném ra |
| **Khả năng can thiệp & đổi cấu trúc JSON trả về** | **Hoàn toàn kiểm soát được** – có thể trả về `ResponseEntity<T>` với HTTP status tùy ý, body JSON tùy ý, header tùy ý | **Không can thiệp được** – `@AfterThrowing` chỉ chạy *sau* khi exception đã rời method; không thể dừng exception, không thể thay đổi response HTTP |
| **Khả năng ghi Log ngầm (Audit log)** | Có thể ghi log, nhưng phải viết thêm code trong từng `@ExceptionHandler`; dễ bỏ sót nếu có nhiều handler | **Rất mạnh** – một pointcut duy nhất tự động bắt tất cả exception của cả tầng Service mà không cần sửa bất cứ class nào; log được cả stack trace mà không lộ ra ngoài |
| **Mức độ "xâm phạm" vào code nghiệp vụ** | Không cần sửa Service/Repository, nhưng cần tạo class handler riêng ở tầng Web | **Zero intrusion** – Service không biết rằng mình đang bị quan sát; không cần thêm bất kỳ dòng code nào vào Service |
| **Độ phức tạp khi cấu hình** | Đơn giản, chỉ cần annotation `@RestControllerAdvice` + `@ExceptionHandler` | Cần thêm dependency AOP (`spring-boot-starter-aop`), cần nắm cú pháp pointcut expression |
| **Khả năng phục hồi / suppress exception** | Có – handler bắt exception và trả response bình thường, exception *không* lan tiếp | Không – exception vẫn lan tiếp sau khi advice chạy xong |

---

## 2. Lựa chọn

| Mục tiêu | Công cụ được chọn | Lý do |
|---|---|---|
| **Trả JSON chuẩn cho client (HTTP Response)** | `@RestControllerAdvice` | Đây là công cụ duy nhất có khả năng dừng exception và xây dựng `ResponseEntity` với status code + body JSON tùy ý; hoạt động đúng tầng Web |
| **Ghi Audit log chi tiết ra file (không lộ ra ngoài)** | `@AfterThrowing` | Hoạt động ngầm ở tầng Service; ghi được đầy đủ stack trace vào file mà không ảnh hưởng response; không làm "rác" tầng Service bằng try-catch |

> **Kết luận:** Hai công cụ bổ sung cho nhau — `@RestControllerAdvice` lo phần *giao tiếp* với client, `@AfterThrowing` lo phần *quan sát nội bộ*. Dùng một mình thì thiếu, kết hợp thì "vẹn cả đôi đường".
