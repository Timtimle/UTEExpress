<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Tạo vận đơn"/>
<%@ include file="/WEB-INF/views/common/app-top.jspf" %>
<div class="page-head"><h1>Tạo vận đơn</h1></div>
<c:if test="${not empty errors}">
    <div class="error-summary" role="alert" tabindex="-1">
        <h2>Còn thông tin chưa đúng</h2>
        <ul><c:forEach items="${errors}" var="e"><li><a href="#${e.key}"><c:out value="${e.value}"/></a></li></c:forEach></ul>
    </div>
</c:if>
<form action="${ctx}/customer/shipments" method="post" data-fee="Điền nơi gửi, nơi nhận và khối lượng để xem cước" novalidate>
<input type="hidden" name="_csrf" value="${_csrf.token}">
<div class="row g-5">
    <div class="col-lg-8">
        <fieldset><legend>Người gửi</legend>
            <div class="row g-3">
    <div class="col-md-6">
        <div class="${not empty errors.senderName ? 'has-error' : ''}">
        <label class="form-label" for="senderName">Họ tên</label>
        <c:if test="${not empty errors.senderName}"><p class="field-error" id="senderName-error">${errors.senderName}</p></c:if>
        <input class="form-control" type="text" id="senderName" name="senderName" value="${fn:escapeXml(form.senderName)}" maxlength="100">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.senderPhone ? 'has-error' : ''}">
        <label class="form-label" for="senderPhone">Số điện thoại</label>
        <c:if test="${not empty errors.senderPhone}"><p class="field-error" id="senderPhone-error">${errors.senderPhone}</p></c:if>
        <input class="form-control" type="tel" id="senderPhone" name="senderPhone" value="${fn:escapeXml(form.senderPhone)}" maxlength="10">
        </div>
    </div>
    <div class="col-md-7">
        <div class="${not empty errors.senderAddress ? 'has-error' : ''}">
        <label class="form-label" for="senderAddress">Địa chỉ lấy hàng</label>
        <c:if test="${not empty errors.senderAddress}"><p class="field-error" id="senderAddress-error">${errors.senderAddress}</p></c:if>
        <input class="form-control" type="text" id="senderAddress" name="senderAddress" value="${fn:escapeXml(form.senderAddress)}" maxlength="255">
        </div>
    </div>
    <div class="col-md-5">
        <div class="${not empty errors.senderProvinceId ? 'has-error' : ''}">
        <label class="form-label" for="senderProvinceId">Tỉnh, thành phố</label>
        <c:if test="${not empty errors.senderProvinceId}"><p class="field-error" id="senderProvinceId-error">${errors.senderProvinceId}</p></c:if>
        <select class="form-select" id="senderProvinceId" name="senderProvinceId">
            <option value="">Chọn</option>
            <c:forEach items="${provinces}" var="o"><option value="${o.id}" ${o.id == form.senderProvinceId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        </div>
    </div>
            </div>
        </fieldset>
        <fieldset><legend>Người nhận</legend>
            <div class="row g-3">
    <div class="col-md-6">
        <div class="${not empty errors.receiverName ? 'has-error' : ''}">
        <label class="form-label" for="receiverName">Họ tên</label>
        <c:if test="${not empty errors.receiverName}"><p class="field-error" id="receiverName-error">${errors.receiverName}</p></c:if>
        <input class="form-control" type="text" id="receiverName" name="receiverName" value="${fn:escapeXml(form.receiverName)}" maxlength="100">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.receiverPhone ? 'has-error' : ''}">
        <label class="form-label" for="receiverPhone">Số điện thoại</label>
        <c:if test="${not empty errors.receiverPhone}"><p class="field-error" id="receiverPhone-error">${errors.receiverPhone}</p></c:if>
        <input class="form-control" type="tel" id="receiverPhone" name="receiverPhone" value="${fn:escapeXml(form.receiverPhone)}" maxlength="10">
        </div>
    </div>
    <div class="col-md-7">
        <div class="${not empty errors.receiverAddress ? 'has-error' : ''}">
        <label class="form-label" for="receiverAddress">Địa chỉ giao hàng</label>
        <c:if test="${not empty errors.receiverAddress}"><p class="field-error" id="receiverAddress-error">${errors.receiverAddress}</p></c:if>
        <input class="form-control" type="text" id="receiverAddress" name="receiverAddress" value="${fn:escapeXml(form.receiverAddress)}" maxlength="255">
        </div>
    </div>
    <div class="col-md-5">
        <div class="${not empty errors.receiverProvinceId ? 'has-error' : ''}">
        <label class="form-label" for="receiverProvinceId">Tỉnh, thành phố</label>
        <c:if test="${not empty errors.receiverProvinceId}"><p class="field-error" id="receiverProvinceId-error">${errors.receiverProvinceId}</p></c:if>
        <select class="form-select" id="receiverProvinceId" name="receiverProvinceId">
            <option value="">Chọn</option>
            <c:forEach items="${provinces}" var="o"><option value="${o.id}" ${o.id == form.receiverProvinceId ? 'selected' : ''}><c:out value="${o.name}"/></option></c:forEach>
        </select>
        </div>
    </div>
            </div>
        </fieldset>
        <fieldset><legend>Hàng hóa</legend>
            <div class="row g-3">
    <div class="col-md-7">
        <div class="${not empty errors.goodsName ? 'has-error' : ''}">
        <label class="form-label" for="goodsName">Nội dung hàng</label>
        <c:if test="${not empty errors.goodsName}"><p class="field-error" id="goodsName-error">${errors.goodsName}</p></c:if>
        <input class="form-control" type="text" id="goodsName" name="goodsName" value="${fn:escapeXml(form.goodsName)}" maxlength="150">
        </div>
    </div>
    <div class="col-md-5">
        <div class="${not empty errors.goodsType ? 'has-error' : ''}">
        <label class="form-label" for="goodsType">Loại hàng</label>
        <c:if test="${not empty errors.goodsType}"><p class="field-error" id="goodsType-error">${errors.goodsType}</p></c:if>
        <select class="form-select" id="goodsType" name="goodsType">
            <option value="">Chọn</option>
            <c:forEach items="${goodsTypes}" var="o"><option value="${o}" ${o == form.goodsType ? 'selected' : ''}><c:out value="${o.label}"/></option></c:forEach>
        </select>
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.weight ? 'has-error' : ''}">
        <label class="form-label" for="weight">Khối lượng (g)</label>
        <c:if test="${not empty errors.weight}"><p class="field-error" id="weight-error">${errors.weight}</p></c:if>
        <input class="form-control" type="number" id="weight" name="weight" value="${fn:escapeXml(form.weight)}" min="1" max="50000" inputmode="numeric">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.lengthCm ? 'has-error' : ''}">
        <label class="form-label" for="lengthCm">Dài (cm)</label>
        <c:if test="${not empty errors.lengthCm}"><p class="field-error" id="lengthCm-error">${errors.lengthCm}</p></c:if>
        <input class="form-control" type="number" id="lengthCm" name="lengthCm" value="${fn:escapeXml(form.lengthCm)}" min="0" inputmode="numeric">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.widthCm ? 'has-error' : ''}">
        <label class="form-label" for="widthCm">Rộng (cm)</label>
        <c:if test="${not empty errors.widthCm}"><p class="field-error" id="widthCm-error">${errors.widthCm}</p></c:if>
        <input class="form-control" type="number" id="widthCm" name="widthCm" value="${fn:escapeXml(form.widthCm)}" min="0" inputmode="numeric">
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="${not empty errors.heightCm ? 'has-error' : ''}">
        <label class="form-label" for="heightCm">Cao (cm)</label>
        <c:if test="${not empty errors.heightCm}"><p class="field-error" id="heightCm-error">${errors.heightCm}</p></c:if>
        <input class="form-control" type="number" id="heightCm" name="heightCm" value="${fn:escapeXml(form.heightCm)}" min="0" inputmode="numeric">
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.declaredValue ? 'has-error' : ''}">
        <label class="form-label" for="declaredValue">Giá trị hàng (đ)</label>
        <c:if test="${not empty errors.declaredValue}"><p class="field-error" id="declaredValue-error">${errors.declaredValue}</p></c:if>
        <input class="form-control" type="number" id="declaredValue" name="declaredValue" value="${fn:escapeXml(form.declaredValue)}" min="0" inputmode="numeric">
        <div class="form-text">Căn cứ bồi thường nếu mất hoặc hỏng</div>
        </div>
    </div>
    <div class="col-md-6">
        <div class="${not empty errors.codAmount ? 'has-error' : ''}">
        <label class="form-label" for="codAmount">Tiền thu hộ COD (đ)</label>
        <c:if test="${not empty errors.codAmount}"><p class="field-error" id="codAmount-error">${errors.codAmount}</p></c:if>
        <input class="form-control" type="number" id="codAmount" name="codAmount" value="${fn:escapeXml(form.codAmount)}" min="0" inputmode="numeric">
        <div class="form-text">Để trống nếu không cần thu</div>
        </div>
    </div>
    <div class="col-12">
        <div class="${not empty errors.note ? 'has-error' : ''}">
        <label class="form-label" for="note">Ghi chú cho shipper</label>
        <c:if test="${not empty errors.note}"><p class="field-error" id="note-error">${errors.note}</p></c:if>
        <input class="form-control" type="text" id="note" name="note" value="${fn:escapeXml(form.note)}" maxlength="500">
        </div>
    </div>
            </div>
        </fieldset>
        <fieldset><legend>Dịch vụ</legend>
            <div class="${not empty errors.servicePackageId ? 'has-error' : ''}" id="servicePackageId"><c:if test="${not empty errors.servicePackageId}"><p class="field-error" id="servicePackageId-error">${errors.servicePackageId}</p></c:if></div>
            <div class="row g-2">
                <c:forEach items="${packages}" var="p" varStatus="i">
                    <div class="col-md-4"><label class="choice"><input class="form-check-input" type="radio" name="servicePackageId" value="${p.id}" ${p.id == form.servicePackageId or (empty form.servicePackageId and i.first) ? 'checked' : ''}><strong><c:out value="${p.name}"/></strong><span class="soft"><c:out value="${p.description}"/></span></label></div>
                </c:forEach>
            </div>
            <p class="form-label mt-3">Ai trả cước?</p>
            <c:forEach items="${feePayers}" var="o">
                <div class="form-check form-check-inline"><input class="form-check-input" type="radio" id="payer-${o}" name="feePayer" value="${o}" ${o == form.feePayer ? 'checked' : ''}><label class="form-check-label" for="payer-${o}">${o.label}</label></div>
            </c:forEach>
        </fieldset>
    </div>
    <div class="col-lg-4">
        <div class="block position-sticky" style="top: 1rem">
            <h2>Cước phí</h2>
            <dl class="facts num" aria-live="polite">
                <div><dt>Vận chuyển</dt><dd data-fee-out="shipping">-</dd></div>
                <div><dt>Bảo hiểm</dt><dd data-fee-out="insurance">-</dd></div>
                <div><dt>Thu hộ</dt><dd data-fee-out="cod">-</dd></div>
                <div><dt>Giảm giá</dt><dd data-fee-out="discount">-</dd></div>
                <div class="sum"><dt>Tổng cước</dt><dd data-fee-out="total">-</dd></div>
            </dl>
            <p class="soft mt-2" data-fee-out="message"></p>
            <label class="form-label" for="voucherCode">Mã giảm giá</label>
            <input class="form-control text-uppercase" id="voucherCode" name="voucherCode" value="${fn:escapeXml(form.voucherCode)}" autocomplete="off">
            <button class="btn btn-primary w-100 mt-3" type="submit">Tạo vận đơn</button>
        </div>
    </div>
</div>
</form>
<%@ include file="/WEB-INF/views/common/app-bottom.jspf" %>
