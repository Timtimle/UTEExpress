<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Đăng ký"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth" style="max-width: 620px">
    <h1>Đăng ký gửi hàng</h1>
    <p class="soft mb-4">Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></p>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
    <form action="${ctx}/register" method="post" novalidate>
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <div class="row g-3">
    <div class="col-md-6">
        <div class="${not empty errors.fullName ? 'has-error' : ''}">
        <label class="form-label" for="fullName">Họ tên</label>
        <c:if test="${not empty errors.fullName}"><p class="field-error" id="fullName-error">${errors.fullName}</p></c:if>
        <input class="form-control" type="text" id="fullName" name="fullName" value="${fn:escapeXml(form.fullName)}" autocomplete="name" maxlength="100">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.phone ? 'has-error' : ''}">
        <label class="form-label" for="phone">Số điện thoại</label>
        <c:if test="${not empty errors.phone}"><p class="field-error" id="phone-error">${errors.phone}</p></c:if>
        <input class="form-control" type="tel" id="phone" name="phone" value="${fn:escapeXml(form.phone)}" autocomplete="tel" maxlength="10">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.email ? 'has-error' : ''}">
        <label class="form-label" for="email">Email</label>
        <c:if test="${not empty errors.email}"><p class="field-error" id="email-error">${errors.email}</p></c:if>
        <input class="form-control" type="email" id="email" name="email" value="${fn:escapeXml(form.email)}" autocomplete="email">
        <div class="form-text">Mã kích hoạt được gửi tới địa chỉ này</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.username ? 'has-error' : ''}">
        <label class="form-label" for="username">Tên đăng nhập</label>
        <c:if test="${not empty errors.username}"><p class="field-error" id="username-error">${errors.username}</p></c:if>
        <input class="form-control" type="text" id="username" name="username" value="${fn:escapeXml(form.username)}" autocomplete="username" maxlength="30">
        <div class="form-text">Chữ không dấu, số, dấu chấm, gạch dưới</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.password ? 'has-error' : ''}">
        <label class="form-label" for="password">Mật khẩu</label>
        <c:if test="${not empty errors.password}"><p class="field-error" id="password-error">${errors.password}</p></c:if>
        <input class="form-control" type="password" id="password" name="password" autocomplete="new-password">
        <div class="form-text">Ít nhất 6 ký tự</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.confirmPassword ? 'has-error' : ''}">
        <label class="form-label" for="confirmPassword">Nhập lại mật khẩu</label>
        <c:if test="${not empty errors.confirmPassword}"><p class="field-error" id="confirmPassword-error">${errors.confirmPassword}</p></c:if>
        <input class="form-control" type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password">
        </div>
    </div>
        </div>
        <button class="btn btn-primary mt-4" type="submit">Đăng ký</button>
    </form>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
