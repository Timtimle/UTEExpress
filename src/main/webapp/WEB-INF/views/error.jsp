<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Có lỗi xảy ra"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container"><div class="auth" style="max-width: 560px">
    <h1><c:choose>
        <c:when test="${status == 404}">Không tìm thấy trang</c:when>
        <c:when test="${status == 403}">Bạn không có quyền mở trang này</c:when>
        <c:when test="${status == 400}">Yêu cầu chưa hợp lệ</c:when>
        <c:otherwise>Hệ thống đang gặp lỗi</c:otherwise>
    </c:choose></h1>
    <p><c:choose>
        <c:when test="${not empty detail}"><c:out value="${detail}"/>.</c:when>
        <c:when test="${status == 404}">Liên kết có thể đã cũ hoặc bị gõ sai.</c:when>
        <c:when test="${status == 403}">Nếu bạn vừa gửi một biểu mẫu, phiên làm việc có thể đã hết hạn. Hãy tải lại trang đó và gửi lại.</c:when>
        <c:otherwise>Thử lại sau ít phút. Nếu vẫn lỗi, báo cho quản trị viên kèm thời điểm xảy ra.</c:otherwise>
    </c:choose></p>
    <a class="btn btn-primary" href="${ctx}/dashboard">Về trang làm việc</a>
    <a class="btn btn-line" href="${ctx}/">Về trang chủ</a>
</div></div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
