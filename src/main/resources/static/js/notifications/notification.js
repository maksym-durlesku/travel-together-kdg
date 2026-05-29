const POLL_INTERVAL = 15000; // 15 seconds


async function fetchNotifications() {
    try {
        const res = await fetch('/api/notifications');
        if (!res.ok) return;
        const notifications = await res.json();
        renderNotifications(notifications);
        updateNotificationCount(notifications.length);
        updateUnreadBadge(notifications.filter(n => !n.read).length);
    } catch (err) {
        console.error('Failed to fetch notifications:', err);
    }
}


function renderNotifications(notifications) {
    const list = document.getElementById('notificationList');
    if (!list) return;

    if (notifications.length === 0) {
        list.innerHTML = `
            <div class="list-group-item text-center text-muted py-5">
                No notifications yet.
            </div>`;
        return;
    }

    list.innerHTML = notifications.map(n => `
        <div class="list-group-item notification-item d-flex justify-content-between align-items-center ${!n.read ? 'unread' : ''}"
             onclick="goToNotification(${n.id})">

            <div>
                <div class="fw-semibold notification-text">${escapeHtml(n.content)}</div>
                <div class="text-muted small">${escapeHtml(n.receivedAt)}</div>
            </div>

            <div class="d-flex gap-2">
                ${!n.read ? `
                    <button class="btn btn-sm btn-light border read-btn"
                            onclick="event.stopPropagation(); markAsRead(${n.id})">
                        Read
                    </button>` : ''}

                <button class="btn btn-sm btn-outline-danger delete-btn"
                        onclick="event.stopPropagation(); deleteNotification(${n.id})">
                    Delete
                </button>
            </div>
        </div>
    `).join('');
}

function updateNotificationCount(total) {
    const countEl = document.querySelector('.card-header .text-muted.small');
    if (countEl) countEl.textContent = `${total} notifications`;
}

function updateUnreadBadge(unreadCount) {
    // Update navbar badge if you have one — adjust selector to match yours
    const badge = document.getElementById('notif-badge');
    if (!badge) return;
    badge.textContent = unreadCount;
    badge.style.display = unreadCount > 0 ? 'inline' : 'none';
}


async function goToNotification(id) {
    // Mark as read via API, then redirect to the link
    await fetch(`/api/notifications/${id}/read`, { method: 'POST' });
    window.location.href = `/notifications/go/${id}`;
}

async function markAsRead(id) {
    try {
        const res = await fetch(`/api/notifications/${id}/read`, { method: 'POST' });
        if (res.ok) await fetchNotifications(); // re-render immediately
    } catch (err) {
        console.error('Failed to mark as read:', err);
    }
}

async function markAllAsRead() {
    try {
        const res = await fetch('/api/notifications/read-all', { method: 'POST' });
        if (res.ok) await fetchNotifications();
    } catch (err) {
        console.error('Failed to mark all as read:', err);
    }
}

async function deleteNotification(id) {
    try {
        const res = await fetch(`/api/notifications/${id}`, { method: 'DELETE' });
        if (res.ok) await fetchNotifications();
    } catch (err) {
        console.error('Failed to delete notification:', err);
    }
}


function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str ?? '';
    return div.innerHTML;
}


fetchNotifications(); // load immediately on page open
setInterval(fetchNotifications, POLL_INTERVAL); // then every 15s