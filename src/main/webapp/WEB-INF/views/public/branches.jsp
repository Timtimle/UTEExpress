<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tìm bưu cục"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container pt-4 pt-lg-5">
    <h1>Tìm bưu cục</h1>
    <form method="get" class="filters my-4">
        <input class="form-control" type="search" name="keyword" value="${fn:escapeXml(keyword)}" placeholder="Tên bưu cục hoặc địa chỉ" aria-label="Từ khóa">
        <select class="form-select" name="provinceId" aria-label="Tỉnh, thành phố">
            <option value="">Mọi tỉnh, thành phố</option>
            <c:forEach items="${provinces}" var="p"><option value="${p.id}" ${p.id == provinceId ? 'selected' : ''}><c:out value="${p.name}"/></option></c:forEach>
        </select>
        <button class="btn btn-primary" type="submit">Tìm</button>
    </form>
    <c:choose>
        <c:when test="${empty result.content}">
            <div class="empty"><p>Chưa có bưu cục nào khớp. Hàng gửi tới tỉnh này sẽ đi qua kho trung chuyển của miền, bạn vẫn tạo đơn bình thường.</p><a class="btn btn-line" href="${ctx}/branches">Xem tất cả bưu cục</a></div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap"><table class="table-ute">
                <thead><tr><th>Bưu cục</th><th>Địa chỉ</th><th>Điện thoại</th></tr></thead>
                <tbody>
                <c:forEach items="${result.content}" var="b">
                    <tr>
                        <td><strong><c:out value="${b.name}"/></strong><small>${b.hub ? 'Kho trung chuyển' : 'Nhận và giao hàng'}</small></td>
                        <td><c:out value="${b.address}"/></td>
                        <td class="nowrap"><a href="tel:${fn:escapeXml(b.phone)}"><c:out value="${b.phone}"/></a></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table></div>
            <%@ include file="/WEB-INF/views/common/pager.jspf" %>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
