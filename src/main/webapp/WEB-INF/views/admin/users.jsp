<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tài khoản"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Tài khoản</h1><a class="btn btn-primary" href="${ctx}/admin/users/new"><i class="ti ti-plus" aria-hidden="true"></i>Thêm tài khoản</a></div>
<form method="get" class="filters">
    <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(keyword)}" placeholder="Tên, email hoặc số điện thoại" aria-label="Từ khóa">
    <select class="form-select" name="role" aria-label="Vai trò"><option value="">Mọi vai trò</option><c:forEach items="${roles}" var="o"><option value="${o}" ${o == role ? 'selected' : ''}>${o.label}</option></c:forEach></select>
    <button class="btn btn-line" type="submit">Lọc</button>
</form>
<c:choose>
<c:when test="${empty result.content}"><div class="empty"><p>Không có tài khoản nào khớp.</p></div></c:when>
<c:otherwise>
<div class="table-wrap"><table class="table-ute">
    <thead><tr><th>Họ tên</th><th>Liên hệ</th><th>Vai trò</th><th>Tài khoản</th><th></th></tr></thead>
    <tbody><c:forEach items="${result.content}" var="p">
        <tr><td><a href="${ctx}/admin/users/${p.id}"><c:out value="${p.fullName}"/></a><small><c:out value="${p.username}"/></small></td><td><c:out value="${p.email}"/><small><c:out value="${p.phone}"/></small></td><td>${p.role.label}<c:if test="${not empty p.branch}"><small><c:out value="${p.branch.name}"/></small></c:if></td><td><c:choose><c:when test="${p.locked}"><span class="st st-fail">Đã khóa</span></c:when><c:when test="${not p.enabled}"><span class="st st-off">Chưa kích hoạt</span></c:when><c:otherwise><span class="st st-done">Hoạt động</span></c:otherwise></c:choose></td><td class="end"><c:if test="${p.id != me.id}"><form action="${ctx}/admin/users/${p.id}/lock" method="post" class="d-inline"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-sm btn-line" type="submit" data-confirm="${p.locked ? 'Mở khóa' : 'Khóa'} tài khoản ${fn:escapeXml(p.username)}?">${p.locked ? 'Mở khóa' : 'Khóa'}</button></form></c:if></td></tr>
    </c:forEach></tbody>
</table></div>
<%@ include file="/WEB-INF/views/common/pager.jspf" %>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
