<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Trung chuyển"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head">
    <div><h1>Chuyến trung chuyển</h1><p>${readyCount == 0 ? 'Không có kiện nào chờ chuyển đi' : ''}<c:if test="${readyCount > 0}">${readyCount} kiện trong kho đang chờ chuyển đi</c:if></p></div>
    <c:if test="${readyCount > 0}"><a class="btn btn-primary" href="${ctx}/manager/trips/new"><i class="ti ti-truck-delivery" aria-hidden="true"></i>Xếp chuyến mới</a></c:if>
</div>
<c:choose>
    <c:when test="${empty result.content}"><div class="empty"><p>Chưa có chuyến nào đi hoặc đến bưu cục này.</p></div></c:when>
    <c:otherwise>
    <div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Chuyến</th><th>Tuyến</th><th>Xe và tài xế</th><th class="end">Số kiện</th><th>Xuất bến</th><th>Trạng thái</th></tr></thead>
        <tbody>
        <c:forEach items="${result.content}" var="t">
            <tr>
                <td><a class="code" href="${ctx}/manager/trips/${t.id}">${t.code}</a><small>${t.toBranch.id == me.branchId ? 'Chuyến đến' : 'Chuyến đi'}</small></td>
                <td><c:out value="${t.fromBranch.name}"/><small>đến <c:out value="${t.toBranch.name}"/></small></td>
                <td><c:out value="${t.vehiclePlate}"/><small><c:out value="${t.driverName}"/></small></td>
                <td class="end">${shipmentCounts[t.id]}</td>
                <td class="nowrap">${u:dt(t.departedAt)}</td>
                <td><span class="st st-${t.status == 'ARRIVED' ? 'done' : 'move'}">${t.status.label}</span></td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
    <%@ include file="/WEB-INF/views/common/pager.jspf" %>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
