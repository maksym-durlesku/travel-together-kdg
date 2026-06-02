import { csrfHeaderName, csrfToken } from "../csrf.js";

function formatDateTime(dateTimeString) {
    const date = new Date(dateTimeString);

    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();

    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');

    return `${day}/${month}/${year} ${hours}:${minutes}`;
}

window.initActivityMap = function () {

    const mapElement =
        document.getElementById("activityMap");

    if (
        !mapElement ||
        typeof google === "undefined"
    ) {
        return;
    }

    const lat =
        parseFloat(mapElement.dataset.lat);

    const lng =
        parseFloat(mapElement.dataset.lng);

    const label =
        mapElement.dataset.label ||
        "Activity location";

    if (
        !isFinite(lat) ||
        !isFinite(lng) ||
        (lat === 0 && lng === 0)
    ) {

        mapElement.innerHTML =
            `<p class="text-muted p-3">
                No location available.
            </p>`;

        return;
    }

    const map =
        new google.maps.Map(
            mapElement,
            {
                zoom: 15,
                center: {
                    lat,
                    lng
                }
            }
        );

    const marker =
        new google.maps.Marker({
            position: {
                lat,
                lng
            },
            map,
            title: label
        });

    const infoWindow =
        new google.maps.InfoWindow({
            content: `
                <div>
                    ${label}
                </div>
            `
        });

    marker.addListener(
        "click",
        () => {

            infoWindow.open({
                anchor: marker,
                map
            });

        }
    );
}


document.addEventListener("DOMContentLoaded", () => {

    // ── Update full activity (ADMIN / SUPER_ADMIN) ──────────────────────────
    const updateActivityForm = document.querySelector('#update-activity-form');

    if (updateActivityForm) {
        updateActivityForm.addEventListener('submit', async (event) => {
            event.preventDefault();

            const activityId = updateActivityForm.dataset.activityId;
            const status = document.querySelector('#update-activity-status');
            const isAdmin = updateActivityForm.dataset.isAdmin === 'true';
            const endpoint = isAdmin
                ? `/api/activities/${activityId}`
                : `/api/activities/${activityId}/own`;

            const title = document.querySelector('input[name="title"]')?.value ?? '';
            const description = document.querySelector('textarea[name="description"]')?.value ?? '';
            const location = document.querySelector('#location')?.value ?? '';
            const lat = parseFloat(document.querySelector('#lat')?.value);
            const lon = parseFloat(document.querySelector('#lon')?.value);
            const startTime = document.querySelector('input[name="startTime"]')?.value || null;
            const endTime = document.querySelector('input[name="endTime"]')?.value || null;
            const verified = document.querySelector('input[name="verified"]')?.checked ?? false;

            if (!location.trim() || !isFinite(lat) || !isFinite(lon)) {
                status.textContent = "Please select a valid location from suggestions.";
                alert("Please select a valid location from suggestions.");
                return;
            }

            if (startTime && endTime && new Date(endTime) <= new Date(startTime)) {
                status.textContent = "End time must be after start time.";
                alert("End time must be after start time.");
                return;
            }

            const jsonObj = {
                title,
                description,
                location: { label: location, latitude: lat, longitude: lon },
                startTime,
                endTime,
                verified
            };

            try {
                status.textContent = "Saving...";

                const response = await fetch(endpoint, {
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json",
                        [csrfHeaderName]: csrfToken
                    },
                    body: JSON.stringify(jsonObj)
                });

                if (response.ok) {
                    const updated = await response.json();
                    status.textContent = "Activity updated successfully.";

                    const titleEl = document.querySelector('.activity-title');
                    const descEl = document.querySelector('.text-muted');
                    const locationEl = document.querySelector('#activity-location');
                    const startEl = document.querySelector('#activity-start');
                    const endEl = document.querySelector('#activity-end');
                    const verifiedEl = document.querySelector('#activity-verified');

                    if (titleEl) titleEl.textContent = updated.title;
                    if (descEl) descEl.textContent = updated.description;
                    if (locationEl) locationEl.textContent = updated.locationLabel || "Unknown location";
                    if (startEl && updated.startTime) startEl.textContent = formatDateTime(updated.startTime);
                    if (endEl && updated.endTime) endEl.textContent = formatDateTime(updated.endTime);
                    if (verifiedEl) verifiedEl.textContent = updated.verified ? "Yes" : "No";
                } else if (response.status === 400) {
                    status.textContent = "Validation failed.";
                    alert("Validation failed.");
                } else if (response.status === 403) {
                    status.textContent = "Forbidden.";
                    alert("Forbidden.");
                } else if (response.status === 404) {
                    status.textContent = "Activity not found.";
                    alert("Activity not found.");
                } else {
                    const errorText = await response.text();
                    console.error(errorText);
                    status.textContent = "Unexpected error.";
                    alert("Unexpected error.");
                }
            } catch (error) {
                console.error(error);
                status.textContent = "Network error.";
                alert("Network error.");
            }
        });
    }

    // ── Update verification only (MODERATOR / ADMIN / SUPER_ADMIN) ──────────
    const verifyBtn = document.querySelector('#verify-btn');

    if (verifyBtn) {
        verifyBtn.addEventListener('click', async () => {
            const activityId = verifyBtn.dataset.id;
            const verified = document.querySelector('input[name="verified"]').checked;
            const status = document.querySelector('#update-activity-status');

            try {
                status.textContent = "Updating verification...";

                const response = await fetch(`/api/activities/${activityId}/verify`, {
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                        [csrfHeaderName]: csrfToken
                    },
                    body: JSON.stringify({ verified })
                });

                if (response.ok) {
                    status.textContent = "Verification updated.";
                } else if (response.status === 403) {
                    status.textContent = "Forbidden.";
                    alert("Forbidden.");
                } else {
                    const errorText = await response.text();
                    console.error(errorText);
                    status.textContent = "Failed to update verification.";
                    alert("Failed to update verification.");
                }
            } catch (error) {
                console.error(error);
                status.textContent = "Network error.";
                alert("Network error.");
            }
        });
    }
});