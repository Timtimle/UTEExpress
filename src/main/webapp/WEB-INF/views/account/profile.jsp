<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Hồ sơ"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Hồ sơ của bạn</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<div class="row g-5">
    <div class="col-lg-7">
        <form action="${ctx}/profile" method="post" enctype="multipart/form-data" class="block" novalidate>
            <input type="hidden" name="_csrf" value="${_csrf.token}">
            <h2>Thông tin liên hệ</h2>
            <div class="d-flex align-items-center gap-3 my-3">
                <c:choose>
                    <c:when test="${not empty me.avatar}"><img class="avatar avatar-lg" src="${ctx}${fn:escapeXml(me.avatar)}" alt="Ảnh đại diện"></c:when>
                    <c:otherwise><span class="avatar avatar-lg" aria-hidden="true"><c:out value="${me.initial}"/></span></c:otherwise>
                </c:choose>
                <div>
                    <label class="form-label" for="avatarFile">Ảnh đại diện</label>
                    <input class="form-control" type="file" id="avatarFile" name="avatarFile" accept="image/jpeg,image/png,image/webp">
                    <div class="form-text">JPG, PNG hoặc WEBP, dưới 5 MB</div>
                </div>
            </div>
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
        <div class="${not empty errors.address ? 'has-error' : ''}">
        <label class="form-label" for="address">Địa chỉ</label>
        <c:if test="${not empty errors.address}"><p class="field-error" id="address-error">${errors.address}</p></c:if>
        <input class="form-control" type="text" id="address" name="address" value="${fn:escapeXml(form.address)}" maxlength="255">
        <div class="form-text">Tự điền vào ô người gửi khi tạo đơn</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.provinceId ? 'has-error' : ''}">
        <label class="form-label" for="provinceId">Tỉnh, thành phố</label>
        <c:if test="${not empty errors.provinceId}"><p class="field-error" id="provinceId-error">${errors.provinceId}</p></c:if>
        <select class="form-select" id="provinceId" name="provinceId">
            <option value="">Chưa chọn</option>
            <c:forEach items="${provinces}" var="o"><option value="${o.id}" ${o.id == form.provinceId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        </div>
    </div>
            </div>
            <button class="btn btn-primary mt-4" type="submit">Lưu hồ sơ</button>
        </form>
    </div>
    <div class="col-lg-5">
        <div class="block">
            <h2>Tài khoản</h2>
            <dl class="facts">
                <div><dt>Tên đăng nhập</dt><dd><c:out value="${me.username}"/></dd></div>
                <div><dt>Email</dt><dd><c:out value="${me.email}"/></dd></div>
                <div><dt>Vai trò</dt><dd>${me.role.label}</dd></div>
                <c:if test="${not empty me.branchName}"><div><dt>Bưu cục</dt><dd><c:out value="${me.branchName}"/></dd></div></c:if>
            </dl>
        </div>
        <form action="${ctx}/profile/password" method="post" class="block">
            <input type="hidden" name="_csrf" value="${_csrf.token}">
            <h2 class="mb-3">Đổi mật khẩu</h2>
        <div class="mb-3">
            <label class="form-label" for="currentPassword">Mật khẩu hiện tại</label>
            <input class="form-control" type="password" id="currentPassword" name="currentPassword" autocomplete="current-password" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="newPassword">Mật khẩu mới</label>
            <input class="form-control" type="password" id="newPassword" name="newPassword" autocomplete="new-password" minlength="6" required>
        </div>
        <div class="mb-3">
            <label class="form-label" for="confirmPassword">Nhập lại mật khẩu mới</label>
            <input class="form-control" type="password" id="confirmPassword" name="confirmPassword" autocomplete="new-password" minlength="6" required>
        </div>
            <button class="btn btn-line" type="submit">Đổi mật khẩu</button>
        </form>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
