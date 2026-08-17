import { csrfHeaderName, csrfToken } from "../csrf.js";

function showToast(message, isError = false) {
    const toastEl = document.getElementById('actionToast');
    const toastBody = document.getElementById('toastMessage');

    if (!toastEl || !toastBody) return;

    toastBody.textContent = message;

    toastEl.classList.remove('bg-success', 'bg-danger');
    toastEl.classList.add(isError ? 'bg-danger' : 'bg-success');

    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

function formatDateTime(value) {
    if (!value) return 'No date';

    const date = new Date(value);

    if (Number.isNaN(date.getTime())) {
        return value;
    }

    return date.toLocaleString('en-GB', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function escapeHtml(value) {
    if (value === null || value === undefined) return '';

    return String(value)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}

async function loadPendingActivities() {
    const tableBody = document.querySelector('#pending-activities-body');
    const emptyMessage = document.querySelector('#pending-activities-empty');
    const errorMessage = document.querySelector('#pending-activities-error');

    if (!tableBody) return;

    const limit = tableBody.dataset.limit;
    const url = limit
        ? `/api/admin/activities/pending?limit=${limit}`
        : '/api/admin/activities/pending';

    emptyMessage?.classList.add('d-none');
    errorMessage?.classList.add('d-none');

    tableBody.innerHTML = `
        <tr>
            <td colspan="6" class="text-muted">Loading pending activities...</td>
        </tr>
    `;

    try {
        const response = await fetch(url, {
            headers: {
                'Accept': 'application/json'
            }
        });

        if (!response.ok) {
            tableBody.innerHTML = '';
            errorMessage?.classList.remove('d-none');
            return;
        }

        const activities = await response.json();

        if (activities.length === 0) {
            tableBody.innerHTML = '';
            emptyMessage?.classList.remove('d-none');
            return;
        }

        tableBody.innerHTML = activities.map(activity => `
            <tr id="pending-activity-${activity.id}">
                <td>
                    <div class="fw-semibold">${escapeHtml(activity.title)}</div>
                    <small class="text-muted">${escapeHtml(activity.description ?? '')}</small>
                </td>
                <td>
                    <div>${escapeHtml(activity.creatorName)}</div>
                    <small class="text-muted">${escapeHtml(activity.creatorEmail)}</small>
                </td>
                <td>${escapeHtml(activity.locationLabel ?? 'No location')}</td>
                <td>${formatDateTime(activity.startTime)}</td>
                <td>${formatDateTime(activity.endTime)}</td>
                <td>
                    <div class="d-flex gap-2">
                        <a href="/activities/${activity.id}"
                           class="btn btn-sm btn-outline-secondary">
                            View
                        </a>

                        <button type="button"
                                class="btn btn-sm btn-success verify-activity-btn"
                                data-id="${activity.id}">
                            Verify
                        </button>
                        
                        <button type="button"
                                class="btn btn-sm btn-danger delete-activity-btn"
                                data-id="${activity.id}">
                            Delete
                       </button>
                    </div>
                </td>
            </tr>
        `).join('');

        bindVerifyActivityButtons();
        bindDeleteActivityButtons();
    } catch (error) {
        console.error(error);
        tableBody.innerHTML = '';
        errorMessage?.classList.remove('d-none');
    }
}

function bindVerifyActivityButtons() {
    document.querySelectorAll('.verify-activity-btn').forEach(button => {
        button.addEventListener('click', async () => {
            const activityId = button.getAttribute('data-id');

            const response = await fetch(`/api/admin/activities/${activityId}/verify`, {
                method: 'PATCH',
                headers: {
                    [csrfHeaderName]: csrfToken
                }
            });

            if (!response.ok) {
                showToast('Could not verify activity', true);
                return;
            }

            document.querySelector(`#pending-activity-${activityId}`)?.remove();
            showToast('Activity verified');

            const remainingRows = document.querySelectorAll('#pending-activities-body tr');
            if (remainingRows.length === 0) {
                document.querySelector('#pending-activities-empty')?.classList.remove('d-none');
            }
        });
    });
}

function bindDeleteActivityButtons() {
    document.querySelectorAll('.delete-activity-btn').forEach(button => {
        button.addEventListener('click', async () => {

            const activityId = button.getAttribute('data-id');

            const response = await fetch(`/api/activities/${activityId}`, {
                method: 'DELETE',
                headers: {
                    [csrfHeaderName]: csrfToken
                }
            });

            if (!response.ok) {
                showToast('Could not delete activity', true);
                return;
            }

            document.querySelector(`#pending-activity-${activityId}`)?.remove();

            showToast('Activity deleted');

            const remainingRows =
                document.querySelectorAll('#pending-activities-body tr');

            if (remainingRows.length === 0) {
                document
                    .querySelector('#pending-activities-empty')
                    ?.classList.remove('d-none');
            }
        });
    });
}

document.querySelector('#refresh-pending-activities-btn')
    ?.addEventListener('click', loadPendingActivities);

document.querySelectorAll('.save-role-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        const userId = btn.getAttribute('data-id');
        const select = document.querySelector(`#role-${userId}`);
        const role = select.value;

        const response = await fetch(`/api/admin/users/${userId}/role`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({
                role: role
            })
        });

        if (!response.ok) {
            showToast("Error updating role", true);
        } else {
            showToast("Role updated successfully");
        }
    });
});

