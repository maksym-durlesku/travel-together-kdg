import { csrfHeaderName, csrfToken } from "../csrf.js";

const activitiesContainer = document.getElementById('activities-container');
const activitiesCount = document.getElementById('activities-count');
const emptyActivities = document.getElementById('empty-activities');
const filterForm = document.getElementById('activity-filter-form');

function attachDeleteListeners() {
    const deleteButtons = document.querySelectorAll('.delete-activity-button');

    deleteButtons.forEach(button => {
        const activityId = button.getAttribute('data-activity-id');

        button.addEventListener('click', async (event) => {
            event.preventDefault();

            const confirmed = confirm('Are you sure you want to delete this activity?');

            if (!confirmed) {
                return;
            }

            try {
                const response = await fetch(`/api/activities/${activityId}`, {
                    method: 'DELETE',
                    headers: {
                        'Accept': 'application/json',
                        [csrfHeaderName]: csrfToken
                    }
                });

                if (response.status === 204) {
                    document.querySelector(`#activity-${activityId}`)?.remove();

                    const remainingActivities =
                        document.querySelectorAll('[id^="activity-"]').length;

                    activitiesCount.textContent = remainingActivities;

                    if (remainingActivities === 0) {
                        activitiesContainer.innerHTML = '';

                        emptyActivities.classList.remove('d-none');
                    }

                } else if (response.status === 403) {
                    alert('Forbidden. CSRF token missing or invalid.');
                } else if (response.status === 404) {
                    alert('Activity not found.');
                } else {
                    alert('Error deleting activity.');
                }

            } catch (error) {
                console.error(error);
                alert('Network error.');
            }
        });
    });
}

function renderActivities(activities) {

    activitiesContainer.innerHTML = '';

    if (!activities || activities.length === 0) {

        emptyActivities.classList.remove('d-none');

        activitiesCount.textContent = '0';

        return;
    }

    emptyActivities.classList.add('d-none');

    activitiesCount.textContent = activities.length;

    activities.forEach(activity => {

        const verifiedClass =
            activity.verified
                ? 'text-bg-success'
                : 'text-bg-secondary';

        const verifiedText =
            activity.verified
                ? 'Verified'
                : 'Not verified';

        const startDate =
            new Date(activity.startTime)
                .toLocaleString('en-GB');

        const endDate =
            new Date(activity.endTime)
                .toLocaleString('en-GB');

        activitiesContainer.innerHTML += `
            <div class="col-md-6 col-xl-4"
                 id="activity-${activity.id}">

                <div class="card activity-card h-100 border-0 shadow-sm">

                    <div class="card-body p-4">

                        <div class="d-flex justify-content-between align-items-start mb-3">

                            <h5 class="card-title fw-bold mb-0">
                                ${activity.title}
                            </h5>

                            <span class="badge rounded-pill ${verifiedClass}">
                                ${verifiedText}
                            </span>

                        </div>

                        <p class="card-text text-muted mb-4">
                            ${activity.description}
                        </p>

                        <div class="activity-meta small">

                            <div class="mb-2">
                                <span class="fw-semibold">Location:</span>
                                <span>${activity.locationLabel ?? ''}</span>
                            </div>

                            <div class="mb-2">
                                <span class="fw-semibold">Start:</span>
                                <span>${startDate}</span>
                            </div>

                            <div class="mb-2">
                                <span class="fw-semibold">End:</span>
                                <span>${endDate}</span>
                            </div>

                        </div>

                    </div>

                    <div class="card-footer bg-white border-0 pt-0 pb-4 px-4 d-flex gap-2">

                        <a class="btn btn-outline-primary w-100"
                           href="/activities/${activity.id}">
                            View
                        </a>

                        <button type="button"
                                class="btn btn-outline-danger w-100 delete-activity-button"
                                data-activity-id="${activity.id}">
                            Delete
                        </button>

                    </div>

                </div>

            </div>
        `;
    });

    attachDeleteListeners();
}

filterForm.addEventListener('submit', async (event) => {

    event.preventDefault();

    const formData = new FormData(filterForm);

    const params = new URLSearchParams();

    params.append(
        'search',
        formData.get('search') || ''
    );

    params.append(
        'verification',
        formData.get('verification') || 'ALL'
    );

    params.append(
        'time',
        formData.get('time') || 'ALL'
    );

    params.append(
        'mine',
        formData.get('mine') === 'true'
    );

    try {

        const response = await fetch(
            `/api/activities/filter?${params.toString()}`
        );

        if (!response.ok) {
            alert('Error filtering activities.');
            return;
        }

        const activities = await response.json();

        renderActivities(activities);

        history.pushState(
            {},
            '',
            `/activities?${params.toString()}`
        );

    } catch (error) {

        console.error(error);

        alert('Network error.');
    }
});

attachDeleteListeners();