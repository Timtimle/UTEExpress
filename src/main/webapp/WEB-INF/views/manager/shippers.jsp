<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Nhân viên giao nhận"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Nhân viên giao nhận</h1><a class="btn btn-primary" href="${ctx}/manager/shippers/new"><i class="ti ti-plus" aria-hidden="true"></i>Thêm nhân viên</a></div>
<c:choose>
<c:when test="${empty shippers}"><div class="empty"><p>Bưu cục chưa có nhân viên giao nhận. Thêm người đầu tiên để bắt đầu phân công lấy và giao hàng.</p></div></c:when>
<c:otherwise>
<div class="table-wrap"><table class="table-ute">
    <thead><tr><th>Họ tên</th><th>Tên đăng nhập</th><th>Điện thoại</th><th>Tài khoản</th><th></th></tr></thead>
    <tbody><c:forEach items="${shippers}" var="p">
        <tr><td><a href="${ctx}/manager/shippers/${p.id}"><c:out value="${p.fullName}"/></a></td><td><c:out value="${p.username}"/></td><td><c:out value="${p.phone}"/></td><td><c:choose><c:when test="${p.locked}"><span class="st st-fail">Đã khóa</span></c:when><c:when test="${not p.enabled}"><span class="st st-off">Chưa kích hoạt</span></c:when><c:otherwise><span class="st st-done">Hoạt động</span></c:otherwise></c:choose></td><td class="end"><form action="${ctx}/manager/shippers/${p.id}/lock" method="post" class="d-inline"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-sm btn-line" type="submit" data-confirm="${p.locked ? 'Mở khóa' : 'Khóa'} tài khoản ${fn:escapeXml(p.username)}?">${p.locked ? 'Mở khóa' : 'Khóa'}</button></form></td></tr>
    </c:forEach></tbody>
</table></div>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
