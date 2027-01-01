<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tổng quan"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head">
    <h1>Chào <c:out value="${me.fullName}"/></h1>
    <a class="btn btn-primary" href="${ctx}/customer/shipments/new"><i class="ti ti-plus" aria-hidden="true"></i>Tạo vận đơn</a>
</div>
<ul class="queue">
    <li><a class="${counts['PENDING'] + counts['PICKUP_ASSIGNED'] == 0 ? 'zero' : ''}" href="${ctx}/customer/shipments?status=PENDING"><strong>${counts['PENDING'] + counts['PICKUP_ASSIGNED']}</strong>chờ lấy hàng</a></li>
    <li><a class="${counts['PICKED_UP'] + counts['IN_WAREHOUSE'] + counts['IN_TRANSIT'] == 0 ? 'zero' : ''}" href="${ctx}/customer/shipments?status=IN_TRANSIT"><strong>${counts['PICKED_UP'] + counts['IN_WAREHOUSE'] + counts['IN_TRANSIT']}</strong>đang trên đường</a></li>
    <li><a class="${counts['DELIVERY_ASSIGNED'] + counts['OUT_FOR_DELIVERY'] == 0 ? 'zero' : ''}" href="${ctx}/customer/shipments?status=OUT_FOR_DELIVERY"><strong>${counts['DELIVERY_ASSIGNED'] + counts['OUT_FOR_DELIVERY']}</strong>đang giao</a></li>
    <li><a class="${counts['DELIVERY_FAILED'] + counts['RETURNING'] == 0 ? 'zero' : ''}" href="${ctx}/customer/shipments?status=DELIVERY_FAILED"><strong>${counts['DELIVERY_FAILED'] + counts['RETURNING']}</strong>cần chú ý</a></li>
    <li><a class="${counts['DELIVERED'] == 0 ? 'zero' : ''}" href="${ctx}/customer/shipments?status=DELIVERED"><strong>${counts['DELIVERED']}</strong>đã giao</a></li>
</ul>
<div class="row g-5">
    <div class="col-lg-8">
        <div class="block">
            <div class="block-head"><h2>Vận đơn gần đây</h2><a href="${ctx}/customer/shipments">Xem tất cả</a></div>
            <c:choose>
                <c:when test="${empty recent}"><div class="empty"><p>Bạn chưa gửi đơn nào. Tạo vận đơn đầu tiên, shipper sẽ đến tận nơi lấy hàng.</p><a class="btn btn-primary" href="${ctx}/customer/shipments/new">Tạo vận đơn</a></div></c:when>
                <c:otherwise><div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Vận đơn</th><th>Người nhận</th><th class="end">COD</th><th>Trạng thái</th></tr></thead>
        <tbody>
        <c:forEach items="${recent}" var="s">
            <tr><td><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><small>${u:dt(s.createdAt)}</small></td><td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverProvince.name}"/></small></td><td class="end">${u:num(s.codAmount)}</td><td><span class="st st-${s.status.tone}">${s.status.label}</span></td></tr>
        </c:forEach>
        </tbody>
    </table></div></c:otherwise>
            </c:choose>
        </div>
    </div>
    <div class="col-lg-4">
        <div class="block">
            <div class="block-head"><h2>Tiền thu hộ</h2><a href="${ctx}/customer/cod">Chi tiết</a></div>
            <dl class="facts num">
                <div><dt>Chờ thu</dt><dd>${u:money(codWaiting)}</dd></div>
                <div><dt>Đã thu, sắp trả bạn</dt><dd><strong>${u:money(codOnTheWay)}</strong></dd></div>
            </dl>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
