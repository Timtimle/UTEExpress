<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tài khoản"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>${empty form.id ? 'Thêm tài khoản' : 'Sửa tài khoản'}</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<form action="${ctx}/admin/users" method="post" style="max-width: 760px" novalidate>
    <input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="id" value="${form.id}">
    <div class="row g-3">
    <div class="col-md-6">
        <div class="${not empty errors.fullName ? 'has-error' : ''}">
        <label class="form-label" for="fullName">Họ tên</label>
        <c:if test="${not empty errors.fullName}"><p class="field-error" id="fullName-error">${errors.fullName}</p></c:if>
        <input class="form-control" type="text" id="fullName" name="fullName" value="${fn:escapeXml(form.fullName)}" maxlength="100">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.phone ? 'has-error' : ''}">
        <label class="form-label" for="phone">Số điện thoại</label>
        <c:if test="${not empty errors.phone}"><p class="field-error" id="phone-error">${errors.phone}</p></c:if>
        <input class="form-control" type="tel" id="phone" name="phone" value="${fn:escapeXml(form.phone)}" maxlength="10">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.username ? 'has-error' : ''}">
        <label class="form-label" for="username">Tên đăng nhập</label>
        <c:if test="${not empty errors.username}"><p class="field-error" id="username-error">${errors.username}</p></c:if>
        <input class="form-control" type="text" id="username" name="username" value="${fn:escapeXml(form.username)}" maxlength="30">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.email ? 'has-error' : ''}">
        <label class="form-label" for="email">Email</label>
        <c:if test="${not empty errors.email}"><p class="field-error" id="email-error">${errors.email}</p></c:if>
        <input class="form-control" type="email" id="email" name="email" value="${fn:escapeXml(form.email)}">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.password ? 'has-error' : ''}">
        <label class="form-label" for="password">Mật khẩu</label>
        <c:if test="${not empty errors.password}"><p class="field-error" id="password-error">${errors.password}</p></c:if>
        <input class="form-control" type="password" id="password" name="password" autocomplete="new-password">
        <div class="form-text">${empty form.id ? 'Ít nhất 6 ký tự' : 'Để trống nếu giữ mật khẩu cũ'}</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.role ? 'has-error' : ''}">
        <label class="form-label" for="role">Vai trò</label>
        <c:if test="${not empty errors.role}"><p class="field-error" id="role-error">${errors.role}</p></c:if>
        <select class="form-select" id="role" name="role">
            <option value="">Chọn vai trò</option>
            <c:forEach items="${roles}" var="o"><option value="${o}" ${o == form.role ? 'selected' : ''}><c:out value="${o.label}"/></option></c:forEach>
        </select>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.branchId ? 'has-error' : ''}">
        <label class="form-label" for="branchId">Bưu cục làm việc</label>
        <c:if test="${not empty errors.branchId}"><p class="field-error" id="branchId-error">${errors.branchId}</p></c:if>
        <select class="form-select" id="branchId" name="branchId">
            <option value="">Không thuộc bưu cục nào</option>
            <c:forEach items="${branches}" var="o"><option value="${o.id}" ${o.id == form.branchId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        <div class="form-text">Bắt buộc với quản lý bưu cục và nhân viên giao nhận</div>
        </div>
    </div>
    </div>
    <button class="btn btn-primary mt-4" type="submit">Lưu tài khoản</button>
    <a class="btn btn-line mt-4" href="${ctx}/admin/users">Quay lại</a>
</form>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
