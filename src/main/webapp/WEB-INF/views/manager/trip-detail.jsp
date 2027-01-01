<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Chuyến ${trip.code}"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<c:set var="t" value="${trip}"/>
<div class="page-head">
    <div><h1 class="code">${t.code}</h1><p><c:out value="${t.fromBranch.name}"/> đến <c:out value="${t.toBranch.name}"/></p></div>
    <span class="st st-${t.status == 'ARRIVED' ? 'done' : 'move'}">${t.status.label}</span>
</div>
<c:if test="${t.status == 'IN_TRANSIT' and t.toBranch.id == me.branchId}">
    <div class="do-next"><h2>Xe đã tới nơi?</h2><p>Đối chiếu số kiện trên xe với danh sách bên dưới trước khi xác nhận.</p><form action="${ctx}/manager/trips/${t.id}/arrive" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit" data-confirm="Xác nhận đã nhận đủ ${fn:length(t.shipments)} kiện của chuyến này?">Nhận chuyến và nhập kho</button></form></div>
</c:if>
<div class="row g-5">
    <div class="col-lg-4">
        <div class="block"><h2>Thông tin chuyến</h2>
        <dl class="facts">
            <div><dt>Biển số</dt><dd><c:out value="${t.vehiclePlate}"/></dd></div>
            <div><dt>Tài xế</dt><dd><c:out value="${t.driverName}"/><c:if test="${not empty t.driverPhone}">, <a href="tel:${fn:escapeXml(t.driverPhone)}"><c:out value="${t.driverPhone}"/></a></c:if></dd></div>
            <div><dt>Xuất bến</dt><dd>${u:dt(t.departedAt)}</dd></div>
            <div><dt>Đến nơi</dt><dd>${empty t.arrivedAt ? 'Chưa đến' : u:dt(t.arrivedAt)}</dd></div>
            <div><dt>Người lập</dt><dd><c:out value="${t.createdBy.fullName}"/></dd></div>
        </dl></div>
    </div>
    <div class="col-lg-8">
        <div class="block"><h2>${fn:length(t.shipments)} kiện trên xe</h2>
        <div class="table-wrap"><table class="table-ute">
            <thead><tr><th>Vận đơn</th><th>Người nhận</th><th class="end">Khối lượng</th><th>Trạng thái hiện tại</th></tr></thead>
            <tbody><c:forEach items="${t.shipments}" var="s">
                <tr><td><c:choose>
                        <c:when test="${s.originBranch.id == me.branchId or s.destinationBranch.id == me.branchId or s.currentBranch.id == me.branchId}"><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a></c:when>
                        <c:otherwise><span class="code">${s.trackingCode}</span></c:otherwise>
                    </c:choose></td>
                    <td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverProvince.name}"/></small></td><td class="end">${u:weight(s.weight)}</td><td><span class="st st-${s.status.tone}">${s.status.label}</span></td></tr>
            </c:forEach></tbody>
        </table></div></div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
