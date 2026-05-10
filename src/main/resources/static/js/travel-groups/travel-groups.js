import { csrfHeaderName, csrfToken } from "../csrf.js";

function attachDeleteListeners() {

    const deleteButtons =
        document.querySelectorAll('.delete-group-button');

    deleteButtons.forEach(button => {

        const groupId =
            button.getAttribute('data-group-id');

        button.addEventListener('click', async (event) => {

            event.preventDefault();

            const confirmed = confirm(
                'Are you sure you want to delete this travel group?'
            );

            if (!confirmed) {
                return;
            }

            try {

                const response = await fetch(
                    `/api/travel-groups/${groupId}`,
                    {
                        method: 'DELETE',
                        headers: {
                            'Accept': 'application/json',
                            [csrfHeaderName]: csrfToken
                        }
                    }
                );

                if (response.status === 204) {

                    document.querySelector(
                        `#travel-group-${groupId}`
                    )?.remove();

                    updateGroupsCount();

                    checkEmptyState();

                } else if (response.status === 403) {

                    alert(
                        'You are not allowed to delete this travel group.'
                    );

                } else {

                    alert('Error deleting travel group.');

                }

            } catch (error) {

                console.error(error);

                alert('Network error.');

            }
        });
    });
}

function updateGroupsCount() {

    const countElement =
        document.querySelector('#groups-count');

    if (countElement) {

        countElement.textContent =
            document.querySelectorAll('[id^="travel-group-"]').length;
    }
}

function checkEmptyState() {

    const remainingGroups =
        document.querySelectorAll('[id^="travel-group-"]').length;

    const emptyState =
        document.querySelector('#empty-groups');

    const groupsContainer =
        document.querySelector('#groups-container');

    if (remainingGroups === 0 && !emptyState) {

        groupsContainer.insertAdjacentHTML(
            'afterend',
            `
            <div id="empty-groups"
                 class="col-12 text-center text-muted">
                No travel groups found.
            </div>
            `
        );

    } else if (remainingGroups > 0) {

        emptyState?.remove();
    }
}

attachDeleteListeners();

const filterForm =
    document.querySelector('#travel-group-filter-form');

filterForm?.addEventListener('submit', async (event) => {

    event.preventDefault();

    const params = new URLSearchParams({
        search: document.querySelector('#search').value,
        transportType: document.querySelector('#transportType').value,
        mine: document.querySelector('#mine').checked,
        joined: document.querySelector('#joined').checked
    });

    try {

        const response = await fetch(
            `/api/travel-groups/filter?${params.toString()}`
        );

        if (!response.ok) {
            throw new Error('Failed to fetch groups');
        }

        const groups = await response.json();

        const groupsContainer =
            document.querySelector('#groups-container');

        const countElement =
            document.querySelector('#groups-count');

        const emptyGroups =
            document.querySelector('#empty-groups');

        groupsContainer.innerHTML = '';

        countElement.textContent = groups.length;

        if (groups.length === 0) {

            if (!emptyGroups) {

                groupsContainer.insertAdjacentHTML(
                    'afterend',
                    `
                    <div id="empty-groups"
                         class="col-12 text-center text-muted">
                        No travel groups found.
                    </div>
                    `
                );
            }

            return;
        }

        emptyGroups?.remove();

        groups.forEach(group => {

            groupsContainer.insertAdjacentHTML(
                'beforeend',
                `
                <div class="col-md-6 col-xl-4"
                     id="travel-group-${group.id}">

                    <div class="card h-100 border-0 shadow-sm travel-group-card">

                        <div class="card-body p-4">

                            <div class="d-flex justify-content-between align-items-start mb-3">

                                <h5 class="fw-bold mb-0">
                                    Travel Group
                                </h5>

                                <span class="badge rounded-pill text-bg-primary">
                                    ${group.transportType.replaceAll('_', ' ')}
                                </span>

                            </div>

                            <p class="text-muted mb-3">
                                Group for shared sustainable travel.
                            </p>

                            <div class="travel-group-meta small">

                                <div class="mb-2">

                                    <span class="fw-semibold">
                                        Created:
                                    </span>

                                    <span>
                                        ${new Date(group.createdAt)
                    .toLocaleString()}
                                    </span>

                                </div>

                                ${
                    group.activityTitle
                        ? `
                                        <div class="mb-2">

                                            <span class="fw-semibold">
                                                Activity:
                                            </span>

                                            <span>
                                                ${group.activityTitle}
                                            </span>

                                        </div>
                                        `
                        : ''
                }

                                ${
                    group.locationLabel
                        ? `
                                        <div class="mb-2">

                                            <span class="fw-semibold">
                                                Location:
                                            </span>

                                            <span>
                                                ${group.locationLabel}
                                            </span>

                                        </div>
                                        `
                        : ''
                }

                                ${
                    group.activityStartTime
                        ? `
                                        <div class="mb-2">

                                            <span class="fw-semibold">
                                                Activity starts:
                                            </span>

                                            <span>
                                                ${new Date(group.activityStartTime)
                            .toLocaleString()}
                                            </span>

                                        </div>
                                        `
                        : ''
                }

                            </div>

                        </div>

                        <div class="card-footer bg-white border-0 px-4 pb-4 d-flex gap-2">

                            <a class="btn btn-outline-primary w-100"
                               href="/travel-groups/${group.id}">
                                View
                            </a>

                            <button class="btn btn-outline-danger w-100 delete-group-button"
                                    data-group-id="${group.id}">
                                Delete
                            </button>

                        </div>

                    </div>

                </div>
                `
            );
        });

        attachDeleteListeners();

    } catch (error) {

        console.error(error);

        alert('Error filtering travel groups.');

    }
});