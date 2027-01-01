<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Thông báo"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head">
    <h1>Thông báo</h1>
    <c:if test="${unseen > 0}"><form action="${ctx}/notifications/read-all" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-line" type="submit">Đánh dấu đã đọc hết</button></form></c:if>
</div>
<c:if test="${empty result.content}"><div class="empty"><p>Chưa có thông báo nào. Khi vận đơn thay đổi, thông báo sẽ hiện ở đây và ở góc màn hình.</p></div></c:if>
<c:forEach items="${result.content}" var="n">
    <a class="notice ${n.seen ? '' : 'unseen'}" href="${ctx}/notifications/${n.id}">
        <span class="d-flex justify-content-between gap-3"><strong><c:out value="${n.title}"/></strong><span class="soft nowrap">${u:ago(n.createdAt)}</span></span>
        <c:out value="${n.content}"/>
    </a>
</c:forEach>
<%@ include file="/WEB-INF/views/common/pager.jspf" %>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
