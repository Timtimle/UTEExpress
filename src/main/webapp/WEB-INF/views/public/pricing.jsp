<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Bảng giá"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="container pt-4 pt-lg-5">
    <h1>Bảng giá cước</h1>
    <div class="row g-5 mt-0">
        <div class="col-lg-8">
    <div class="table-wrap">
        <table class="table-ute">
            <thead><tr><th>Vùng</th><th class="end">Cước cơ bản</th><th class="end">Mỗi 500 g tiếp theo</th><c:forEach items="${packages}" var="p"><th><c:out value="${p.name}"/></th></c:forEach></tr></thead>
            <tbody>
            <c:forEach items="${rules}" var="r">
                <tr>
                    <td><strong>${r.zone.label}</strong></td>
                    <td class="end">${u:money(r.baseFee)}<small>đến ${u:weight(r.baseWeight)}</small></td>
                    <td class="end">${u:money(r.extraFee)}</td>
                    <c:forEach items="${packages}" var="p"><c:set var="d" value="${p.daysFor(r.zone)}"/><td class="nowrap">${d == 0 ? 'Trong ngày' : ''}<c:if test="${d > 0}">${d} ngày</c:if></td></c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
            <h2 class="mt-5">Gói dịch vụ</h2>
            <dl class="facts">
                <c:forEach items="${packages}" var="p">
                    <div><dt><c:out value="${p.name}"/></dt><dd><c:out value="${p.description}"/>. Cước nhân hệ số ${p.multiplier}.</dd></div>
                </c:forEach>
            </dl>
            <h2 class="mt-5">Cách tính</h2>
            <p>Cước vận chuyển bằng cước cơ bản cộng phần khối lượng vượt, nhân với hệ số của gói dịch vụ, rồi làm tròn lên 500 đ.</p>
            <p>Hàng cồng kềnh được tính theo khối lượng quy đổi: dài × rộng × cao (cm) chia 5, ra số gram. Hệ thống lấy số lớn hơn giữa khối lượng cân được và khối lượng quy đổi.</p>
            <p>Miễn phí thu hộ và bảo hiểm cho 1.000.000 đ đầu tiên. Phần vượt tính 0,8% phí thu hộ và 0,5% phí bảo hiểm.</p>
        </div>
        <div class="col-lg-4">
            <div class="block">
                <h2>Tính cước thử</h2>
                <form data-fee="Chọn nơi gửi và nơi nhận để xem cước" data-fee-only>
                    <div class="mb-3">
                        <label class="form-label" for="q-senderProvinceId">Gửi từ</label>
                        <select class="form-select" id="q-senderProvinceId" name="senderProvinceId">
                            <option value="">Chọn tỉnh, thành phố</option>
                            <c:forEach items="${provinces}" var="o"><option value="${o.id}"><c:out value="${o.name}"/></option></c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="q-receiverProvinceId">Đến</label>
                        <select class="form-select" id="q-receiverProvinceId" name="receiverProvinceId">
                            <option value="">Chọn tỉnh, thành phố</option>
                            <c:forEach items="${provinces}" var="o"><option value="${o.id}"><c:out value="${o.name}"/></option></c:forEach>
                        </select>
                    </div>
                    <div class="row g-2">
                        <div class="col-5">
                            <label class="form-label" for="q-weight">Khối lượng (g)</label>
                            <input class="form-control" type="number" id="q-weight" name="weight" value="500" min="1" max="50000" step="100" inputmode="numeric">
                        </div>
                        <div class="col-7">
                            <label class="form-label" for="q-package">Gói dịch vụ</label>
                            <select class="form-select" id="q-package" name="servicePackageId">
                                <c:forEach items="${packages}" var="p"><option value="${p.id}"><c:out value="${p.name}"/></option></c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="fee-total" aria-live="polite"><span>Cước dự tính</span><strong data-fee-out="total"></strong></div>
                    <p class="soft mb-0" data-fee-out="message"></p>
                </form>
            </div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
