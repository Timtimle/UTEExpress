<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Điều phối đơn"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Điều phối đơn</h1><c:if test="${tab == 'TRANSFER' or tab == 'RETURN'}"><a class="btn btn-primary" href="${ctx}/manager/trips/new"><i class="ti ti-truck-delivery" aria-hidden="true"></i>Xếp chuyến trung chuyển</a></c:if></div>
<div data-branch="${me.branchId}"><div class="flash" data-stale hidden role="status">Dữ liệu vừa thay đổi. <a href="">Tải lại trang</a> để thao tác tiếp.</div></div>
<nav class="tabs-line" aria-label="Hàng chờ">
    <c:forEach items="${tabs}" var="t"><a class="${t == tab ? 'active' : ''}" href="${ctx}/manager/shipments?tab=${t}">${t.label}<span>${tabCounts[t.name()]}</span></a></c:forEach>
</nav>
<form method="get" class="filters">
    <input type="hidden" name="tab" value="${tab}">
    <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(filter.keyword)}" placeholder="Mã đơn, tên hoặc số điện thoại" aria-label="Từ khóa">
    <c:if test="${tab == 'ALL'}"><select class="form-select" name="status" aria-label="Trạng thái"><option value="">Mọi trạng thái</option><c:forEach items="${statuses}" var="o"><option value="${o}" ${o == filter.status ? 'selected' : ''}>${o.label}</option></c:forEach></select></c:if>
    <label class="d-flex align-items-center gap-2">Từ <input class="form-control" type="date" name="from" value="${filter.from}"></label>
    <label class="d-flex align-items-center gap-2">đến <input class="form-control" type="date" name="to" value="${filter.to}"></label>
    <button class="btn btn-line" type="submit">Lọc</button>
</form>
<c:set var="canPick" value="${tab == 'PICKUP' or tab == 'RECEIVE' or tab == 'DELIVER'}"/>
<c:choose>
    <c:when test="${empty result.content}"><div class="empty"><p>Hàng chờ này đang trống.</p></div></c:when>
    <c:otherwise>
    <form method="post" data-batch>
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <c:if test="${canPick}">
            <div class="batchbar">
                <span>Đã chọn <strong data-picked>0</strong> đơn</span>
                <c:if test="${tab != 'RECEIVE'}">
                    <select class="form-select" name="shipperId" aria-label="Nhân viên giao nhận"><option value="">Chọn nhân viên</option><c:forEach items="${shippers}" var="p"><option value="${p.id}"><c:out value="${p.fullName}"/></option></c:forEach></select>
                </c:if>
                <c:if test="${tab == 'PICKUP'}"><button class="btn btn-sm" type="submit" formaction="${ctx}/manager/shipments/assign-pickup">Phân công lấy</button></c:if>
                <c:if test="${tab == 'RECEIVE'}"><button class="btn btn-sm" type="submit" formaction="${ctx}/manager/shipments/receive">Nhập kho</button></c:if>
                <c:if test="${tab == 'DELIVER'}"><button class="btn btn-sm" type="submit" formaction="${ctx}/manager/shipments/assign-delivery">Phân công giao</button></c:if>
                <button class="cancel" type="button" data-pick-none>Bỏ chọn</button>
            </div>
        </c:if>
        <div class="table-wrap"><table class="table-ute">
            <thead><tr>
                <c:if test="${canPick}"><th class="pick"><input class="form-check-input" type="checkbox" data-pick-all aria-label="Chọn tất cả"></th></c:if>
                <th>Vận đơn</th><th>Lấy tại</th><th>Giao đến</th><th class="end">Thu người nhận</th><th>Nhân viên</th><th>Trạng thái</th>
            </tr></thead>
            <tbody>
            <c:forEach items="${result.content}" var="s">
                <tr>
                    <c:if test="${canPick}"><td class="pick"><input class="form-check-input" type="checkbox" name="ids" value="${s.id}" aria-label="Chọn ${s.trackingCode}"></td></c:if>
                    <td><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a><small><c:out value="${s.servicePackage.name}"/>, ${u:weight(s.weight)}</small></td>
                    <td><c:out value="${s.senderName}"/><small><c:out value="${s.senderAddress}"/></small></td>
                    <td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverAddress}"/>, <c:out value="${s.receiverProvince.name}"/></small></td>
                    <td class="end">${u:num(s.amountToCollect)}</td>
                    <c:set var="staff" value="${empty s.deliveryShipper ? s.pickupShipper : s.deliveryShipper}"/>
                    <td><c:out value="${empty staff ? 'Chưa có' : staff.fullName}"/></td>
                    <td><span class="st st-${s.status.tone}">${s.status.label}</span><c:if test="${s.overdue}"><small>Quá hẹn ${u:date(s.expectedDeliveryDate)}</small></c:if></td>
                </tr>
            </c:forEach>
            </tbody>
        </table></div>
    </form>
    <%@ include file="/WEB-INF/views/common/pager.jspf" %>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
