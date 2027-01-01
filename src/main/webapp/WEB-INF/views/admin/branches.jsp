<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Bưu cục"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Bưu cục</h1><a class="btn btn-primary" href="${ctx}/admin/branches/new"><i class="ti ti-plus" aria-hidden="true"></i>Thêm bưu cục</a></div>
<form method="get" class="filters">
    <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(keyword)}" placeholder="Tên, mã hoặc địa chỉ" aria-label="Từ khóa">
    <select class="form-select" name="provinceId" aria-label="Tỉnh, thành phố"><option value="">Mọi tỉnh, thành phố</option><c:forEach items="${provinces}" var="p"><option value="${p.id}" ${p.id == provinceId ? 'selected' : ''}><c:out value="${p.name}"/></option></c:forEach></select>
    <button class="btn btn-line" type="submit">Lọc</button>
</form>
<c:choose>
<c:when test="${empty result.content}"><div class="empty"><p>Không có bưu cục nào khớp.</p></div></c:when>
<c:otherwise>
<div class="table-wrap"><table class="table-ute">
    <thead><tr><th>Mã</th><th>Tên</th><th>Địa chỉ</th><th>Điện thoại</th><th>Trạng thái</th></tr></thead>
    <tbody><c:forEach items="${result.content}" var="b">
        <tr><td class="code"><c:out value="${b.code}"/></td><td><a href="${ctx}/admin/branches/${b.id}"><c:out value="${b.name}"/></a><c:if test="${b.hub}"><small>Kho trung chuyển</small></c:if></td><td><c:out value="${b.address}"/></td><td><c:out value="${b.phone}"/></td><td><span class="st st-${b.active ? 'done' : 'off'}">${b.active ? 'Hoạt động' : 'Tạm đóng'}</span></td></tr>
    </c:forEach></tbody>
</table></div>
<%@ include file="/WEB-INF/views/common/pager.jspf" %>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
