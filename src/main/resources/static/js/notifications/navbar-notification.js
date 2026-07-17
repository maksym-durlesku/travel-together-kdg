document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.querySelector('[data-bs-toggle="dropdown"]');
    if (toggle) {
        toggle.addEventListener('click', () => {
            const badge = document.getElementById('notif-badge');
            if (badge) {
                badge.style.display = badge.textContent && badge.textContent !== '0' ? 'inline' : 'none';
            }
        });
    }
});