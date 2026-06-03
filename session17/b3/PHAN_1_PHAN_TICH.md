# Phần 1 - Phân tích logic phân quyền

## Nên ưu tiên `@PreAuthorize`

Với yêu cầu **chỉ người tạo ra một tác vụ mới được phép xóa tác vụ đó**, nên ưu tiên sử dụng `@PreAuthorize`.

Quyền xóa task không chỉ phụ thuộc vào vai trò cố định của người dùng mà còn phụ thuộc vào dữ liệu của task đang được thao tác:

- `taskId` được truyền vào phương thức.
- Username của người đang đăng nhập được lấy từ `authentication.name`.
- Username của người tạo task phải được truy vấn từ `taskService`.

`@PreAuthorize` hỗ trợ Spring Expression Language (SpEL), vì vậy có thể so sánh các thông tin này trước khi phương thức được thực thi:

```java
@PreAuthorize("@taskService.getTaskCreator(#taskId) == authentication.name")
```

Theo quy tắc đầy đủ của bài toán, PO cũng được phép xóa task:

```java
@PreAuthorize("hasRole('PO') or @taskService.getTaskCreator(#taskId) == authentication.name")
```

## Khác biệt giữa `@Secured` và `@PreAuthorize`

| Annotation | Đặc điểm |
| --- | --- |
| `@Secured` | Phù hợp với kiểm tra quyền tĩnh theo danh sách authority hoặc role, ví dụ `@Secured("ROLE_PO")`. Không hỗ trợ SpEL nên không thể dùng trực tiếp tham số phương thức, thông tin task hoặc gọi service để kiểm tra quyền sở hữu. |
| `@PreAuthorize` | Hỗ trợ SpEL, các biểu thức logic như `and`, `or`, thông tin người đăng nhập, tham số phương thức và lời gọi đến Spring bean. Phù hợp với các quy tắc phân quyền phụ thuộc dữ liệu. |

`@Secured` có thể dùng cho các quy tắc đơn giản như "chỉ PO" hoặc "chỉ SM", nhưng không đủ để biểu diễn quy tắc "người tạo task" nếu không kết hợp thêm logic kiểm tra thủ công trong phương thức.

## Lưu ý triển khai

- `hasRole('PO')` kiểm tra authority `ROLE_PO`; tương tự với `SM`, `DEV` và `QA`.
- Cần bật method security bằng `@EnableMethodSecurity`.
- Trong ứng dụng thực tế, nên đặt annotation tại tầng service nếu cùng một nghiệp vụ có thể được gọi từ nhiều controller hoặc thành phần khác.
