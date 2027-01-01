<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Giao nhận hàng hóa"/>
<%@ include file="/WEB-INF/views/common/public-top.jspf" %>
<div class="desk">
    <div class="container">
        <div class="waybill">
            <div class="wb-grid">
                <div class="wb-main">
                    <div class="wb-title">
                        <h1>Gửi đi đâu cũng biết hàng đang ở đâu</h1>
                        <p>UTEExpress lấy hàng tận nơi, trung chuyển qua mạng lưới bưu cục và thu hộ tiền. Mỗi chặng đều được ghi lại để bạn và người nhận cùng xem.</p>
                    </div>
                    <div class="wb-track">
                        <form action="${ctx}/tracking" method="get">
                            <label for="code">Mã vận đơn</label>
                            <div class="d-flex gap-2">
                                <input class="form-control" type="search" id="code" name="code" placeholder="UTE2612..." autocomplete="off" required>
                                <button class="btn btn-primary nowrap" type="submit">Tra cứu</button>
                            </div>
                        </form>
                        <div class="wb-code">
                            <svg data-barcode="UTEEXPRESS" data-height="52" data-color="#233f94" aria-hidden="true"></svg>
                            <c:if test="${empty me}"><a class="btn btn-line" href="${ctx}/register">Mở tài khoản để gửi hàng</a></c:if>
                            <c:if test="${me.role == 'CUSTOMER'}"><a class="btn btn-line" href="${ctx}/customer/shipments/new">Tạo vận đơn mới</a></c:if>
                        </div>
                    </div>
                </div>
                <div class="wb-stub">
                    <h2>Tính cước</h2>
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
</div>

<section class="section">
    <div class="container">
        <h2>Đường đi của một kiện hàng</h2>
        <ol class="journey">
            <li><strong>Tạo đơn</strong>Điền thông tin và in nhãn, hoặc để shipper viết tay.</li>
            <li><strong>Lấy hàng</strong>Shipper của bưu cục gần nhất đến tận nơi lấy.</li>
            <li><strong>Nhập kho</strong>Bưu cục kiểm tra, cân lại và xếp vào chuyến.</li>
            <li><strong>Trung chuyển</strong>Xe chạy giữa các kho, mỗi lần đến và đi đều được ghi.</li>
            <li><strong>Giao và thu hộ</strong>Người nhận ký nhận, tiền COD được trả về cho bạn.</li>
        </ol>
    </div>
</section>

<section class="section">
    <div class="container">
        <h2>Giá cước theo vùng</h2>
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
        <p class="soft mt-3 mb-0">Các cột gói dịch vụ là thời gian giao dự kiến. <a href="${ctx}/pricing">Xem cách tính đầy đủ</a></p>
    </div>
</section>

<section class="section">
    <div class="container">
        <h2>Bưu cục đang hoạt động</h2>
        <div class="row">
            <c:forEach items="${branches}" var="b">
                <div class="col-md-6 col-lg-4 mb-3">
                    <strong><c:out value="${b.name}"/></strong>
                    <div class="soft"><c:out value="${b.address}"/></div>
                </div>
            </c:forEach>
        </div>
    </div>
</section>
<%@ include file="/WEB-INF/views/common/public-bottom.jspf" %>
