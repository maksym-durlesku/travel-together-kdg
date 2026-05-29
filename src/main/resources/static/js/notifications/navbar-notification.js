// navbar-notification.js
const POLL_INTERVAL = 15000;

async function pollUnreadCount() {
    try {
        const res = await fetch('/api/notifications/unread-count');
        if (!res.ok) return;
        const data = await res.json();
        const badge = document.getElementById('notif-badge');
        if (!badge) return;
        badge.textContent = data.count;
        badge.style.display = data.count > 0 ? 'inline' : 'none';
    } catch (err) {
        console.error('Notification poll failed:', err);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    pollUnreadCount();
    setInterval(pollUnreadCount, POLL_INTERVAL);
});