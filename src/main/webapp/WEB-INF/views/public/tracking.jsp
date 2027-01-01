<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tra cứu vận đơn"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container pt-4 pt-lg-5">
    <h1>Tra cứu vận đơn</h1>
    <form action="${ctx}/tracking" method="get" class="d-flex gap-2 my-4" style="max-width: 560px">
        <input class="form-control" type="search" name="code" value="${fn:escapeXml(code)}" placeholder="Nhập mã vận đơn, ví dụ UTE261230..." aria-label="Mã vận đơn" required>
        <button class="btn btn-primary nowrap" type="submit">Tra cứu</button>
    </form>

    <c:if test="${not empty code and empty tracking}">
        <div class="flash flash-error" role="alert">Không tìm thấy vận đơn <strong><c:out value="${code}"/></strong>. Mã gồm chữ UTE và 11 ký tự, in dưới mã vạch trên nhãn dán ngoài kiện hàng.</div>
    </c:if>

    <c:if test="${not empty tracking}">
        <div data-track="${tracking.trackingCode}">
            <div class="d-flex flex-wrap align-items-center gap-3 mb-4">
                <h2 class="h1 code mb-0">${tracking.trackingCode}</h2>
                <span class="st st-${tracking.tone}" data-status>${tracking.statusLabel}</span>
            </div>
            <c:set var="step" value="${tracking.step}"/><c:set var="tone" value="${tracking.tone}"/>
            <%@ include file="/WEB-INF/views/common/route.jspf" %>
            <div class="row g-5">
                <div class="col-lg-5">
                    <dl class="facts">
                        <div><dt>Gửi từ</dt><dd><c:out value="${tracking.fromProvince}"/></dd></div>
                        <div><dt>Đến</dt><dd><c:out value="${tracking.toProvince}"/></dd></div>
                        <div><dt>Người gửi</dt><dd><c:out value="${tracking.senderName}"/></dd></div>
                        <div><dt>Người nhận</dt><dd><c:out value="${tracking.receiverName}"/></dd></div>
                        <div><dt>Gói dịch vụ</dt><dd><c:out value="${tracking.servicePackage}"/></dd></div>
                        <div><dt>Dự kiến giao</dt><dd>${tracking.expectedDate}</dd></div>
                    </dl>
                </div>
                <div class="col-lg-7">
            <ol class="timeline">
                <c:forEach items="${tracking.events}" var="e">
                    <li class="tone-${e.tone}">
                        <time>${e.time}</time><strong>${e.statusLabel}</strong>
                        <p><c:out value="${e.description}"/></p>
                        <c:if test="${not empty e.location}"><p class="soft"><c:out value="${e.location}"/></p></c:if>
                    </li>
                </c:forEach>
            </ol>
                </div>
            </div>
        </div>
    </c:if>
</div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
