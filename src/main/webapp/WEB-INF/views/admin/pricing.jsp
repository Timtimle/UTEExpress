<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Gói dịch vụ và bảng giá"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Gói dịch vụ và bảng giá</h1></div>
<div class="block">
    <h2>Cước theo vùng</h2>
    <p class="soft">Thay đổi chỉ áp dụng cho vận đơn tạo sau khi lưu.</p>
    <c:forEach items="${rules}" var="r">
        <form action="${ctx}/admin/pricing/${r.id}" method="post" class="row g-2 align-items-end py-3 border-bottom">
            <input type="hidden" name="_csrf" value="${_csrf.token}">
            <div class="col-12 col-md-2"><strong>${r.zone.label}</strong></div>
            <div class="col-6 col-md-3"><label class="form-label" for="b${r.id}">Cước cơ bản (đ)</label><input class="form-control" type="number" id="b${r.id}" name="baseFee" value="${r.baseFee}" min="0" step="500" required></div>
            <div class="col-6 col-md-2"><label class="form-label" for="w${r.id}">Đã gồm (g)</label><input class="form-control" type="number" id="w${r.id}" name="baseWeight" value="${r.baseWeight}" min="1" max="50000" required></div>
            <div class="col-6 col-md-3"><label class="form-label" for="e${r.id}">Mỗi 500 g thêm (đ)</label><input class="form-control" type="number" id="e${r.id}" name="extraFee" value="${r.extraFee}" min="0" step="500" required></div>
            <div class="col-6 col-md-2"><button class="btn btn-line w-100" type="submit">Lưu</button></div>
        </form>
    </c:forEach>
</div>
<div class="block">
    <div class="block-head"><h2>Gói dịch vụ</h2><a class="btn btn-sm btn-primary" href="${ctx}/admin/packages/new">Thêm gói</a></div>
    <div class="table-wrap"><table class="table-ute">
        <thead><tr><th>Gói</th><th class="end">Hệ số</th><th class="end">Nội tỉnh</th><th class="end">Nội miền</th><th class="end">Liên miền</th><th>Trạng thái</th></tr></thead>
        <tbody><c:forEach items="${packages}" var="p">
            <tr><td><a href="${ctx}/admin/packages/${p.id}"><c:out value="${p.name}"/></a><small><c:out value="${p.description}"/></small></td><td class="end">${p.multiplier}</td><td class="end">${p.innerDays} ngày</td><td class="end">${p.intraDays} ngày</td><td class="end">${p.interDays} ngày</td><td><span class="st st-${p.active ? 'done' : 'off'}">${p.active ? 'Đang bán' : 'Ngừng bán'}</span></td></tr>
        </c:forEach></tbody>
    </table></div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
