import { csrfHeaderName, csrfToken } from "../csrf.js";

function deleteAllNotifications() {
    fetch('/api/notifications/delete-all', {
        method: 'DELETE',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to delete all notifications');
            }

            const list = document.getElementById('notificationList');
            list.innerHTML = '';

            const count = document.getElementById('notif-count');
            count.textContent = '0 notifications';
        })
        .catch(error => {
            console.error('Error deleting all notifications:', error);
        });
}

document.getElementById('delete-all-btn').addEventListener('click', deleteAllNotifications);