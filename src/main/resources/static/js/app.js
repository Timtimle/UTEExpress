/* UTEExpress: các tương tác chung trên trang. Không phụ thuộc thư viện nào ngoài Bootstrap. */
(function () {
    'use strict';

    const meta = name => document.querySelector(`meta[name="${name}"]`)?.content || '';
    const ctx = meta('ctx');
    const money = value => Number(value).toLocaleString('vi-VN') + ' đ';

    /* ---------- Menu trên điện thoại ---------- */
    document.querySelectorAll('[data-toggle-side]').forEach(button => {
        button.addEventListener('click', event => {
            event.stopPropagation();
            const open = document.querySelector('.side').classList.toggle('open');
            button.setAttribute('aria-expanded', open);
        });
    });
    document.addEventListener('click', event => {
        if (!event.target.closest('.side')) {
            document.querySelector('.side.open')?.classList.remove('open');
        }
    });

    /* ---------- Hỏi lại trước thao tác khó hoàn tác: thêm data-confirm="..." vào nút ---------- */
    const modalElement = document.getElementById('confirmModal');
    document.addEventListener('submit', event => {
        const button = event.submitter;
        if (!button || !button.dataset.confirm || button.dataset.confirmed || !modalElement) {
            return;
        }
        event.preventDefault();
        modalElement.querySelector('[data-message]').textContent = button.dataset.confirm;
        const accept = modalElement.querySelector('[data-accept]');
        accept.textContent = button.textContent.trim();
        const modal = bootstrap.Modal.getOrCreateInstance(modalElement);
        accept.onclick = () => {
            button.dataset.confirmed = '1';
            modal.hide();
            event.target.requestSubmit(button);
        };
        modal.show();
    });

    /* Chặn bấm gửi hai lần. Chờ một nhịp để nút vẫn được gửi kèm form. */
    document.addEventListener('submit', event => {
        if (event.defaultPrevented || event.target.method === 'get' || !event.submitter) {
            return;
        }
        setTimeout(() => { event.submitter.disabled = true; }, 0);
    });
    window.addEventListener('pageshow', () => {
        document.querySelectorAll('button[disabled][type="submit"]').forEach(b => { b.disabled = false; });
    });

    /* ---------- Chọn nhiều vận đơn và thanh thao tác hàng loạt ---------- */
    document.querySelectorAll('[data-batch]').forEach(form => {
        const all = form.querySelector('[data-pick-all]');
        const boxes = [...form.querySelectorAll('input[name="ids"], input[name="shipmentIds"]')];
        const bar = form.querySelector('.batchbar');
        const counter = form.querySelector('[data-picked]');
        const refresh = () => {
            const picked = boxes.filter(b => b.checked);
            boxes.forEach(b => b.closest('tr').classList.toggle('picked', b.checked));
            if (counter) {
                counter.textContent = picked.length;
            }
            bar?.classList.toggle('on', picked.length > 0);
            if (all) {
                all.checked = picked.length > 0 && picked.length === boxes.length;
                all.indeterminate = picked.length > 0 && picked.length < boxes.length;
            }
        };
        all?.addEventListener('change', () => { boxes.forEach(b => { b.checked = all.checked; }); refresh(); });
        boxes.forEach(b => b.addEventListener('change', refresh));
        form.querySelector('[data-pick-none]')?.addEventListener('click', () => {
            boxes.forEach(b => { b.checked = false; });
            refresh();
        });
        refresh();
    });

    /* ---------- Tính cước ngay khi nhập ---------- */
    document.querySelectorAll('[data-fee]').forEach(form => {
        const out = name => document.querySelectorAll(`[data-fee-out="${name}"]`);
        const show = (name, text) => out(name).forEach(el => { el.textContent = text; });
        const value = name => {
            const field = form.elements[name];
            const raw = field ? (field.value ?? '').toString().trim() : '';
            return raw === '' ? null : raw;
        };
        let timer;
        let latest = 0;

        const calculate = async () => {
            const body = {};
            ['senderProvinceId', 'receiverProvinceId', 'servicePackageId', 'weight', 'lengthCm', 'widthCm', 'heightCm',
                'codAmount', 'declaredValue'].forEach(name => { body[name] = value(name) === null ? null : Number(value(name)); });
            body.voucherCode = value('voucherCode');
            if (!body.senderProvinceId || !body.receiverProvinceId || !body.servicePackageId || !body.weight) {
                show('message', form.dataset.fee || 'Chọn nơi gửi, nơi nhận và khối lượng để xem cước');
                return;
            }
            const turn = ++latest;
            try {
                const response = await fetch(ctx + '/api/v1/public/fee', {
                    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
                });
                const data = await response.json();
                if (turn !== latest) {
                    return;   // đã có lần tính mới hơn
                }
                if (!response.ok) {
                    show('message', data.errors ? Object.values(data.errors)[0] : data.message);
                    show('total', '-');
                    return;
                }
                show('total', money(data.totalFee));
                show('shipping', money(data.shippingFee));
                show('insurance', money(data.insuranceFee));
                show('cod', money(data.codFee));
                show('discount', (data.discount ? '-' : '') + money(data.discount));
                show('message', `${data.zoneLabel}, tính theo ${Number(data.chargeableWeight).toLocaleString('vi-VN')} g. `
                    + `Dự kiến giao ${data.expectedDate.split('-').reverse().join('/')}.`);
            } catch (error) {
                show('message', 'Chưa tính được cước, hãy kiểm tra kết nối mạng');
            }
        };
        const schedule = () => { clearTimeout(timer); timer = setTimeout(calculate, 250); };
        form.addEventListener('input', schedule);
        form.addEventListener('change', schedule);
        form.addEventListener('submit', event => {
            if (form.hasAttribute('data-fee-only')) {
                event.preventDefault();
                calculate();
            }
        });
        calculate();
    });

    /* ---------- Biểu đồ cột: <div data-chart='[{"label":"01/12","value":120}]' data-unit="đ"> ---------- */
    document.querySelectorAll('[data-chart]').forEach(box => {
        const points = JSON.parse(box.dataset.chart);
        const unit = box.dataset.unit ? ' ' + box.dataset.unit : '';
        const width = Math.max(box.clientWidth, 300);
        const height = 240;
        const pad = { top: 12, right: 4, bottom: 26, left: 56 };
        const top = niceMax(Math.max(...points.map(p => p.value), 1));
        const step = (width - pad.left - pad.right) / points.length;
        const y = v => pad.top + (height - pad.top - pad.bottom) * (1 - v / top);
        const every = Math.ceil(points.length / Math.floor((width - pad.left) / 52));
        const short = v => v >= 1e6 ? (v / 1e6).toLocaleString('vi-VN', { maximumFractionDigits: 2 }) + ' tr'
            : v >= 1e3 ? (v / 1e3).toLocaleString('vi-VN') + 'k' : v.toLocaleString('vi-VN');

        let svg = `<svg class="chart" viewBox="0 0 ${width} ${height}" role="img" aria-label="${box.dataset.title || 'Biểu đồ'}">`;
        [0, 0.5, 1].forEach(r => {
            svg += `<line x1="${pad.left}" x2="${width}" y1="${y(top * r)}" y2="${y(top * r)}"/>`
                + `<text x="${pad.left - 8}" y="${y(top * r) + 4}" text-anchor="end">${short(top * r)}</text>`;
        });
        points.forEach((p, i) => {
            const x = pad.left + step * i;
            svg += `<rect tabindex="0" data-i="${i}" x="${x + step * 0.15}" width="${step * 0.7}" y="${y(p.value)}" height="${y(0) - y(p.value)}"/>`;
            if (i % every === 0) {
                svg += `<text x="${x + step / 2}" y="${height - 8}" text-anchor="middle">${p.label}</text>`;
            }
        });
        box.innerHTML = svg + '</svg><div class="chart-tip soft num" aria-live="polite"></div>';
        const tip = box.querySelector('.chart-tip');
        const total = points.reduce((sum, p) => sum + p.value, 0);
        const rest = `Cả kỳ: ${total.toLocaleString('vi-VN')}${unit}`;
        tip.textContent = rest;
        const describe = event => {
            const p = points[event.target.dataset?.i];
            tip.textContent = p ? `Ngày ${p.label}: ${p.value.toLocaleString('vi-VN')}${unit}` : rest;
        };
        box.addEventListener('mouseover', describe);
        box.addEventListener('focusin', describe);
        box.addEventListener('mouseleave', () => { tip.textContent = rest; });
    });

    function niceMax(value) {
        const base = Math.pow(10, Math.floor(Math.log10(value)));
        const step = [1, 2, 4, 5, 10].find(s => s * base >= value);
        return Math.max(step * base, 2);
    }

    /* ---------- Mã vạch CODE128 (JsBarcode) ---------- */
    document.querySelectorAll('svg[data-barcode]').forEach(svg => {
        if (window.JsBarcode) {
            JsBarcode(svg, svg.dataset.barcode, {
                format: 'CODE128', displayValue: false, margin: 0, height: Number(svg.dataset.height || 60),
                width: Number(svg.dataset.width || 2), lineColor: svg.dataset.color || '#000', background: 'transparent'
            });
        }
    });

    /* ---------- Kiểm tra dung lượng ảnh trước khi gửi ---------- */
    document.querySelectorAll('input[type="file"]').forEach(input => {
        input.addEventListener('change', () => {
            const tooBig = input.files[0] && input.files[0].size > 5 * 1024 * 1024;
            input.setCustomValidity(tooBig ? 'Ảnh quá lớn, hãy chọn ảnh dưới 5 MB' : '');
            input.reportValidity();
        });
    });

    document.querySelector('.error-summary')?.focus();
    document.querySelector('[data-print]')?.addEventListener('click', () => window.print());
})();
