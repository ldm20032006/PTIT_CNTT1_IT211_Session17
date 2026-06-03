# Phần 1 - Phân tích logic JWT

## 1. Điểm không nhất quán giữa `JwtAuthenticationFilter` và `JwtTokenProvider`

Trong mã nguồn lỗi, filter gọi:

```java
tokenProvider.validateToken(jwt, null)
```

Trong khi đó, phương thức `validateToken` theo mẫu của Lesson 3 có trách nhiệm:

1. Lấy username từ JWT.
2. So sánh username trong JWT với `userDetails.getUsername()`.
3. Kiểm tra token còn hạn và có chữ ký hợp lệ.

Ví dụ logic thường gặp:

```java
String username = getUsernameFromJWT(token);
return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
```

Vì filter truyền `null` thay cho `UserDetails`, `validateToken` không thể thực hiện phép so sánh username. Tùy cách triển khai, phương thức này sẽ trả về `false` hoặc ném `NullPointerException`.

Ngoại lệ lại bị khối `catch` trong filter giữ lại, nên luồng xử lý vẫn tiếp tục đến API nhưng `SecurityContextHolder` không có thông tin xác thực. Spring Security xem request là chưa đăng nhập và trả về `401 Unauthorized` hoặc `403 Forbidden`, tùy cấu hình xử lý lỗi.

## 2. Vấn đề bổ sung trong mã nguồn lỗi

Ngay cả khi `validateToken` trả về `true`, mã nguồn lỗi mới chỉ tải `UserDetails`:

```java
UserDetails userDetails = userDetailsService.loadUserByUsername(username);
```

Mã chưa tạo `UsernamePasswordAuthenticationToken` và chưa đặt đối tượng này vào `SecurityContextHolder`. Vì vậy Spring Security vẫn không nhận diện người dùng đã được xác thực.

## 3. Trình tự xử lý đúng

`JwtAuthenticationFilter` cần thực hiện theo thứ tự:

1. Đọc header `Authorization` và trích xuất token sau tiền tố `Bearer `.
2. Lấy username từ JWT.
3. Dùng username để tải `UserDetails`.
4. Gọi `tokenProvider.validateToken(jwt, userDetails)` với đầy đủ tham số.
5. Nếu token hợp lệ, tạo `UsernamePasswordAuthenticationToken` cùng các quyền của người dùng.
6. Đặt authentication vào `SecurityContextHolder`.
7. Tiếp tục chuỗi filter bằng `filterChain.doFilter(request, response)`.

Filter cũng nên chỉ thiết lập authentication khi `SecurityContextHolder` chưa có authentication, tránh ghi đè thông tin xác thực đã được thiết lập bởi cơ chế khác.

## 4. Yêu cầu đối với `SecurityConfig`

Để JWT được xử lý trước cơ chế đăng nhập mặc định của Spring Security, filter phải được đăng ký như sau:

```java
http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
```

Với API dùng JWT, ứng dụng nên sử dụng session stateless. Các API quản lý hàng tồn kho cần yêu cầu xác thực; các thao tác thêm, cập nhật và xóa có thể yêu cầu thêm authority tương ứng.
