<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Vận đơn ${s.trackingCode}"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<c:set var="atMyBranch" value="${not empty s.currentBranch and s.currentBranch.id == me.branchId}"/>
<c:set var="fromMyBranch" value="${s.originBranch.id == me.branchId}"/>
<c:set var="toMyBranch" value="${s.destinationBranch.id == me.branchId}"/>
<c:set var="inProgress" value="${not s.status.finished}"/>
<div data-track="${s.trackingCode}">
<div class="page-head">
    <div>
        <h1 class="code">${s.trackingCode}</h1>
        <p>Tạo lúc ${u:dt(s.createdAt)}, dự kiến giao ${u:date(s.expectedDeliveryDate)}<c:if test="${s.overdue}"> <span class="st st-fail">Quá hẹn</span></c:if></p>
    </div>
    <div class="d-flex flex-wrap align-items-center gap-2">
        <span class="st st-${s.status.tone}" data-status>${s.status.label}</span>
        <a class="btn btn-line" href="${ctx}/shipments/${s.id}/label" target="_blank"><i class="ti ti-printer" aria-hidden="true"></i>In nhãn</a>
        <c:if test="${me.role == 'CUSTOMER'}">
            <a class="btn btn-line" href="${ctx}/customer/shipments/new?copy=${s.id}"><i class="ti ti-copy" aria-hidden="true"></i>Tạo đơn tương tự</a>
            <c:if test="${s.status.cancellable}"><form action="${ctx}/shipments/${s.id}/cancel" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-stamp" type="submit" data-confirm="Hủy vận đơn này? Bạn sẽ không khôi phục lại được.">Hủy đơn</button></form></c:if>
        </c:if>
    </div>
</div>
<div class="flash" data-stale hidden role="status">Dữ liệu vừa thay đổi. <a href="">Tải lại trang</a> để thao tác tiếp.</div>
<c:set var="step" value="${s.status.step}"/><c:set var="tone" value="${s.status.tone}"/>
<%@ include file="/WEB-INF/views/common/route.jspf" %>

<c:if test="${me.role == 'MANAGER' and inProgress}">
    <c:choose>
        <c:when test="${fromMyBranch and s.status.cancellable}">
            <div class="do-next"><h2>${empty s.pickupShipper ? 'Cử người đến lấy hàng' : 'Đổi người đến lấy hàng'}</h2>
                <form action="${ctx}/manager/shipments/assign-pickup" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="ids" value="${s.id}"><select class="form-select" name="shipperId" aria-label="Nhân viên giao nhận" required><option value="">Chọn nhân viên</option><c:forEach items="${shippers}" var="p"><option value="${p.id}"><c:out value="${p.fullName}"/></option></c:forEach></select><button class="btn btn-primary" type="submit">Phân công lấy</button></form>
            </div>
        </c:when>
        <c:when test="${fromMyBranch and s.status == 'PICKED_UP'}">
            <div class="do-next"><h2>Shipper đã mang hàng về?</h2>
                <form action="${ctx}/manager/shipments/receive" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="ids" value="${s.id}"><button class="btn btn-primary" type="submit">Nhập kho</button></form>
            </div>
        </c:when>
        <c:when test="${atMyBranch and s.status == 'RETURNING'}">
            <div class="do-next"><h2>Hàng hoàn đang ở bưu cục của bạn</h2>
                <c:choose>
                    <c:when test="${fromMyBranch}"><form action="${ctx}/manager/shipments/${s.id}/complete-return" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit" data-confirm="Xác nhận người gửi đã nhận lại hàng?">Đã trả người gửi</button></form></c:when>
                    <c:otherwise><a class="btn btn-primary" href="${ctx}/manager/trips/new">Xếp vào chuyến về <c:out value="${s.originBranch.name}"/></a></c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <c:when test="${atMyBranch and s.status == 'IN_WAREHOUSE' and not toMyBranch}">
            <div class="do-next"><h2>Hàng cần đến <c:out value="${s.destinationBranch.name}"/></h2>
                <a class="btn btn-primary" href="${ctx}/manager/trips/new">Xếp vào chuyến trung chuyển</a>
            </div>
        </c:when>
        <c:when test="${atMyBranch and s.status != 'OUT_FOR_DELIVERY'}">
            <div class="do-next"><h2>${s.status == 'DELIVERY_FAILED' ? 'Giao lại hoặc hoàn hàng' : 'Cử người đi giao'}</h2>
                <c:if test="${s.status == 'DELIVERY_FAILED'}"><p>Đã giao ${s.deliveryAttempts} lần. Lý do gần nhất: <c:out value="${s.failReason}"/></p></c:if>
                <form action="${ctx}/manager/shipments/assign-delivery" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input type="hidden" name="ids" value="${s.id}"><select class="form-select" name="shipperId" aria-label="Nhân viên giao nhận" required><option value="">Chọn nhân viên</option><c:forEach items="${shippers}" var="p"><option value="${p.id}"><c:out value="${p.fullName}"/></option></c:forEach></select><button class="btn btn-primary" type="submit">Phân công giao</button></form>
                <c:if test="${s.status == 'DELIVERY_FAILED'}"><form action="${ctx}/manager/shipments/${s.id}/return" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-stamp" type="submit" data-confirm="Chuyển hoàn vận đơn này về người gửi? Tiền thu hộ sẽ không được thu nữa.">Chuyển hoàn</button></form></c:if>
            </div>
        </c:when>
    </c:choose>
