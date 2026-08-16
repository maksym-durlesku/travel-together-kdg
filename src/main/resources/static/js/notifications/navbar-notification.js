const POLL_INTERVAL = 15000;

async function pollNotifications() {
    try {
        const res = await fetch('/api/notifications/navbar');
        if (!res.ok) return;
        const data = await res.json();

        const badge = document.getElementById('notif-badge');
        if (badge) {
            badge.textContent = data.count;
            badge.style.display = data.count > 0 ? 'inline' : 'none';
        }

        renderDropdown(data.notifications);
    } catch (err) {
        console.error('Notification poll failed:', err);
    }
}

function renderDropdown(notifications) {
    const list = document.getElementById('notif-dropdown-list');
    if (!list) return;

    list.querySelectorAll('.notif-item').forEach(el => el.remove());

    const divider = list.querySelector('.dropdown-divider')?.closest('li');

    if (notifications.length === 0) {
        const empty = document.createElement('li');
        empty.className = 'notif-item dropdown-item text-muted';
        empty.textContent = 'No notifications';
        list.insertBefore(empty, divider);
    } else {
        notifications.forEach(n => {
            const li = document.createElement('li');
            li.className = 'notif-item';
            li.innerHTML = `
                <a class="dropdown-item small ${!n.read ? 'unread' : ''}"
                   href="/notifications/go/${n.id}">
                    <div>${escapeHtml(n.content)}</div>
                    <small class="text-muted d-block">${escapeHtml(n.receivedAt)}</small>
                </a>`;
            list.insertBefore(li, divider);
        });
    }
}

function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str ?? '';
    return div.innerHTML;
}

document.addEventListener('DOMContentLoaded', () => {
    pollNotifications();
    setInterval(pollNotifications, POLL_INTERVAL);
});