const NOTIFICATIONS_API = '/api/notifications';

async function loadNotifications() {
    try {
        const response = await fetch(NOTIFICATIONS_API);
        if (!response.ok) throw new Error('Failed to fetch notifications');

        const notifications = await response.json();

        renderNotifications(notifications);
        updateNotificationCount(notifications.length);

    } catch (error) {
        console.error('Error loading notifications:', error);
    }
}

function renderNotifications(notifications) {
    const container = document.getElementById('notificationList');
    if (!container) return;

    container.innerHTML = '';

    notifications.forEach(n => {
        const item = document.createElement('div');

        item.className =
            'list-group-item notification-item d-flex justify-content-between align-items-center' +
            (n.read ? '' : ' unread');

        item.onclick = () => {
            window.location.href = `/notifications/go/${n.id}`;
        };

        item.innerHTML = `
            <div>
                <div class="fw-semibold notification-text">
                    ${escapeHtml(n.content)}
                </div>
                <div class="text-muted small">
                    ${formatDate(n.receivedAt)}
                </div>
            </div>

            <div class="d-flex gap-2">
                ${!n.read ? `
                    <a href="/notifications/read/${n.id}"
                       class="btn btn-sm btn-light border"
                       onclick="event.stopPropagation();">
                        Read
                    </a>
                ` : ''}

                <a href="/notifications/delete/${n.id}"
                   class="btn btn-sm btn-outline-danger"
                   onclick="event.stopPropagation();">
                    Delete
                </a>
            </div>
        `;

        container.appendChild(item);
    });
}

function updateNotificationCount(count) {
    const counter = document.querySelector('.card-header .text-muted.small');
    if (counter) {
        counter.innerText = `${count} notifications`;
    }
}

function formatDate(dateString) {
    const date = new Date(dateString);

    return date.toLocaleString('en-GB', {
        day: '2-digit',
        month: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Prevent XSS injection from notification content
function escapeHtml(text) {
    if (!text) return '';

    return text
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

// Initial load
loadNotifications();

// Poll every 5 seconds (simple “live updates”)
setInterval(loadNotifications, 5000);