</c:if>

<c:if test="${me.role == 'SHIPPER'}">
    <c:if test="${s.status == 'PICKUP_ASSIGNED' and s.pickupShipper.id == me.id}">
        <div class="do-next"><h2>Lấy hàng</h2>
            <c:if test="${s.feePayer == 'SENDER'}"><p>Thu cước của người gửi: <strong>${u:money(s.totalFee)}</strong></p></c:if>
            <form action="${ctx}/shipper/shipments/${s.id}/pickup" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit">Đã lấy hàng</button></form>
            <form action="${ctx}/shipper/shipments/${s.id}/pickup-failed" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input class="form-control" name="reason" placeholder="Lý do chưa lấy được" aria-label="Lý do chưa lấy được" maxlength="200" required><button class="btn btn-line" type="submit">Báo chưa lấy được</button></form>
        </div>
    </c:if>
    <c:if test="${s.status == 'DELIVERY_ASSIGNED' and s.deliveryShipper.id == me.id}">
        <div class="do-next"><h2>Giao hàng</h2>
            <form action="${ctx}/shipper/shipments/${s.id}/start" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><button class="btn btn-primary" type="submit">Bắt đầu giao</button></form>
        </div>
    </c:if>
    <c:if test="${s.status == 'OUT_FOR_DELIVERY' and s.deliveryShipper.id == me.id}">
        <div class="do-next"><h2>Kết quả giao hàng</h2>
            <p>Thu của người nhận: <strong>${u:money(s.amountToCollect)}</strong></p>
            <form action="${ctx}/shipper/shipments/${s.id}/complete" method="post" enctype="multipart/form-data"><input type="hidden" name="_csrf" value="${_csrf.token}"><label class="w-100 mb-0" for="proof">Ảnh xác nhận (không bắt buộc)</label><input class="form-control" type="file" id="proof" name="proof" accept="image/*" capture="environment"><button class="btn btn-primary" type="submit">Đã giao và thu đủ tiền</button></form>
            <form action="${ctx}/shipper/shipments/${s.id}/fail" method="post"><input type="hidden" name="_csrf" value="${_csrf.token}"><input class="form-control" name="reason" placeholder="Lý do chưa giao được" aria-label="Lý do chưa giao được" maxlength="200" required><button class="btn btn-stamp" type="submit">Báo chưa giao được</button></form>
        </div>
    </c:if>
</c:if>

