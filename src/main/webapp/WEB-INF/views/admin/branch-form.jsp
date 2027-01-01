<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Bưu cục"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>${empty form.id ? 'Thêm bưu cục' : 'Sửa bưu cục'}</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<form action="${ctx}/admin/branches" method="post" style="max-width: 760px" novalidate>
    <input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="id" value="${form.id}">
    <div class="row g-3">
    <div class="col-md-4">
        <div class="${not empty errors.code ? 'has-error' : ''}">
        <label class="form-label" for="code">Mã bưu cục</label>
        <c:if test="${not empty errors.code}"><p class="field-error" id="code-error">${errors.code}</p></c:if>
        <input class="form-control" type="text" id="code" name="code" value="${fn:escapeXml(form.code)}" maxlength="20">
        </div>
    </div>
    <div class="col-md-8">
        <div class="${not empty errors.name ? 'has-error' : ''}">
        <label class="form-label" for="name">Tên bưu cục</label>
        <c:if test="${not empty errors.name}"><p class="field-error" id="name-error">${errors.name}</p></c:if>
        <input class="form-control" type="text" id="name" name="name" value="${fn:escapeXml(form.name)}" maxlength="150">
        </div>
    </div>
    <div class="col-12">
        <div class="${not empty errors.address ? 'has-error' : ''}">
        <label class="form-label" for="address">Địa chỉ</label>
        <c:if test="${not empty errors.address}"><p class="field-error" id="address-error">${errors.address}</p></c:if>
        <input class="form-control" type="text" id="address" name="address" value="${fn:escapeXml(form.address)}" maxlength="255">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.provinceId ? 'has-error' : ''}">
        <label class="form-label" for="provinceId">Tỉnh, thành phố</label>
        <c:if test="${not empty errors.provinceId}"><p class="field-error" id="provinceId-error">${errors.provinceId}</p></c:if>
        <select class="form-select" id="provinceId" name="provinceId">
            <option value="">Chọn</option>
            <c:forEach items="${provinces}" var="o"><option value="${o.id}" ${o.id == form.provinceId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.phone ? 'has-error' : ''}">
        <label class="form-label" for="phone">Điện thoại</label>
        <c:if test="${not empty errors.phone}"><p class="field-error" id="phone-error">${errors.phone}</p></c:if>
        <input class="form-control" type="tel" id="phone" name="phone" value="${fn:escapeXml(form.phone)}" maxlength="20">
        </div>
    </div>
    <div class="col-12"><div class="form-check"><input type="hidden" name="_hub" value="on"><input class="form-check-input" type="checkbox" id="hub" name="hub" value="true" ${form.hub ? 'checked' : ''}><label class="form-check-label" for="hub">Là kho trung chuyển</label><div class="form-text">Nhận hàng của các tỉnh cùng miền chưa có bưu cục</div></div></div>
    <div class="col-12"><div class="form-check"><input type="hidden" name="_active" value="on"><input class="form-check-input" type="checkbox" id="active" name="active" value="true" ${form.active ? 'checked' : ''}><label class="form-check-label" for="active">Đang hoạt động</label></div></div>
    </div>
    <button class="btn btn-primary mt-4" type="submit">Lưu bưu cục</button>
    <a class="btn btn-line mt-4" href="${ctx}/admin/branches">Quay lại</a>
</form>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
