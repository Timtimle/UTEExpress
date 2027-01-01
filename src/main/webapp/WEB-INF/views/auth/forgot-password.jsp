<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Quên mật khẩu"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth">
    <h1>Quên mật khẩu</h1>
    <p class="soft mb-4">Nhập email của tài khoản, chúng tôi gửi mã để bạn đặt mật khẩu mới.</p>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <form action="${ctx}/forgot-password" method="post">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <div class="mb-3">
            <label class="form-label" for="email">Email</label>
            <input class="form-control" type="email" id="email" name="email" autocomplete="email" required autofocus>
        </div>
        <button class="btn btn-primary" type="submit">Gửi mã</button>
        <a class="btn btn-line" href="${ctx}/login">Quay lại</a>
    </form>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