<div class="row g-5">
    <div class="col-lg-7">
        <div class="row">
            <div class="col-md-6"><div class="block">
                <h2>Người gửi</h2>
                <strong><c:out value="${s.senderName}"/></strong><br>
                <a href="tel:${fn:escapeXml(s.senderPhone)}"><c:out value="${s.senderPhone}"/></a><br>
                <c:out value="${s.senderAddress}"/>, <c:out value="${s.senderProvince.name}"/>
            </div></div>
            <div class="col-md-6"><div class="block">
                <h2>Người nhận</h2>
                <strong><c:out value="${s.receiverName}"/></strong><br>
                <a href="tel:${fn:escapeXml(s.receiverPhone)}"><c:out value="${s.receiverPhone}"/></a><br>
                <c:out value="${s.receiverAddress}"/>, <c:out value="${s.receiverProvince.name}"/>
            </div></div>
        </div>
        <div class="block">
            <h2>Hàng hóa</h2>
            <dl class="facts">
                <div><dt>Nội dung</dt><dd><c:out value="${s.goodsName}"/> (${s.goodsType.label})</dd></div>
                <div><dt>Khối lượng</dt><dd>${u:weight(s.weight)}<c:if test="${s.lengthCm > 0 and s.widthCm > 0 and s.heightCm > 0}">, ${s.lengthCm} × ${s.widthCm} × ${s.heightCm} cm</c:if></dd></div>
                <c:if test="${s.declaredValue > 0}"><div><dt>Giá trị khai báo</dt><dd>${u:money(s.declaredValue)}</dd></div></c:if>
                <c:if test="${not empty s.note}"><div><dt>Ghi chú</dt><dd><c:out value="${s.note}"/></dd></div></c:if>
                <div><dt>Bưu cục gửi</dt><dd><c:out value="${s.originBranch.name}"/></dd></div>
                <div><dt>Bưu cục giao</dt><dd><c:out value="${s.destinationBranch.name}"/></dd></div>
                <c:if test="${me.role != 'CUSTOMER'}">
                    <div><dt>Người lấy hàng</dt><dd><c:out value="${empty s.pickupShipper ? 'Chưa phân công' : s.pickupShipper.fullName}"/></dd></div>
                    <div><dt>Người giao hàng</dt><dd><c:out value="${empty s.deliveryShipper ? 'Chưa phân công' : s.deliveryShipper.fullName}"/></dd></div>
                </c:if>
            </dl>
        </div>
        <div class="block">
            <h2>Cước và tiền thu hộ</h2>
            <dl class="facts num">
                <div><dt>Gói dịch vụ</dt><dd><c:out value="${s.servicePackage.name}"/></dd></div>
                <div><dt>Cước vận chuyển</dt><dd>${u:money(s.shippingFee)}</dd></div>
                <c:if test="${s.insuranceFee > 0}"><div><dt>Phí bảo hiểm</dt><dd>${u:money(s.insuranceFee)}</dd></div></c:if>
                <c:if test="${s.codFee > 0}"><div><dt>Phí thu hộ</dt><dd>${u:money(s.codFee)}</dd></div></c:if>
                <c:if test="${s.discount > 0}"><div><dt>Giảm giá</dt><dd>-${u:money(s.discount)} (<c:out value="${s.voucher.code}"/>)</dd></div></c:if>
                <div class="sum"><dt>Tổng cước</dt><dd>${u:money(s.totalFee)}</dd></div>
                <div><dt>Thanh toán cước</dt><dd>${s.feePayer.label}, ${s.feePaid ? 'đã trả' : 'chưa trả'}</dd></div>
                <c:if test="${s.codAmount > 0}"><div><dt>Tiền thu hộ</dt><dd><strong>${u:money(s.codAmount)}</strong>, ${fn:toLowerCase(s.codStatus.label)}</dd></div></c:if>
            </dl>
        </div>
        <c:if test="${not empty s.proofImage}">
            <div class="block"><h2>Ảnh xác nhận giao hàng</h2><img class="img-fluid" src="${ctx}/shipments/${s.id}/proof" alt="Ảnh chụp khi giao hàng" style="max-height: 360px"></div>
        </c:if>
    </div>
    <div class="col-lg-5">
        <div class="block">
            <h2 class="mb-3">Hành trình</h2>
            <ol class="timeline">
                <c:forEach items="${history}" var="e">
                    <li class="tone-${e.status.tone}">
                        <time>${u:dt(e.createdAt)}</time><strong>${e.status.label}</strong>
                        <p><c:out value="${e.description}"/></p>
                        <c:if test="${not empty e.location}"><p class="soft"><c:out value="${e.location}"/></p></c:if>
                        <c:if test="${me.role != 'CUSTOMER' and not empty e.actor}"><p class="soft">Ghi bởi <c:out value="${e.actor.fullName}"/></p></c:if>
                    </li>
                </c:forEach>
            </ol>
        </div>
        <div class="block">
            <h2 class="mb-3">Trao đổi về đơn này</h2>
            <div class="chat" data-chat="${s.id}">
                <div class="chat-log" tabindex="0" aria-label="Các tin nhắn">
                    <c:if test="${empty messages}"><p class="soft" data-no-chat>${me.role == 'CUSTOMER' ? 'Nhắn cho bưu cục khi cần đổi giờ giao, địa chỉ hoặc hỏi về đơn.' : 'Chưa có tin nhắn. Tin bạn gửi sẽ được báo cho người gửi hàng.'}</p></c:if>
                    <c:forEach items="${messages}" var="m">
                        <div class="msg ${m.authorId == me.id ? 'mine' : ''}"><small><c:out value="${m.authorName}"/> (${m.authorRole}), ${m.time}</small><p><c:out value="${m.content}"/></p></div>
                    </c:forEach>
                </div>
                <form><input class="form-control" name="content" maxlength="1000" placeholder="Nhập tin nhắn" aria-label="Tin nhắn" autocomplete="off"><button class="btn btn-primary" type="submit">Gửi</button></form>
            </div>
        </div>
    </div>
</div>
</div>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
