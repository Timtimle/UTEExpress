<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Kích hoạt tài khoản"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth">
    <h1>Nhập mã kích hoạt</h1>
    <p class="soft mb-4">Mã gồm 6 chữ số, có hiệu lực trong 5 phút.</p>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <form action="${ctx}/verify-otp" method="post">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <div class="mb-3">
            <label class="form-label" for="email">Email đã đăng ký</label>
            <input class="form-control" type="email" id="email" name="email" value="${fn:escapeXml(email)}" autocomplete="email" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="code">Mã kích hoạt</label>
            <input class="form-control" type="text" id="code" name="code" autocomplete="one-time-code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required autofocus>
        </div>
        <button class="btn btn-primary" type="submit">Kích hoạt</button>
    </form>
    <form action="${ctx}/resend-otp" method="post" class="mt-4">
        <input type="hidden" name="_csrf" value="${_csrf.token}">
        <input type="hidden" name="email" value="${fn:escapeXml(email)}">
        <button class="btn btn-line" type="submit">Gửi lại mã</button>
    </form>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
