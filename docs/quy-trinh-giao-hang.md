# Quy trình lấy hàng, trung chuyển, giao hàng, hoàn hàng

## 1. Lấy hàng
1. Quản lý bưu cục gửi phân công shipper: PENDING > PICKUP_ASSIGNED.
2. Shipper xác nhận đã lấy: PICKED_UP. Nếu người gửi trả cước thì thu tại đây.
3. Không lấy được: shipper nhập lý do, đơn về PENDING.
4. Quản lý nhập kho: IN_WAREHOUSE.

## 2. Trung chuyển
1. Quản lý gửi chọn bưu cục đến, xe, tài xế, kiện hàng rồi xuất bến: IN_TRANSIT.
2. Quản lý bưu cục đến nhận chuyến: IN_WAREHOUSE.

## 3. Giao hàng
1. Quản lý bưu cục giao phân công shipper: DELIVERY_ASSIGNED.
2. Shipper bắt đầu giao: OUT_FOR_DELIVERY, số lần giao tăng 1.
3. Giao thành công: DELIVERED. Thu tiền người nhận, ảnh xác nhận không bắt buộc.
4. Giao không thành công: nhập lý do, DELIVERY_FAILED.

## 4. Giao lại và hoàn hàng
- Giao lại: DELIVERY_FAILED > DELIVERY_ASSIGNED, tối đa 3 lần giao.
- Hoàn hàng: DELIVERY_FAILED > RETURNING, hủy thu hộ đang chờ.
- Hàng được trung chuyển về bưu cục gửi, trả người gửi: RETURNED. Thu cước nếu chưa trả.
