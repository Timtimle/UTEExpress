<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nhãn ${s.trackingCode}</title>
    <link rel="stylesheet" href="${ctx}/css/label.css">
</head>
<body>
<button type="button" class="print" data-print>In nhãn</button>
<article class="label">
    <header><strong>UTEExpress</strong><span><c:out value="${s.servicePackage.name}"/></span></header>
    <div class="barcode"><svg data-barcode="${s.trackingCode}" data-height="58" data-width="2"></svg><b>${s.trackingCode}</b></div>
    <div class="sort"><span><c:out value="${s.originBranch.code}"/></span><b><c:out value="${s.destinationBranch.code}"/></b></div>
    <section>
        <small>Từ</small>
        <strong><c:out value="${s.senderName}"/>, <c:out value="${s.senderPhone}"/></strong>
        <c:out value="${s.senderAddress}"/>, <c:out value="${s.senderProvince.name}"/>
    </section>
    <section class="to">
        <small>Đến</small>
        <strong><c:out value="${s.receiverName}"/>, <c:out value="${s.receiverPhone}"/></strong>
        <c:out value="${s.receiverAddress}"/>, <c:out value="${s.receiverProvince.name}"/>
    </section>
    <section>
        <c:out value="${s.goodsName}"/>, ${u:weight(s.weight)}<c:if test="${s.goodsType == 'FRAGILE'}">. <b>Hàng dễ vỡ, xin nhẹ tay</b></c:if>
        <c:if test="${not empty s.note}"><br>Ghi chú: <c:out value="${s.note}"/></c:if>
    </section>
    <footer><span>Thu của người nhận</span><b>${u:money(s.amountToCollect)}</b></footer>
</article>
<script src="${ctx}/webjars/jsbarcode/3.12.1/dist/JsBarcode.all.min.js"></script>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
