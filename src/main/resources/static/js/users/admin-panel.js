import { csrfHeaderName, csrfToken } from "../csrf.js";

function showToast(message, isError = false) {
    const toastEl = document.getElementById('actionToast');
    const toastBody = document.getElementById('toastMessage');

    toastBody.textContent = message;

    toastEl.classList.remove('bg-success', 'bg-danger');
    toastEl.classList.add(isError ? 'bg-danger' : 'bg-success');

    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

document.querySelectorAll('.save-role-btn').forEach(btn => {
    btn.addEventListener('click', async () => {

        const userId = btn.getAttribute('data-id');
        const select = document.querySelector(`#role-${userId}`);
        const role = select.value;

        const response = await fetch(`/api/admin/users/${userId}/role`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'text/plain',
                [csrfHeaderName]: csrfToken
            },
            body: role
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

            document.querySelector(`#user-${userId}`).remove();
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
                'Content-Type': 'text/plain',
                [csrfHeaderName]: csrfToken
            },
            body: status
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

            const reportedUserLink =
                reportRow.querySelector('td:nth-child(2) a');

            const profileUrl =
                reportedUserLink.getAttribute('href');

            const userId =
                profileUrl.split('/').pop();

            const userRow =
                document.querySelector(`#user-${userId}`);

            if (userRow) {

                const statusCell =
                    userRow.querySelector('td:nth-child(4)');

                statusCell.innerHTML = `
                    <span class="badge bg-danger">
                        Banned
                    </span>
                `;

                const actionsCell =
                    userRow.querySelector('.action-group .d-flex.gap-2:last-child');

                if (!actionsCell.querySelector('.unban-user-btn')) {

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

        const userRow =
            document.querySelector(`#user-${userId}`);

        if (userRow) {

            const statusCell =
                userRow.querySelector('td:nth-child(4)');

            statusCell.innerHTML = `
                <span class="badge bg-success">
                    Active
                </span>
            `;
        }

        btn.remove();
    }
});