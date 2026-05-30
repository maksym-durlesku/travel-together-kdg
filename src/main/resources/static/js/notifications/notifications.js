async function deleteAllNotifications() {

    const csrfHeader = document.querySelector('meta[name="_csrf_header_name"]')?.content;
    const csrfToken = document.querySelector('meta[name="_csrf_token"]')?.content;

    const res = await fetch('/api/notifications/delete-all', {
        method: 'DELETE',
        headers: { [csrfHeader]: csrfToken }
    });

    if (res.ok) {
        document.getElementById('notificationList').innerHTML = `
        <div class="list-group-item text-center text-muted py-5">
            No notifications yet.
        </div>`;
        document.getElementById('notif-count').textContent = '0 notifications';
    }
}

