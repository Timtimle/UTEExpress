<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Đối soát tiền"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Đối soát tiền</h1></div>
<div class="block">
    <h2>Shipper nộp tiền về bưu cục</h2>
    <p class="soft">Gồm tiền thu hộ và cước đã thu của khách. Đếm đủ tiền rồi mới bấm nhận.</p>
    <c:choose>
    <c:when test="${empty held}"><div class="empty"><p>Không shipper nào còn giữ tiền.</p></div></c:when>
    <c:otherwise><div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Nhân viên</th><th class="end">Số khoản</th><th class="end">Số tiền</th><th></th></tr></thead>
        <tbody><c:forEach items="${held}" var="h">
            <tr><td><c:out value="${h.person.fullName}"/><small><c:out value="${h.person.phone}"/></small></td><td class="end">${h.count}</td><td class="end"><strong>${u:money(h.amount)}</strong></td>
                <td class="end"><form action="${ctx}/manager/cash/receive" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="shipperId" value="${h.person.id}"><button class="btn btn-sm btn-primary" type="submit" data-confirm="Đã nhận đủ ${u:money(h.amount)} từ ${fn:escapeXml(h.person.fullName)}?">Đã nhận đủ</button></form></td></tr>
        </c:forEach></tbody>
    </table></div></c:otherwise>
    </c:choose>
</div>
<div class="block">
    <h2>Trả tiền thu hộ cho khách</h2>
    <p class="soft">Đơn gửi từ bưu cục này, tiền COD đã được nộp đầy đủ.</p>
    <c:choose>
    <c:when test="${empty payables}"><div class="empty"><p>Không còn khoản nào cần trả.</p></div></c:when>
    <c:otherwise><div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Khách hàng</th><th class="end">Số đơn</th><th class="end">Số tiền</th><th></th></tr></thead>
        <tbody><c:forEach items="${payables}" var="h">
            <tr><td><c:out value="${h.person.fullName}"/><small><c:out value="${h.person.phone}"/></small></td><td class="end">${h.count}</td><td class="end"><strong>${u:money(h.amount)}</strong></td>
                <td class="end"><form action="${ctx}/manager/cash/pay-cod" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="senderId" value="${h.person.id}"><button class="btn btn-sm btn-primary" type="submit" data-confirm="Ghi nhận đã trả ${u:money(h.amount)} cho ${fn:escapeXml(h.person.fullName)}?">Đã trả khách</button></form></td></tr>
        </c:forEach></tbody>
    </table></div></c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
