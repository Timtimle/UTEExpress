<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Việc cần làm"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><div><h1>Việc cần làm</h1><p>Hôm nay đã giao ${deliveredToday} đơn, đang giữ <a href="${ctx}/shipper/cash">${u:money(cashHeld)}</a></p></div></div>
<nav class="tabs-line" aria-label="Loại việc">
    <a class="${tab == 'delivery' ? 'active' : ''}" href="${ctx}/shipper/tasks?tab=delivery">Giao hàng<span>${fn:length(deliveries)}</span></a>
    <a class="${tab == 'pickup' ? 'active' : ''}" href="${ctx}/shipper/tasks?tab=pickup">Lấy hàng<span>${fn:length(pickups)}</span></a>
</nav>
<div style="max-width: 640px">
<c:choose>
    <c:when test="${tab == 'pickup'}">
        <c:if test="${empty pickups}"><div class="empty"><p>Chưa có đơn nào cần lấy. Khi bưu cục phân công, bạn sẽ nhận được thông báo.</p></div></c:if>
        <c:forEach items="${pickups}" var="s">
        <article class="task">
            <div class="task-top"><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><span class="st st-${s.status.tone}">${s.status.label}</span></div>
            <div class="task-body">
                <address><c:out value="${s.senderAddress}"/>, <c:out value="${s.senderProvince.name}"/></address>
                <c:out value="${s.senderName}"/>, <c:out value="${s.goodsName}"/>, ${u:weight(s.weight)}
                <c:if test="${not empty s.note}"><div class="soft">Ghi chú: <c:out value="${s.note}"/></div></c:if>
            </div>
            <c:if test="${s.feePayer == 'SENDER'}"><div class="task-cash"><span>Thu cước người gửi</span><strong>${u:money(s.totalFee)}</strong></div></c:if>
            <div class="task-act"><a class="btn btn-line" href="tel:${fn:escapeXml(s.senderPhone)}"><i class="ti ti-phone" aria-hidden="true"></i>Gọi</a><form action="${ctx}/shipper/shipments/${s.id}/pickup" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit">Đã lấy hàng</button></form></div>
        </article>
        </c:forEach>
    </c:when>
    <c:otherwise>
        <c:if test="${empty deliveries}"><div class="empty"><p>Chưa có đơn nào cần giao. Khi bưu cục phân công, bạn sẽ nhận được thông báo.</p></div></c:if>
        <c:forEach items="${deliveries}" var="s">
        <article class="task">
            <div class="task-top"><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><span class="st st-${s.status.tone}">${s.status.label}</span></div>
            <div class="task-body">
                <address><c:out value="${s.receiverAddress}"/>, <c:out value="${s.receiverProvince.name}"/></address>
                <c:out value="${s.receiverName}"/>, <c:out value="${s.goodsName}"/>, ${u:weight(s.weight)}
                <c:if test="${not empty s.note}"><div class="soft">Ghi chú: <c:out value="${s.note}"/></div></c:if>
            </div>
            <div class="task-cash"><span>Thu người nhận</span><strong>${u:money(s.amountToCollect)}</strong></div>
            <div class="task-act"><a class="btn btn-line" href="tel:${fn:escapeXml(s.receiverPhone)}"><i class="ti ti-phone" aria-hidden="true"></i>Gọi</a><c:choose><c:when test="${s.status == 'DELIVERY_ASSIGNED'}"><form action="${ctx}/shipper/shipments/${s.id}/start" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit">Bắt đầu giao</button></form></c:when><c:otherwise><a class="btn btn-primary" href="${ctx}/shipments/${s.id}">Báo kết quả</a></c:otherwise></c:choose></div>
        </article>
        </c:forEach>
    </c:otherwise>
</c:choose>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