document.querySelectorAll('.delete-user-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        const userId = btn.getAttribute('data-id');

        const response = await fetch(`/api/admin/users/${userId}`, {
            method: 'DELETE',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.status === 204) {
            document.querySelector(`#user-${userId}`)?.remove();
            showToast("User deleted");
        } else {
            showToast("Error deleting user", true);
        }
    });
});

document.querySelectorAll('.update-report-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        const reportId = btn.getAttribute('data-id');
        const select = document.querySelector(`#status-${reportId}`);
        const status = select.value;

        const response = await fetch(`/api/admin/reports/${reportId}/status`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify({
                status: status
            })
        });

        if (!response.ok) {
            showToast("Error updating report", true);
        } else {
            showToast("Report updated");
        }
    });
});

document.querySelectorAll('.ban-user-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        const reportId = btn.getAttribute('data-id');

        const response = await fetch(`/api/admin/reports/${reportId}/ban`, {
            method: 'POST',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        });

        if (!response.ok) {
            showToast("Error banning user", true);
        } else {
            showToast("User banned");

            const reportRow = btn.closest('tr');
            const reportedUserLink = reportRow?.querySelector('td:nth-child(2) a');

            if (!reportedUserLink) return;

            const profileUrl = reportedUserLink.getAttribute('href');
            const userId = profileUrl.split('/').pop();
            const userRow = document.querySelector(`#user-${userId}`);

            if (userRow) {
                const statusCell = userRow.querySelector('td:nth-child(4)');

                statusCell.innerHTML = `
                    <span class="badge bg-danger">
                        Banned
                    </span>
                `;

                const actionsCell = userRow.querySelector('.action-group .d-flex.gap-2:last-child');

                if (actionsCell && !actionsCell.querySelector('.unban-user-btn')) {
                    actionsCell.insertAdjacentHTML(
                        'beforeend',
                        `
                        <button type="button"
                                class="btn btn-sm btn-outline-success unban-user-btn"
                                data-id="${userId}">
                            Unban
                        </button>
                        `
                    );
                }
            }
        }
    });
});

document.addEventListener('click', async (e) => {
    const btn = e.target.closest('.unban-user-btn');

    if (!btn) return;

    const userId = btn.getAttribute('data-id');

    const response = await fetch(`/api/admin/users/${userId}/unban`, {
        method: 'POST',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (!response.ok) {
        showToast("Error unbanning user", true);
    } else {
        showToast("User unbanned");

        const userRow = document.querySelector(`#user-${userId}`);

        if (userRow) {
            const statusCell = userRow.querySelector('td:nth-child(4)');

            statusCell.innerHTML = `
                <span class="badge bg-success">
                    Active
                </span>
            `;
        }

        btn.remove();
    }
});

loadPendingActivities();