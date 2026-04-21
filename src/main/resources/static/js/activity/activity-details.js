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

const updateActivityForm = document.querySelector('#update-activity-form');

if (updateActivityForm) {
    updateActivityForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const activityId = updateActivityForm.dataset.activityId;
        const status = document.querySelector('#update-activity-status');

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
            location: {
                label: location,
                latitude: lat,
                longitude: lon
            },
            startTime,
            endTime,
            verified
        };

        try {
            status.textContent = "Saving...";

            const response = await fetch(`/api/activities/${activityId}`, {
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

                const titleElement = document.querySelector('#activity-title');
                const descriptionElement = document.querySelector('#activity-description');
                const startElement = document.querySelector('#activity-start');
                const endElement = document.querySelector('#activity-end');
                const verifiedElement = document.querySelector('#activity-verified');
                const locationElement = document.querySelector('#activity-location');

                if (titleElement) titleElement.textContent = updated.title;
                if (descriptionElement) descriptionElement.textContent = updated.description;
                if (locationElement) {
                    locationElement.textContent = updated.locationLabel || "Unknown location";
                }

                if (startElement && updated.startTime) {
                    startElement.textContent = formatDateTime(updated.startTime);
                }

                if (endElement && updated.endTime) {
                    endElement.textContent = formatDateTime(updated.endTime);
                }

                if (verifiedElement) {
                    verifiedElement.textContent = updated.verified;
                }
            } else if (response.status === 400) {
                status.textContent = "Validation failed.";
                alert("Validation failed.");
            } else if (response.status === 403) {
                status.textContent = "Forbidden. CSRF token missing or invalid.";
                alert("Forbidden. CSRF token missing or invalid.");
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

function createArrowIcon() {
    return L.divIcon({
        className: "",
        html: `
            <svg xmlns="http://www.w3.org/2000/svg" width="32" height="42" viewBox="0 0 32 42">
                <path d="M16 0 C7.163 0 0 7.163 0 16 C0 28 16 42 16 42 C16 42 32 28 32 16 C32 7.163 24.837 0 16 0 Z"
                      fill="#0d6efd" stroke="white" stroke-width="2"/>
                <circle cx="16" cy="16" r="6" fill="white"/>
            </svg>`,
        iconSize: [32, 42],
        iconAnchor: [16, 42],
        popupAnchor: [0, -42]
    });
}

function initActivityMap() {
    const mapElement = document.getElementById("activityMap");
    if (!mapElement || typeof L === "undefined") return;

    const lat = parseFloat(mapElement.dataset.lat);
    const lng = parseFloat(mapElement.dataset.lng);
    const label = mapElement.dataset.label || "Activity location";

    // No coordinates stored yet
    if (!isFinite(lat) || !isFinite(lng) || (lat === 0 && lng === 0)) {
        mapElement.innerHTML = `<p class="text-muted p-3">No location available.</p>`;
        return;
    }

    const map = L.map(mapElement).setView([lat, lng], 15);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    const marker = L.marker([lat, lng], { icon: createArrowIcon() }).addTo(map);
    //marker.bindPopup(`<strong>${label}</strong>`).openPopup();
}

document.addEventListener("DOMContentLoaded", initActivityMap);