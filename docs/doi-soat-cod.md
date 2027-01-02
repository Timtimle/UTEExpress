TÀI LIỆU CHỨC NĂNG UTEEXPRESS
Nộp tiền, trả COD, thông báo và chat
Tài liệu mô tả nghiệp vụ, hướng dẫn sử dụng và xử lý kỹ thuật dựa trên mã nguồn UTEExpress trong bao_cao_web_nhom04.rar.
1. Chức năng nộp tiền
1.1. Mục đích
Quản lý các khoản tiền mặt mà nhân viên giao hàng (shipper) đã thu của khách, bao gồm tiền thu hộ (COD) và cước vận chuyển. Chức năng giúp bưu cục đối soát số tiền đang giữ, số tiền đã nộp và lịch sử nộp tiền.
1.2. Tác nhân và điều kiện
- Shipper: xem các khoản tiền mình thu và thực hiện bàn giao tiền mặt cho quản lý.
- Quản lý bưu cục (MANAGER): kiểm tra số tiền thực tế và xác nhận nhận đủ tiền của shipper thuộc phạm vi bưu cục.
- Hệ thống có ít nhất một khoản tiền đang ở trạng thái HELD của shipper tại bưu cục đang xử lý.
1.3. Quy trình thực hiện
1. Khi shipper xác nhận lấy hàng thành công, hệ thống ghi nhận cước nếu người gửi chịu cước. Khi xác nhận giao hàng thành công, hệ thống ghi nhận COD nếu lớn hơn 0 và cước nếu người nhận chịu cước.
2. Các khoản thu có số tiền dương được lưu trong bảng cash_collections với trạng thái HELD (Đang giữ).
3. Shipper truy cập trang Tiền đang giữ (/shipper/cash), kiểm tra tổng số tiền, từng mã vận đơn, loại tiền và thời điểm thu.
4. Shipper bàn giao tiền mặt cho quản lý bưu cục.
5. Quản lý truy cập trang Đối soát tiền (/manager/cash), phần Shipper nộp tiền về bưu cục.
6. Sau khi đếm đủ tiền, quản lý chọn Đã nhận đủ và xác nhận.
7. Hệ thống cập nhật toàn bộ khoản HELD tương ứng sang SUBMITTED (Đã nộp), lưu thời điểm nộp và người nhận tiền. Với khoản COD, trạng thái COD của vận đơn cũng chuyển sang SUBMITTED.
8. Hệ thống gửi thông báo “Bưu cục đã nhận tiền” cho shipper. Khoản tiền sẽ xuất hiện trong lịch sử đã nộp khi shipper xem lại trang.
1.4. Quy tắc nghiệp vụ
- Mỗi khoản tiền thuộc loại COD hoặc SHIPPING_FEE.
- Quản lý chỉ xác nhận những khoản HELD thuộc shipper được chọn và bưu cục của mình.
- Thao tác xác nhận xử lý toàn bộ khoản đang giữ phù hợp, không hỗ trợ nộp từng phần.
- Nếu không còn khoản nào để xác nhận, hệ thống báo “Nhân viên này không còn giữ khoản tiền nào”.
- Việc nhận tiền là xác nhận nghiệp vụ sau khi bàn giao tiền thực tế; hệ thống không trực tiếp thu hay chuyển tiền.
1.5. Thành phần kỹ thuật
Thành phần	Vai trò
DeliveryService	Tạo khoản thu khi xác nhận lấy/giao hàng
CashService.heldBy(), totalHeld(), submittedBy()	Xem khoản đang giữ, tổng tiền và lịch sử
CashService.heldInBranch(), receiveFrom()	Tổng hợp theo shipper và xác nhận đã nộp
CashCollection, CashCollectionRepository	Lưu và truy vấn khoản tiền
ShipperController, ManagerController	Xử lý yêu cầu giao diện
shipper/cash.jsp, manager/cash.jsp	Hiển thị thông tin tiền mặt
POST /manager/cash/receive	Nhận shipperId, xác nhận nhận tiền
Dữ liệu chính: shipment_id, shipper_id, branch_id, type, amount, status, submitted_at, received_by.
2. Chức năng trả tiền COD
2.1. Mục đích
COD (Cash on Delivery) là tiền thu hộ từ người nhận hàng để trả lại cho người gửi. Chức năng theo dõi toàn bộ vòng đời tiền COD, từ lúc tạo vận đơn tới khi bưu cục xác nhận đã trả cho người gửi.
2.2. Tác nhân và điều kiện
- Shipper: thu tiền COD khi giao thành công và nộp tiền về bưu cục.
- Quản lý bưu cục gửi hàng: xác nhận đã trả COD cho người gửi.
- Khách hàng (người gửi): theo dõi tiền chờ thu, đã thu và đã trả.
- Vận đơn phải có COD và đã đạt trạng thái COD SUBMITTED trước khi được xác nhận trả.
2.3. Quy trình thực hiện
1. Khách hàng tạo vận đơn có COD lớn hơn 0; hệ thống đặt trạng thái COD là WAITING.
2. Khi giao thành công, shipper thu COD của người nhận. Hệ thống tạo khoản CashCollection loại COD và đặt trạng thái COD của vận đơn là COLLECTED.
3. Shipper nộp tiền; quản lý bưu cục nhận khoản tiền, đưa trạng thái COD sang SUBMITTED.
4. Hệ thống tập hợp các vận đơn SUBMITTED theo từng người gửi tại bưu cục gốc.
5. Quản lý bưu cục gốc mở Đối soát tiền, mục Trả tiền thu hộ cho khách, kiểm tra số đơn và tổng COD cần trả.
6. Sau khi thực tế đã trả tiền, quản lý bấm Đã trả khách và xác nhận.
7. Hệ thống chuyển các vận đơn đủ điều kiện sang PAID, lưu thời điểm codPaidAt và gửi thông báo “Đã trả tiền thu hộ” cho người gửi.
8. Người gửi xem kết quả tại trang Tiền thu hộ (/customer/cod), có thể lọc theo từ khóa, tình trạng COD và khoảng ngày.
2.4. Trạng thái COD
Trạng thái	Ý nghĩa
NONE	Vận đơn không có COD
WAITING	Chờ thu tiền từ người nhận
COLLECTED	Shipper đã thu và đang giữ tiền
SUBMITTED	Tiền đã nộp bưu cục, chờ trả người gửi
PAID	Đã xác nhận trả người gửi
CANCELLED	Không thu tiền (ví dụ đơn bị hủy khi COD đang chờ thu)
Luồng chính: WAITING → COLLECTED → SUBMITTED → PAID.
2.5. Quy tắc nghiệp vụ
- Chỉ trạng thái SUBMITTED mới được đưa vào danh sách cần trả.
- Trả COD theo người gửi và bưu cục gốc; số tiền trả bằng tổng codAmount của các vận đơn phù hợp, không bao gồm cước vận chuyển.
- Nếu không còn khoản đủ điều kiện, hệ thống báo “Không còn khoản COD nào cần trả cho khách này”.
- Tiền COD đang về người gửi gồm COLLECTED và SUBMITTED; tiền chờ thu là WAITING; tiền đã trả là PAID.
- Mã nguồn hiện tại ghi nhận xác nhận trả tiền, không tích hợp chuyển khoản tự động hay quy trình chuyển tiền nội bộ giữa các bưu cục.
2.6. Thành phần kỹ thuật
Thành phần	Vai trò
Shipment, CodStatus	Lưu số tiền và trạng thái COD
CashService.codPayables(), payCod()	Gom khoản cần trả và xác nhận trả
CashService.codWaiting(), codOnTheWay(), codPaid()	Tính tổng COD của người gửi
ShipmentRepository	Truy vấn vận đơn theo bưu cục gốc, người gửi và trạng thái
ManagerController, CustomerController	Xử lý thao tác trả tiền và tra cứu
manager/cash.jsp, customer/cod.jsp	Giao diện quản lý và theo dõi COD
POST /manager/cash/pay-cod	Nhận senderId, xác nhận trả COD
Ví dụ minh họa: vận đơn có COD 500.000 đồng, cước 30.000 đồng do người nhận trả. Khi giao thành công, shipper giữ 530.000 đồng (hai khoản thu). Khi quản lý nhận đủ, cả hai khoản chuyển sang đã nộp, nhưng tiền trả người gửi chỉ là 500.000 đồng.
3. Chức năng thông báo
3.1. Mục đích
Cung cấp thông tin kịp thời cho người dùng về vận đơn, phân công công việc, đối soát tiền và tin nhắn liên quan, đồng thời lưu lịch sử để xem lại.
3.2. Tác nhân
Mọi người dùng đã đăng nhập, bao gồm khách hàng, shipper, quản lý bưu cục và quản trị viên, có thể truy cập thông báo của chính mình.
3.3. Các tình huống phát sinh
Sự kiện	Người được thông báo
Có vận đơn mới	Quản lý bưu cục gốc
Phân công lấy hoặc giao hàng	Shipper được phân công
Thay đổi trạng thái theo dõi vận đơn	Người gửi theo logic TrackingService
Lấy hàng hoặc giao hàng thất bại	Quản lý bưu cục liên quan
Bưu cục nhận tiền mặt	Shipper
Bưu cục xác nhận trả COD	Người gửi
Người gửi nhắn tin về vận đơn	Quản lý bưu cục hiện tại, hoặc bưu cục gốc nếu không còn bưu cục hiện tại
Nhân viên nhắn tin về vận đơn	Người gửi
3.4. Quy trình sử dụng
1. Khi có sự kiện nghiệp vụ, hệ thống tạo thông báo với người nhận, tiêu đề, nội dung và liên kết liên quan.
2. Thông báo được lưu vào bảng notifications ở trạng thái chưa xem.
3. Sau khi giao dịch cơ sở dữ liệu commit, hệ thống phát thông báo WebSocket tới người nhận đang kết nối.
4. Người dùng mở trang Thông báo (/notifications) để xem lịch sử mới nhất trước.
5. Khi chọn một thông báo, hệ thống kiểm tra quyền sở hữu, đánh dấu đã xem và chuyển đến chức năng liên quan.
6. Người dùng có thể chọn Đánh dấu đã đọc hết để cập nhật toàn bộ thông báo của mình.
3.5. Thành phần kỹ thuật và bảo mật
- NotificationService.send(): lưu thông báo và phát NotificationCreatedEvent.
- NotificationService.notifyManagers(): gửi tới các quản lý đang hoạt động, không bị khóa của bưu cục.
- NotificationService.list(), countUnseen(), open(), markAllSeen(): danh sách, đếm chưa xem, mở và đánh dấu đã xem.
- RealtimeListener: xử lý sự kiện AFTER_COMMIT và gửi qua /user/queue/notifications.
- AccountController: GET /notifications, GET /notifications/{id}, POST /notifications/read-all.
- NotificationRepository và account/notifications.jsp: truy vấn và hiển thị.
- Bảng notifications: user_id, title, content, link, seen; thời điểm tạo được kế thừa từ BaseEntity.
- Thông báo riêng tư: người dùng không được mở thông báo của tài khoản khác. Người dùng ngoại tuyến có thể xem thông báo đã lưu khi đăng nhập lại. Đây là thông báo trong ứng dụng, không đồng nghĩa với gửi email hoặc SMS.
4. Chức năng chat
4.1. Mục đích
Cho phép trao đổi theo từng vận đơn giữa người gửi, nhân viên giao hàng và bưu cục để giải đáp thắc mắc, phối hợp giao nhận và lưu lại lịch sử trao đổi.
4.2. Phân quyền
Vai trò	Phạm vi chat
CUSTOMER	Vận đơn của chính mình
SHIPPER	Vận đơn được phân công lấy hoặc giao
MANAGER	Vận đơn có bưu cục gốc, đích hoặc hiện tại thuộc quản lý
ADMIN	Tất cả vận đơn theo quy tắc ShipmentAccess
4.3. Quy trình sử dụng
1. Người dùng đăng nhập và mở trang chi tiết vận đơn (/shipments/{id}) mà mình được quyền truy cập.
2. Hệ thống tải lịch sử tin nhắn của vận đơn theo thứ tự ID tăng dần.
3. Người dùng nhập nội dung vào khung chat và gửi.
4. ChatService kiểm tra quyền truy cập, từ chối nội dung null, rỗng hoặc chỉ có khoảng trắng; từ chối nội dung dài hơn 1.000 ký tự.
5. Nội dung hợp lệ được cắt khoảng trắng đầu/cuối và lưu vào bảng chat_messages cùng mã vận đơn và người gửi.
6. Hệ thống phát ChatPostedEvent và gửi thông báo cho phía còn lại.
7. Sau khi giao dịch commit, tin nhắn được phát đến những người đang đăng ký kênh chat của vận đơn. Khi mở lại trang, lịch sử được đọc từ cơ sở dữ liệu.
4.4. Kỹ thuật WebSocket/STOMP
- Endpoint kết nối: /ws (SockJS).
- Kênh gửi: /app/chat/{shipmentId}, payload JSON dạng {"content":"Nội dung tin nhắn"}.
- Kênh nhận: /topic/chat.{shipmentId}.
- ChatController.send(): tiếp nhận tin nhắn STOMP và gọi ChatService.post().
- ChatService.messages(): đọc lịch sử sau khi kiểm tra quyền.
- ShipmentAccess: xác định phạm vi truy cập theo vai trò.
- StompSecurityInterceptor: kiểm tra đăng ký kênh, xác thực người gửi và giới hạn đích gửi; ChatService kiểm tra tiếp quyền trên vận đơn.
- RealtimeListener: phát tin sau khi dữ liệu commit.
- ChatMessage và ChatMessageRepository: lưu/truy vấn tin nhắn.
- shipment/detail.jsp: giao diện chat.
- Dữ liệu chính: shipment_id, author_id, content, created_at.
Chat hiện tại là chat theo vận đơn, không phải chat riêng tùy ý giữa hai tài khoản. Khi khách nhắn, thông báo gửi cho quản lý bưu cục hiện tại hoặc bưu cục gốc; khi nhân viên nhắn, thông báo gửi cho người gửi. Việc nhắn yêu cầu đổi giờ hoặc địa chỉ không tự động sửa vận đơn.
5. Kịch bản kiểm thử đề xuất
Mã	Chức năng	Kịch bản	Kết quả mong đợi
CASH-01	Nộp tiền	Shipper có khoản HELD, quản lý đúng bưu cục xác nhận	Toàn bộ khoản phù hợp sang SUBMITTED, ghi nhận thời điểm và người nhận; shipper nhận thông báo
CASH-02	Nộp tiền	Xác nhận lại khi không còn khoản HELD	Từ chối và báo không còn khoản tiền
CASH-03	Nộp tiền	Quản lý khác bưu cục xác nhận khoản không thuộc phạm vi	Không cập nhật khoản tiền ngoài phạm vi
COD-01	COD	Vận đơn COD giao thành công	COD chuyển COLLECTED, tạo khoản thu hộ
COD-02	COD	COD đã SUBMITTED, quản lý bưu cục gốc trả khách	COD chuyển PAID, lưu thời gian và gửi thông báo
COD-03	COD	COD đang WAITING hoặc COLLECTED, chưa nộp bưu cục	Không được đưa vào nhóm cần trả
COD-04	COD	Xác nhận lại khi không còn COD SUBMITTED	Từ chối, không trả lần nữa
NOTI-01	Thông báo	Phát sinh sự kiện hợp lệ	Lưu đúng người nhận và xuất hiện trong lịch sử
NOTI-02	Thông báo	Mở thông báo hoặc đánh dấu đã đọc hết	Cập nhật trạng thái seen và số lượng chưa xem khi tải lại
NOTI-03	Thông báo	Mở ID thông báo của người khác	Không tìm thấy thông báo trong phạm vi người dùng
CHAT-01	Chat	Gửi tin hợp lệ từ hai phiên có quyền truy cập	Tin được lưu và phát tới kênh chat tương ứng
CHAT-02	Chat	Tin rỗng hoặc chỉ khoảng trắng	Bị từ chối, không lưu tin
CHAT-03	Chat	Tin dài 1.001 ký tự	Bị từ chối, không lưu tin
CHAT-04	Chat	Tài khoản không có quyền đăng ký hoặc gửi chat của vận đơn	Không nhận/gửi được tin của vận đơn đó
CHAT-05	Chat	Tải lại trang chi tiết	Lịch sử tin nhắn đã gửi được hiển thị
Các kịch bản trên là kết quả dự kiến dựa trên source, chưa phải kết quả chạy kiểm thử thực tế.
6. Kết luận
Bốn chức năng kết hợp thành quy trình quản lý dòng tiền và trao đổi thông tin trong UTEExpress. Nộp tiền kiểm soát tiền mặt shipper thu, trả COD giúp theo dõi khoản thu hộ của người gửi, thông báo chuyển tải sự kiện và chat hỗ trợ trao đổi theo từng vận đơn. Hệ thống sử dụng Spring MVC, Spring Data JPA, JSP và WebSocket/STOMP để liên kết xử lý nghiệp vụ, dữ liệu và giao diện người dùng.
