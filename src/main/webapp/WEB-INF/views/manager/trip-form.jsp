<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Xếp chuyến"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Xếp chuyến trung chuyển</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<c:choose>
<c:when test="${empty ready}"><div class="empty"><p>Trong kho không có kiện nào cần chuyển đi. Hàng sẽ xuất hiện ở đây sau khi nhập kho và có nơi giao ở bưu cục khác.</p><a class="btn btn-line" href="${ctx}/manager/shipments?tab=RECEIVE">Xem hàng chờ nhập kho</a></div></c:when>
<c:otherwise>
<form action="${ctx}/manager/trips" method="post" data-batch novalidate>
    <input type="hidden" name="_csrf" value="${_csrf.token}">
    <fieldset><legend>Xe và nơi đến</legend>
        <div class="row g-3">
    <div class="col-md-6">
        <div class="${not empty errors.toBranchId ? 'has-error' : ''}">
        <label class="form-label" for="toBranchId">Bưu cục đến</label>
        <c:if test="${not empty errors.toBranchId}"><p class="field-error" id="toBranchId-error">${errors.toBranchId}</p></c:if>
        <select class="form-select" id="toBranchId" name="toBranchId">
            <option value="">Chọn bưu cục</option>
            <c:forEach items="${branches}" var="o"><option value="${o.id}" ${o.id == form.toBranchId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        <div class="form-text">Kho trung chuyển nhận được mọi kiện; bưu cục thường chỉ nhận kiện của mình</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.vehiclePlate ? 'has-error' : ''}">
        <label class="form-label" for="vehiclePlate">Biển số xe</label>
        <c:if test="${not empty errors.vehiclePlate}"><p class="field-error" id="vehiclePlate-error">${errors.vehiclePlate}</p></c:if>
        <input class="form-control" type="text" id="vehiclePlate" name="vehiclePlate" value="${fn:escapeXml(form.vehiclePlate)}" maxlength="20" placeholder="51D-123.45">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.driverName ? 'has-error' : ''}">
        <label class="form-label" for="driverName">Tài xế</label>
        <c:if test="${not empty errors.driverName}"><p class="field-error" id="driverName-error">${errors.driverName}</p></c:if>
        <input class="form-control" type="text" id="driverName" name="driverName" value="${fn:escapeXml(form.driverName)}" maxlength="100">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.driverPhone ? 'has-error' : ''}">
        <label class="form-label" for="driverPhone">Số điện thoại tài xế</label>
        <c:if test="${not empty errors.driverPhone}"><p class="field-error" id="driverPhone-error">${errors.driverPhone}</p></c:if>
        <input class="form-control" type="tel" id="driverPhone" name="driverPhone" value="${fn:escapeXml(form.driverPhone)}" maxlength="20">
        </div>
    </div>
        </div>
    </fieldset>
    <fieldset id="shipmentIds"><legend>Kiện hàng lên xe (<span data-picked>0</span> đã chọn)</legend>
        <c:if test="${not empty errors.shipmentIds}"><p class="field-error" id="shipmentIds-error">${errors.shipmentIds}</p></c:if>
        <div class="table-wrap"><table class="table-ute">
            <thead><tr><th class="pick"><input class="form-check-input" type="checkbox" data-pick-all aria-label="Chọn tất cả"></th><th>Vận đơn</th><th>Cần đến</th><th>Người nhận</th><th class="end">Khối lượng</th><th>Trạng thái</th></tr></thead>
            <tbody>
            <c:forEach items="${ready}" var="s">
                <tr>
                    <td class="pick"><input class="form-check-input" type="checkbox" name="shipmentIds" value="${s.id}" ${form.shipmentIds.contains(s.id) ? 'checked' : ''} aria-label="Chọn ${s.trackingCode}"></td>
                    <td><a class="code" href="${ctx}/shipments/${s.id}">${s.trackingCode}</a></td>
                    <td><c:out value="${s.status == 'RETURNING' ? s.originBranch.name : s.destinationBranch.name}"/></td>
                    <td><c:out value="${s.receiverName}"/><small><c:out value="${s.receiverProvince.name}"/></small></td>
                    <td class="end">${u:weight(s.weight)}</td>
                    <td><span class="st st-${s.status.tone}">${s.status.label}</span></td>
                </tr>
            </c:forEach>
            </tbody>
        </table></div>
    </fieldset>
    <button class="btn btn-primary" type="submit">Xuất bến</button>
    <a class="btn btn-line" href="${ctx}/manager/trips">Quay lại</a>
</form>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
