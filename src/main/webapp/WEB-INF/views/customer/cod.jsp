<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tiền thu hộ"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><div><h1>Tiền thu hộ</h1><p>Shipper thu của người nhận, nộp về bưu cục, sau đó bưu cục trả lại cho bạn.</p></div></div>
<ul class="queue">
    <li><div><strong>${u:money(codWaiting)}</strong>chờ thu</div></li>
    <li><div><strong>${u:money(codOnTheWay)}</strong>đã thu, sắp trả bạn</div></li>
    <li><div><strong>${u:money(codPaid)}</strong>đã trả bạn</div></li>
</ul>
<form method="get" class="filters">
    <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(filter.keyword)}" placeholder="Mã đơn, tên hoặc số điện thoại" aria-label="Từ khóa">
    <select class="form-select" name="codStatus" aria-label="Tình trạng tiền"><option value="">Mọi tình trạng</option><c:forEach items="${codStatuses}" var="o"><c:if test="${o != 'NONE'}"><option value="${o}" ${o == filter.codStatus ? 'selected' : ''}>${o.label}</option></c:if></c:forEach></select>
    <label class="d-flex align-items-center gap-2">Từ <input class="form-control" type="date" name="from" value="${filter.from}"></label>
    <label class="d-flex align-items-center gap-2">đến <input class="form-control" type="date" name="to" value="${filter.to}"></label>
    <button class="btn btn-line" type="submit">Lọc</button>
</form>
<c:choose>
    <c:when test="${empty result.content}"><div class="empty"><p>Chưa có vận đơn thu hộ nào khớp.</p></div></c:when>
    <c:otherwise>
    <div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Vận đơn</th><th>Người nhận</th><th class="end">COD</th><th>Tình trạng tiền</th><th>Trạng thái</th></tr></thead>
        <tbody>
        <c:forEach items="${result.content}" var="s">
            <tr><td><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><small>${u:dt(s.createdAt)}</small></td><td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverProvince.name}"/></small></td><td class="end">${u:num(s.codAmount)}</td><td>${s.codStatus.label}<c:if test="${not empty s.codPaidAt}"><small>${u:dt(s.codPaidAt)}</small></c:if></td><td><span class="st st-${s.status.tone}">${s.status.label}</span></td></tr>
        </c:forEach>
        </tbody>
    </table></div>
    <%@ include file="/WEB-INF/views/common/pager.jspf" %>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
