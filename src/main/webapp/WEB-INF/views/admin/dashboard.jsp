<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tổng quan hệ thống"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head">
    <h1>Tổng quan hệ thống</h1>
    <nav class="btn-group" aria-label="Khoảng thời gian">
        <c:forEach items="${fn:split('7,14,30', ',')}" var="n"><a class="btn ${n == days ? 'btn-primary' : 'btn-line'}" href="?days=${n}">${n} ngày</a></c:forEach>
    </nav>
</div>
<div class="row g-5">
    <div class="col-lg-8">
        <div class="block">
            <div class="block-head"><h2>Doanh thu cước</h2><strong class="num">${u:money(totalRevenue)} từ ${totalCount} đơn</strong></div>
            <div data-title="Doanh thu cước theo ngày" data-unit="đ" data-chart='[<c:forEach items="${series}" var="p" varStatus="i">{"label":"${p.label}","value":${p.revenue}}${i.last ? '' : ','}</c:forEach>]'></div>
        </div>
        <div class="block">
            <h2 class="mb-3">Bưu cục gửi nhiều nhất</h2>
            <c:if test="${empty topBranches}"><p class="soft">Chưa có đơn nào trong khoảng thời gian này.</p></c:if>
            <c:if test="${not empty topBranches}"><div class="table-wrap"><table class="table-ute">
                <thead><tr><th>Bưu cục</th><th class="end">Số đơn</th><th class="end">Cước</th><th style="width: 34%"></th></tr></thead>
                <tbody><c:forEach items="${topBranches}" var="b"><tr><td><c:out value="${b.name}"/></td><td class="end">${b.count}</td><td class="end">${u:money(b.revenue)}</td><td class="align-middle"><div class="meter"><i style="width: ${topBranches[0].revenue == 0 ? 0 : b.revenue * 100 / topBranches[0].revenue}%"></i></div></td></tr></c:forEach></tbody>
            </table></div></c:if>
        </div>
    </div>
    <div class="col-lg-4">
        <div class="block">
            <div class="block-head"><h2>Vận đơn theo trạng thái</h2><span class="num">${counts['ALL']}</span></div>
            <dl class="facts num"><c:forEach items="${statuses}" var="o"><c:if test="${counts[o.name()] > 0}"><div style="grid-template-columns: 1fr auto"><dt><a href="${ctx}/admin/shipments?status=${o}">${o.label}</a></dt><dd>${counts[o.name()]}</dd></div></c:if></c:forEach></dl>
        </div>
        <div class="block">
            <h2>Tài khoản</h2>
            <dl class="facts num">
                <div style="grid-template-columns: 1fr auto"><dt><a href="${ctx}/admin/users?role=CUSTOMER">Khách hàng</a></dt><dd>${userCounts['CUSTOMER']}</dd></div>
                <div style="grid-template-columns: 1fr auto"><dt><a href="${ctx}/admin/users?role=SHIPPER">Nhân viên giao nhận</a></dt><dd>${userCounts['SHIPPER']}</dd></div>
                <div style="grid-template-columns: 1fr auto"><dt><a href="${ctx}/admin/users?role=MANAGER">Quản lý bưu cục</a></dt><dd>${userCounts['MANAGER']}</dd></div>
            </dl>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
