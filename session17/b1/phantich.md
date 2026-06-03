Nguyên nhân JWT không hợp lệ nằm ở đoạn mã:

Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

JWT được tạo và ký bằng key.

Nhưng khi xác minh lại sử dụng:

Key differentKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

Jwts.parserBuilder()
.setSigningKey(differentKey)
.build()
.parseClaimsJws(jwtToken);

Lệnh Keys.secretKeyFor(SignatureAlgorithm.HS256) sẽ sinh ra một Secret Key hoàn toàn mới mỗi lần gọi.

Quy trình JWT hoạt động như sau:

Bước 1: Tạo JWT

Server tạo payload:

{
"sub": "user@movieticket.com",
"userId": 123,
"roles": "USER"
}

Sau đó dùng Secret Key để tạo chữ ký (Signature):

JWT = Header.Payload.Signature
Bước 2: Xác minh JWT

Khi nhận JWT, server sẽ:

Tách Header, Payload, Signature.
Dùng chính Secret Key ban đầu tạo lại Signature.
So sánh Signature mới với Signature trong token.

Nếu:

Signature mới == Signature trong JWT

→ JWT hợp lệ.

Nếu:

Signature mới != Signature trong JWT

→ JWT không hợp lệ.

Trong chương trình:

key

được dùng để ký token.

Nhưng:

differentKey

được dùng để xác minh.

Hai key này khác nhau nên chữ ký không khớp, dẫn đến lỗi:

Invalid JWT: JWT signature does not match locally computed signature