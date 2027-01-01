<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tổng quan bưu cục"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><div><h1><c:out value="${me.branchName}"/></h1><p>Những việc đang chờ xử lý tại bưu cục</p></div></div>
<div data-branch="${me.branchId}"><div class="flash" data-stale hidden role="status">Dữ liệu vừa thay đổi. <a href="">Tải lại trang</a> để thao tác tiếp.</div>
<ul class="queue">
    <c:forEach items="${tabs}" var="t"><c:if test="${t != 'ALL'}">
        <li><a class="${tabCounts[t.name()] == 0 ? 'zero' : ''}" href="${ctx}/manager/shipments?tab=${t}"><strong>${tabCounts[t.name()]}</strong>${fn:toLowerCase(t.label)}</a></li>
    </c:if></c:forEach>
    <li><a class="${incomingTrips == 0 ? 'zero' : ''}" href="${ctx}/manager/trips"><strong>${incomingTrips}</strong>chuyến đang đến</a></li>
</ul>
</div>
<div class="row g-5">
    <div class="col-lg-7">
        <div class="block">
            <h2 class="mb-3">Đơn gửi từ bưu cục trong 14 ngày</h2>
            <div data-title="Số đơn theo ngày" data-unit="đơn" data-chart='[<c:forEach items="${series}" var="p" varStatus="i">{"label":"${p.label}","value":${p.count}}${i.last ? '' : ','}</c:forEach>]'></div>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="block">
            <div class="block-head"><h2>Shipper đang giữ tiền</h2><a href="${ctx}/manager/cash">Đối soát</a></div>
            <c:if test="${empty held}"><p class="soft">Không ai còn giữ tiền của bưu cục.</p></c:if>
            <dl class="facts num"><c:forEach items="${held}" var="h"><div><dt><c:out value="${h.person.fullName}"/></dt><dd>${u:money(h.amount)}</dd></div></c:forEach></dl>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
