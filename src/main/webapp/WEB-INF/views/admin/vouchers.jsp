<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Mã giảm giá"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Mã giảm giá</h1><a class="btn btn-primary" href="${ctx}/admin/vouchers/new"><i class="ti ti-plus" aria-hidden="true"></i>Thêm mã</a></div>
<c:choose>
<c:when test="${empty vouchers}"><div class="empty"><p>Chưa có mã giảm giá nào.</p></div></c:when>
<c:otherwise>
<div class="table-wrap"><table class="table-ute">
    <thead><tr><th>Mã</th><th>Mức giảm</th><th>Hiệu lực</th><th class="end">Đã dùng</th><th>Trạng thái</th></tr></thead>
    <tbody><c:forEach items="${vouchers}" var="v">
        <tr><td><a class="code" href="${ctx}/admin/vouchers/${v.id}"><c:out value="${v.code}"/></a><small><c:out value="${v.description}"/></small></td>
            <td><c:choose><c:when test="${v.discountType == 'PERCENT'}">${v.discountValue}%<c:if test="${v.maxDiscount > 0}"><small>tối đa ${u:money(v.maxDiscount)}</small></c:if></c:when><c:otherwise>${u:money(v.discountValue)}</c:otherwise></c:choose></td>
            <td class="nowrap">${u:date(v.startDate)}<small>đến ${u:date(v.endDate)}</small></td><td class="end">${v.usedCount} / ${v.quantity}</td>
            <td><span class="st st-${v.isUsable(today) ? 'done' : 'off'}">${v.isUsable(today) ? 'Dùng được' : 'Không dùng được'}</span></td></tr>
    </c:forEach></tbody>
</table></div>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
