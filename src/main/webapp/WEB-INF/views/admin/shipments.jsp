<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Vận đơn toàn hệ thống"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Vận đơn</h1></div>
<form method="get" class="filters">
    <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(filter.keyword)}" placeholder="Mã đơn, tên hoặc số điện thoại" aria-label="Từ khóa">
    <select class="form-select" name="status" aria-label="Trạng thái"><option value="">Mọi trạng thái</option><c:forEach items="${statuses}" var="o"><option value="${o}" ${o == filter.status ? 'selected' : ''}>${o.label}</option></c:forEach></select>
    <label class="d-flex align-items-center gap-2">Từ <input class="form-control" type="date" name="from" value="${filter.from}"></label>
    <label class="d-flex align-items-center gap-2">đến <input class="form-control" type="date" name="to" value="${filter.to}"></label>
    <button class="btn btn-line" type="submit">Lọc</button>
    <button class="btn btn-line" type="submit" formaction="${ctx}/admin/shipments/export"><i class="ti ti-download" aria-hidden="true"></i>Xuất CSV</button>
</form>
<c:choose>
    <c:when test="${empty result.content}"><div class="empty"><p>Không có vận đơn nào khớp với điều kiện lọc.</p></div></c:when>
    <c:otherwise>
    <div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Vận đơn</th><th>Người gửi</th><th>Người nhận</th><th class="end">Cước</th><th class="end">COD</th><th>Trạng thái</th></tr></thead>
        <tbody>
        <c:forEach items="${result.content}" var="s">
            <tr><td><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><small>${u:dt(s.createdAt)}</small></td><td><c:out value="${s.senderName}"/><small><c:out value="${s.senderProvince.name}"/></small></td><td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverProvince.name}"/></small></td><td class="end">${u:num(s.totalFee)}</td><td class="end">${u:num(s.codAmount)}</td><td><span class="st st-${s.status.tone}">${s.status.label}</span></td></tr>
        </c:forEach>
        </tbody>
    </table></div>
    <%@ include file="/WEB-INF/views/common/pager.jspf" %>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
