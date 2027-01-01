<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Gói dịch vụ"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>${empty form.id ? 'Thêm gói dịch vụ' : 'Sửa gói dịch vụ'}</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<form action="${ctx}/admin/packages" method="post" style="max-width: 760px" novalidate>
    <input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="id" value="${form.id}">
    <div class="row g-3">
    <div class="col-md-4">
        <div class="${not empty errors.code ? 'has-error' : ''}">
        <label class="form-label" for="code">Mã gói</label>
        <c:if test="${not empty errors.code}"><p class="field-error" id="code-error">${errors.code}</p></c:if>
        <input class="form-control" type="text" id="code" name="code" value="${fn:escapeXml(form.code)}" maxlength="20">
        </div>
    </div>
    <div class="col-md-8">
        <div class="${not empty errors.name ? 'has-error' : ''}">
        <label class="form-label" for="name">Tên gói</label>
        <c:if test="${not empty errors.name}"><p class="field-error" id="name-error">${errors.name}</p></c:if>
        <input class="form-control" type="text" id="name" name="name" value="${fn:escapeXml(form.name)}" maxlength="100">
        </div>
    </div>
    <div class="col-12">
        <div class="${not empty errors.description ? 'has-error' : ''}">
        <label class="form-label" for="description">Mô tả</label>
        <c:if test="${not empty errors.description}"><p class="field-error" id="description-error">${errors.description}</p></c:if>
        <input class="form-control" type="text" id="description" name="description" value="${fn:escapeXml(form.description)}" maxlength="255">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.multiplier ? 'has-error' : ''}">
        <label class="form-label" for="multiplier">Hệ số cước</label>
        <c:if test="${not empty errors.multiplier}"><p class="field-error" id="multiplier-error">${errors.multiplier}</p></c:if>
        <input class="form-control" type="number" id="multiplier" name="multiplier" value="${fn:escapeXml(form.multiplier)}" step="0.05" min="0.1" max="10">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.innerDays ? 'has-error' : ''}">
        <label class="form-label" for="innerDays">Nội tỉnh (ngày)</label>
        <c:if test="${not empty errors.innerDays}"><p class="field-error" id="innerDays-error">${errors.innerDays}</p></c:if>
        <input class="form-control" type="number" id="innerDays" name="innerDays" value="${fn:escapeXml(form.innerDays)}" min="0" max="30">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.intraDays ? 'has-error' : ''}">
        <label class="form-label" for="intraDays">Nội miền (ngày)</label>
        <c:if test="${not empty errors.intraDays}"><p class="field-error" id="intraDays-error">${errors.intraDays}</p></c:if>
        <input class="form-control" type="number" id="intraDays" name="intraDays" value="${fn:escapeXml(form.intraDays)}" min="0" max="30">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.interDays ? 'has-error' : ''}">
        <label class="form-label" for="interDays">Liên miền (ngày)</label>
        <c:if test="${not empty errors.interDays}"><p class="field-error" id="interDays-error">${errors.interDays}</p></c:if>
        <input class="form-control" type="number" id="interDays" name="interDays" value="${fn:escapeXml(form.interDays)}" min="0" max="30">
        </div>
    </div>
    <div class="col-12"><div class="form-check"><input type="hidden" name="_active" value="on"><input class="form-check-input" type="checkbox" id="active" name="active" value="true" ${form.active ? 'checked' : ''}><label class="form-check-label" for="active">Đang bán</label></div></div>
    </div>
    <button class="btn btn-primary mt-4" type="submit">Lưu gói</button>
    <a class="btn btn-line mt-4" href="${ctx}/admin/pricing">Quay lại</a>
</form>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
