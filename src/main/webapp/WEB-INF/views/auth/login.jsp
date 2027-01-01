<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth">
    <h1>Đăng nhập</h1>
    <p class="soft mb-4">Chưa có tài khoản? <a href="${ctx}/register">Đăng ký gửi hàng</a></p>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <form action="${ctx}/login" method="post">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <input type="hidden" name="next" value="${fn:escapeXml(next)}">
        <div class="mb-3">
            <label class="form-label" for="username">Tên đăng nhập hoặc email</label>
            <input class="form-control" type="text" id="username" name="username" value="${fn:escapeXml(username)}" autocomplete="username" required autofocus>
        </div>
        <div class="mb-3">
            <label class="form-label" for="password">Mật khẩu</label>
            <input class="form-control" type="password" id="password" name="password" autocomplete="current-password" required>
        </div>
        <div class="d-flex justify-content-between align-items-center">
            <button class="btn btn-primary" type="submit">Đăng nhập</button>
            <a href="${ctx}/forgot-password">Quên mật khẩu</a>
        </div>
    </form>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
