Danh sách API UTEExpress
Các đường dẫn dưới đây tính từ địa chỉ máy chủ. Thay {id} bằng ID vận đơn và {code} bằng mã tra cứu. Các ví dụ dùng dữ liệu giả định.
1. API REST công khai
Đường dẫn	Phương thức	Công dụng	Ví dụ yêu cầu
/api/v1/auth/login	POST	Đăng nhập để lấy JWT	"{""username"":""demo"",""password"":""mat_khau_mau""}"
/api/v1/public/track/{code}	GET	Tra cứu hành trình bằng mã vận đơn	/api/v1/public/track/UTE23456789
/api/v1/public/fee	POST	Tính thử cước theo tuyến, gói dịch vụ và khối lượng	"{""senderProvinceId"":1,""receiverProvinceId"":2,""servicePackageId"":1,""weight"":500}"
/api/v1/public/provinces	GET	Lấy ID và tên tỉnh, thành phố	/api/v1/public/provinces
/api/v1/public/packages	GET	Lấy các gói dịch vụ đang hoạt động	/api/v1/public/packages
2. API REST yêu cầu đăng nhập
Gửi JWT trong header Authorization: Bearer <token>. Khi gửi JSON, đặt Content-Type: application/json. Người dùng chỉ được truy cập vận đơn thuộc phạm vi quyền của mình.
Đường dẫn	Phương thức	Công dụng	Ví dụ yêu cầu
/api/v1/me	GET	Xem thông tin tài khoản hiện tại	/api/v1/me
/api/v1/shipments	GET	Tìm và phân trang vận đơn, bắt đầu từ trang 0	/api/v1/shipments?page=0&size=10
/api/v1/shipments/{id}	GET	Xem chi tiết vận đơn, gồm số tiền và trạng thái COD	/api/v1/shipments/15
/api/v1/shipments/{id}/events	GET	Xem lịch sử vận chuyển	/api/v1/shipments/15/events
/api/v1/shipments/{id}/messages	GET	Đọc lịch sử chat của vận đơn	/api/v1/shipments/15/messages
/api/v1/shipments	POST	Khách hàng tạo vận đơn, thành công trả HTTP 201	Xem mẫu JSON bên dưới
/api/v1/shipments/{id}/cancel	POST	Hủy đơn còn cho phép hủy trước khi lấy hàng	/api/v1/shipments/15/cancel
/api/v1/notifications	GET	Xem thông báo cá nhân, 20 mục mỗi trang	/api/v1/notifications?page=0
/api/v1/notifications/unread-count	GET	Đếm thông báo chưa đọc	/api/v1/notifications/unread-count
Ví dụ tạo vận đơn
Gửi POST /api/v1/shipments bằng tài khoản CUSTOMER. Dùng ID tỉnh và gói dịch vụ có trong hệ thống.
{
  "senderName": "Nguyễn Văn An",
  "senderPhone": "0900000001",
  "senderAddress": "12 Đường A",
  "senderProvinceId": 1,
  "receiverName": "Trần Thị Bình",
  "receiverPhone": "0900000002",
  "receiverAddress": "25 Đường B",
  "receiverProvinceId": 2,
  "servicePackageId": 1,
  "goodsName": "Áo sơ mi",
  "goodsType": "FASHION",
  "weight": 500,
  "feePayer": "SENDER",
  "codAmount": 250000
}
3. API REST dành cho shipper
Tài khoản cần có vai trò SHIPPER. Các thao tác trên vận đơn yêu cầu đúng nhiệm vụ được phân công và trạng thái phù hợp.
Đường dẫn	Phương thức	Công dụng	Ví dụ yêu cầu
/api/v1/shipper/tasks	GET	Lấy hai danh sách nhiệm vụ lấy hàng và giao hàng	/api/v1/shipper/tasks
/api/v1/shipper/shipments/{id}/pickup	POST	Xác nhận đã lấy hàng	/api/v1/shipper/shipments/15/pickup
/api/v1/shipper/shipments/{id}/start	POST	Bắt đầu lượt giao hàng	/api/v1/shipper/shipments/15/start
/api/v1/shipper/shipments/{id}/complete	POST	Xác nhận giao thành công và ghi nhận khoản thu nếu có	/api/v1/shipper/shipments/15/complete, có thể gửi ảnh qua trường multipart proof
/api/v1/shipper/shipments/{id}/fail	POST	Ghi nhận giao thất bại kèm lý do	"/api/v1/shipper/shipments/15/fail với JSON {""reason"":""Người nhận hẹn giao lại""}"
4. Đường dẫn web dùng cho đối soát, thông báo và chat
Các đường dẫn Spring MVC dưới đây hiển thị trang hoặc chuyển hướng sau thao tác. Người dùng đăng nhập trên web và gửi biểu mẫu POST kèm mã CSRF. Ví dụ trong bảng chỉ ghi tham số nghiệp vụ.
Đường dẫn	Phương thức	Công dụng	Ví dụ
/shipper/cash	GET	Shipper xem tiền đang giữ và lịch sử nộp	/shipper/cash?page=0
/manager/cash	GET	Quản lý xem tiền cần nhận và COD cần trả	/manager/cash
/manager/cash/receive	POST	Quản lý xác nhận đã nhận đủ các khoản shipper đang giữ tại bưu cục	shipperId=7
/manager/cash/pay-cod	POST	Quản lý bưu cục gốc xác nhận đã trả toàn bộ COD đủ điều kiện cho người gửi	senderId=12
/customer/cod	GET	Khách hàng tra cứu COD của mình	/customer/cod?codStatus=PAID
/notifications	GET	Xem trang thông báo	/notifications?page=0
/notifications/{id}	GET	Đánh dấu đã xem và mở liên kết của thông báo	/notifications/8 với ID thông báo 8
/notifications/read-all	POST	Đánh dấu toàn bộ thông báo cá nhân đã xem	/notifications/read-all
/shipments/{id}	GET	Mở chi tiết vận đơn và khung chat	/shipments/15
Hai thao tác xác nhận tiền ghi nhận việc bàn giao thực tế. Hệ thống không tự chuyển khoản ngân hàng.
5. Chat và thông báo theo thời gian thực
Kết nối SockJS qua /ws. Sau khi kết nối, ứng dụng dùng lệnh STOMP để gửi tin và đăng ký nhận dữ liệu.
Kênh	Lệnh STOMP	Công dụng	Ví dụ
/app/chat/{shipmentId}	SEND	Gửi tin nhắn có nội dung từ 1 đến 1.000 ký tự, không chỉ chứa khoảng trắng	"Gửi {""content"":""Cho mình hỏi giờ giao hàng?""} tới /app/chat/15"
/topic/chat.{shipmentId}	SUBSCRIBE	Nhận tin mới của vận đơn được phép xem	/topic/chat.15
/user/queue/notifications	SUBSCRIBE	Nhận thông báo của tài khoản đang đăng nhập	/user/queue/notifications
6. Ví dụ gọi API bằng PowerShell
Ví dụ đếm thông báo chưa đọc. Thay địa chỉ máy chủ và JWT bằng giá trị của môi trường đang chạy.

$baseUrl = "http://localhost:8081"
$token = "<JWT>"
Invoke-RestMethod -Method Get -Uri "$baseUrl/api/v1/notifications/unread-count" -Headers @{ Authorization = "Bearer $token" }

Phản hồi JSON minh họa khi tài khoản có 3 thông báo chưa đọc

{"count": 3}
