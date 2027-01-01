<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Đặt mật khẩu mới"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth">
    <h1>Đặt mật khẩu mới</h1>
    <p class="soft mb-4">Nhập mã 6 chữ số trong email. Mã có hiệu lực trong 5 phút.</p>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <form action="${ctx}/reset-password" method="post">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <div class="mb-3">
            <label class="form-label" for="email">Email</label>
            <input class="form-control" type="email" id="email" name="email" value="${fn:escapeXml(email)}" autocomplete="email" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="code">Mã xác thực</label>
            <input class="form-control" type="text" id="code" name="code" autocomplete="one-time-code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="password">Mật khẩu mới</label>
            <input class="form-control" type="password" id="password" name="password" autocomplete="new-password" minlength="6" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="confirmPassword">Nhập lại mật khẩu mới</label>
            <input class="form-control" type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password" minlength="6" required>
        </div>
        <button class="btn btn-primary" type="submit">Lưu mật khẩu mới</button>
    </form>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
