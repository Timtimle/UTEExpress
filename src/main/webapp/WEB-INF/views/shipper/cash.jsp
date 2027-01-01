<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tiền đang giữ"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><div><h1>Bạn đang giữ ${u:money(total)}</h1><p>Nộp lại cho quản lý bưu cục vào cuối ca. Quản lý xác nhận thì khoản tiền tự chuyển xuống phần đã nộp.</p></div></div>
<div class="block">
    <h2>Chưa nộp</h2>
    <c:choose>
    <c:when test="${empty held}"><div class="empty"><p>Bạn không còn giữ khoản nào.</p></div></c:when>
    <c:otherwise><div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Vận đơn</th><th>Loại tiền</th><th>Thu lúc</th><th class="end">Số tiền</th></tr></thead>
        <tbody><c:forEach items="${held}" var="k"><tr><td><a class="code" href="${ctx}/shipments/${k.shipment.id}">${k.shipment.trackingCode}</a></td><td>${k.type.label}</td><td class="nowrap">${u:dt(k.createdAt)}</td><td class="end">${u:money(k.amount)}</td></tr></c:forEach></tbody>
    </table></div></c:otherwise>
    </c:choose>
</div>
<c:if test="${not empty result.content}">
<div class="block">
    <h2>Đã nộp</h2>
    <div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Vận đơn</th><th>Loại tiền</th><th>Nộp lúc</th><th class="end">Số tiền</th></tr></thead>
        <tbody><c:forEach items="${result.content}" var="k"><tr><td><a class="code" href="${ctx}/shipments/${k.shipment.id}">${k.shipment.trackingCode}</a></td><td>${k.type.label}</td><td class="nowrap">${u:dt(k.submittedAt)}</td><td class="end">${u:money(k.amount)}</td></tr></c:forEach></tbody>
    </table></div>
    <%@ include file="/WEB-INF/views/common/pager.jspf" %>
</div>
</c:if>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
