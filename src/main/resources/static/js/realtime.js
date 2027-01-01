/*
 * Kết nối WebSocket (STOMP qua SockJS) và cập nhật trang khi có dữ liệu mới:
 *   - thông báo riêng của người dùng      /user/queue/notifications
 *   - hành trình vận đơn đang mở          /topic/tracking.{mã}
 *   - trao đổi trong vận đơn              /topic/chat.{id}
 *   - bảng điều phối của bưu cục          /topic/branch.{id}
 */
(function () {
    'use strict';

    const meta = name => document.querySelector(`meta[name="${name}"]`)?.content || '';
    const ctx = meta('ctx');
    const tracking = document.querySelector('[data-track]');
    const chat = document.querySelector('[data-chat]');
    const board = document.querySelector('[data-branch]');
    const loggedIn = Boolean(meta('user-id'));

    if (!window.SockJS || !window.Stomp || !(loggedIn || tracking)) {
        return;
    }

    let client;
    let retry = 1000;

    function connect() {
        client = Stomp.over(new SockJS(ctx + '/ws'));
        client.debug = null;
        client.connect({}, () => {
            retry = 1000;
            const listen = (destination, handler) => client.subscribe(destination, frame => handler(JSON.parse(frame.body)));
            if (loggedIn) {
                listen('/user/queue/notifications', onNotification);
            }
            if (tracking) {
                listen('/topic/tracking.' + tracking.dataset.track, onTracking);
            }
            if (chat) {
                listen('/topic/chat.' + chat.dataset.chat, onChat);
                setChatReady(true);
            }
            if (board) {
                listen('/topic/branch.' + board.dataset.branch, onBoardChange);
            }
        }, () => {
            // Mất kết nối: thử lại, giãn dần tới 30 giây
            setChatReady(false);
            setTimeout(connect, retry);
            retry = Math.min(retry * 2, 30000);
        });
    }

    /* Mọi nội dung nhận từ mạng đều gán bằng textContent để không chạy HTML lạ */
    function element(tag, className, text) {
        const el = document.createElement(tag);
        if (className) {
            el.className = className;
        }
        if (text !== undefined && text !== null) {
            el.textContent = text;
        }
        return el;
    }

    function onNotification(n) {
        document.querySelectorAll('.bell').forEach(bell => {
            let badge = bell.querySelector('span');
            if (!badge) {
                badge = bell.appendChild(element('span', '', '0'));
            }
            badge.textContent = Number(badge.textContent) + 1;
        });
        const toast = element('div', 'toast-ute');
        const link = element('a', '', n.title);
        link.href = `${ctx}/notifications/${n.id}`;
        toast.append(link, element('div', '', n.content));
        document.getElementById('toasts').append(toast);
        setTimeout(() => toast.remove(), 8000);
    }

    function onTracking(event) {
        const list = tracking.querySelector('.timeline');
        const item = element('li', `tone-${event.tone} fresh`);
        item.append(element('time', '', event.time), element('strong', '', event.statusLabel), element('p', '', event.description));
        if (event.location) {
            item.append(element('p', 'soft', event.location));
        }
        list.prepend(item);

        const status = tracking.querySelector('[data-status]');
        status.className = 'st st-' + event.tone;
        status.textContent = event.statusLabel;
        const route = tracking.querySelector('.route');
        route.classList.toggle('stopped', ['fail', 'off'].includes(event.tone));
        route.querySelectorAll('li').forEach((li, i) => {
            li.classList.toggle('past', i < event.step);
            li.classList.toggle('now', i === event.step);
        });
        // Nút thao tác được dựng ở máy chủ theo trạng thái cũ nên mời tải lại
        document.querySelector('[data-stale]')?.removeAttribute('hidden');
    }

    function onBoardChange() {
        document.querySelector('[data-stale]')?.removeAttribute('hidden');
    }

    /* ---------- Trao đổi ---------- */
    const log = chat?.querySelector('.chat-log');

    function onChat(message) {
        const mine = String(message.authorId) === meta('user-id');
        const box = element('div', 'msg' + (mine ? ' mine' : ''));
        box.append(element('small', '', `${message.authorName} (${message.authorRole}), ${message.time}`), element('p', '', message.content));
        log.querySelector('[data-no-chat]')?.remove();
        log.append(box);
        log.scrollTop = log.scrollHeight;
    }

    function setChatReady(ready) {
        chat?.querySelectorAll('input, button').forEach(el => { el.disabled = !ready; });
    }

    if (chat) {
        log.scrollTop = log.scrollHeight;
        setChatReady(false);
        chat.querySelector('form').addEventListener('submit', event => {
            event.preventDefault();
            const input = event.target.elements.content;
            const content = input.value.trim();
            if (content) {
                client.send('/app/chat/' + chat.dataset.chat, {}, JSON.stringify({ content }));
                input.value = '';
            }
            input.focus();
        });
    }

    connect();
})();
