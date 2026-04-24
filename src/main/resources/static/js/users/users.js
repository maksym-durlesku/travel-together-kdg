import { csrfHeaderName, csrfToken } from "../csrf.js";

const form = document.querySelector('#search-form');
const input = document.querySelector('#search-input');
const container = document.querySelector('#users-container');

form?.addEventListener('submit', async (e) => {
    e.preventDefault();

    const query = input.value;

    const response = await fetch(`/api/users?query=${encodeURIComponent(query)}`);

    if (response.ok) {
        const users = await response.json();

        container.innerHTML = users.map(u => `
            <div class="col-md-6">
                <div class="card user-card p-3 d-flex flex-row justify-content-between align-items-center">
                    <div>
                        <div class="fw-bold">${u.fullName}</div>
                        <div class="text-muted small">${u.email}</div>
                    </div>
                    <div>
                        <a class="btn btn-outline-primary btn-sm me-2" href="/profile/${u.id}">
                            Profile
                        </a>
                        ${renderButton(u)}
                    </div>
                </div>
            </div>
        `).join('');
    }
});

function renderButton(user) {
    if (user.status === 'NONE') {
        return `<button class="btn btn-success btn-sm add-friend-btn" data-id="${user.id}">Add Friend</button>`;
    }
    if (user.status === 'OUTGOING') {
        return `<button class="btn btn-secondary btn-sm" disabled>Request Sent</button>`;
    }
    if (user.status === 'INCOMING') {
        return `<a href="/profile/${user.id}" class="btn btn-warning btn-sm">Respond</a>`;
    }
    if (user.status === 'FRIENDS') {
        return `<button class="btn btn-outline-success btn-sm" disabled>Friends</button>`;
    }
}

document.addEventListener('click', async (e) => {
    const btn = e.target.closest('.add-friend-btn');
    if (!btn) return;

    const userId = btn.getAttribute('data-id');

    const response = await fetch(`/api/friends/request/${userId}`, {
        method: 'POST',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (response.ok) {
        btn.classList.remove('btn-success');
        btn.classList.add('btn-secondary');
        btn.textContent = 'Request Sent';
        btn.disabled = true;
    }
});