<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Mã giảm giá"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>${empty form.id ? 'Thêm mã giảm giá' : 'Sửa mã giảm giá'}</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<form action="${ctx}/admin/vouchers" method="post" style="max-width: 760px" novalidate>
    <input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="id" value="${form.id}">
    <div class="row g-3">
    <div class="col-md-4">
        <div class="${not empty errors.code ? 'has-error' : ''}">
        <label class="form-label" for="code">Mã</label>
        <c:if test="${not empty errors.code}"><p class="field-error" id="code-error">${errors.code}</p></c:if>
        <input class="form-control" type="text" id="code" name="code" value="${fn:escapeXml(form.code)}" maxlength="30">
        </div>
    </div>
    <div class="col-md-8">
        <div class="${not empty errors.description ? 'has-error' : ''}">
        <label class="form-label" for="description">Mô tả</label>
        <c:if test="${not empty errors.description}"><p class="field-error" id="description-error">${errors.description}</p></c:if>
        <input class="form-control" type="text" id="description" name="description" value="${fn:escapeXml(form.description)}" maxlength="255">
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.discountType ? 'has-error' : ''}">
        <label class="form-label" for="discountType">Kiểu giảm</label>
        <c:if test="${not empty errors.discountType}"><p class="field-error" id="discountType-error">${errors.discountType}</p></c:if>
        <select class="form-select" id="discountType" name="discountType">
            <c:forEach items="${discountTypes}" var="o"><option value="${o}" ${o == form.discountType ? 'selected' : ''}><c:out value="${o.label}"/></option></c:forEach>
        </select>
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.discountValue ? 'has-error' : ''}">
        <label class="form-label" for="discountValue">Mức giảm</label>
        <c:if test="${not empty errors.discountValue}"><p class="field-error" id="discountValue-error">${errors.discountValue}</p></c:if>
        <input class="form-control" type="number" id="discountValue" name="discountValue" value="${fn:escapeXml(form.discountValue)}" min="1">
        <div class="form-text">Phần trăm hoặc số đồng</div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.maxDiscount ? 'has-error' : ''}">
        <label class="form-label" for="maxDiscount">Giảm tối đa (đ)</label>
        <c:if test="${not empty errors.maxDiscount}"><p class="field-error" id="maxDiscount-error">${errors.maxDiscount}</p></c:if>
        <input class="form-control" type="number" id="maxDiscount" name="maxDiscount" value="${fn:escapeXml(form.maxDiscount)}" min="0">
        <div class="form-text">0 là không giới hạn</div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.minFee ? 'has-error' : ''}">
        <label class="form-label" for="minFee">Cước tối thiểu (đ)</label>
        <c:if test="${not empty errors.minFee}"><p class="field-error" id="minFee-error">${errors.minFee}</p></c:if>
        <input class="form-control" type="number" id="minFee" name="minFee" value="${fn:escapeXml(form.minFee)}" min="0">
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.startDate ? 'has-error' : ''}">
        <label class="form-label" for="startDate">Bắt đầu</label>
        <c:if test="${not empty errors.startDate}"><p class="field-error" id="startDate-error">${errors.startDate}</p></c:if>
        <input class="form-control" type="date" id="startDate" name="startDate" value="${fn:escapeXml(form.startDate)}">
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.endDate ? 'has-error' : ''}">
        <label class="form-label" for="endDate">Kết thúc</label>
        <c:if test="${not empty errors.endDate}"><p class="field-error" id="endDate-error">${errors.endDate}</p></c:if>
        <input class="form-control" type="date" id="endDate" name="endDate" value="${fn:escapeXml(form.endDate)}">
        </div>
    </div>
    <div class="col-md-4">
        <div class="${not empty errors.quantity ? 'has-error' : ''}">
        <label class="form-label" for="quantity">Số lượt dùng</label>
        <c:if test="${not empty errors.quantity}"><p class="field-error" id="quantity-error">${errors.quantity}</p></c:if>
        <input class="form-control" type="number" id="quantity" name="quantity" value="${fn:escapeXml(form.quantity)}" min="1">
        </div>
    </div>
    <div class="col-12"><div class="form-check"><input type="hidden" name="_active" value="on"><input class="form-check-input" type="checkbox" id="active" name="active" value="true" ${form.active ? 'checked' : ''}><label class="form-check-label" for="active">Cho phép sử dụng</label></div></div>
    </div>
    <button class="btn btn-primary mt-4" type="submit">Lưu mã</button>
    <a class="btn btn-line mt-4" href="${ctx}/admin/vouchers">Quay lại</a>
</form>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
