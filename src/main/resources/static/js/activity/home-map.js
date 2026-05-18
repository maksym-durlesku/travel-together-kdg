function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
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

async function loadActivities() {
    const response = await fetch("/api/activities");

    if (response.status === 204) {
        return [];
    }

    if (!response.ok) {
        throw new Error(`Failed to load activities (${response.status})`);
    }

    const activities = await response.json();

    return activities.filter(activity =>
        typeof activity.latitude === "number" &&
        typeof activity.longitude === "number" &&
        (activity.latitude !== 0 || activity.longitude !== 0)
    );
}

async function initHomeMap() {

    const mapElement = document.getElementById("homeMap");

    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const map = L.map(mapElement).setView([51.2194, 4.4025], 12);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    try {

        const activities = await loadActivities();

        const markerBounds = [];

        const activityList = document.getElementById("activityList");

        const arrowIcon = createArrowIcon();

        activities.forEach(activity => {

            const lat = activity.latitude;
            const lng = activity.longitude;

            const marker = L.marker([lat, lng], {
                icon: arrowIcon
            }).addTo(map);

            const date = new Date(activity.startTime);

            const startTime = !activity.startTime
                ? "Unknown time"
                : Number.isNaN(date.getTime())
                    ? activity.startTime
                    : date.toLocaleString();

            const locationText = activity.locationLabel && activity.locationLabel.trim()
                ? activity.locationLabel
                : "Unknown location";

            const verifiedBadge = activity.verified
                ? `
                    <span style="
                        display:inline-block;
                        background:#198754;
                        color:white;
                        font-size:11px;
                        padding:2px 6px;
                        border-radius:6px;
                        margin-left:6px;
                    ">
                        Verified
                    </span>
                  `
                : "";

            marker.bindPopup(`
                <div style="min-width:170px">

                    <strong>
                        ${escapeHtml(activity.title || "Activity")}
                        ${verifiedBadge}
                    </strong>

                    <br>

                    <span>
                        ${escapeHtml(locationText)}
                    </span>

                    <br>

                    <small>
                        ${escapeHtml(startTime)}
                    </small>

                    <br>

                    <a href="/activities/${encodeURIComponent(activity.id)}">
                        View activity
                    </a>

                </div>
            `);

            const card = document.createElement("div");

            card.className = "activity-card";

            card.innerHTML = `
                <div class="activity-card-title">
                    ${escapeHtml(activity.title || "Activity")}
                </div>

                <div class="activity-card-location">
                    ${escapeHtml(locationText)}
                </div>

                <div class="activity-card-time">
                    ${escapeHtml(startTime)}
                </div>
            `;

            card.addEventListener("click", () => {

                map.flyTo([lat, lng], 14, {
                    duration: 1.2
                });

                marker.openPopup();
            });

            activityList.appendChild(card);

            markerBounds.push([lat, lng]);
        });

        if (markerBounds.length > 0) {

            map.fitBounds(markerBounds, {
                padding: [30, 30],
                maxZoom: 15
            });
        }

    } catch (error) {

        console.error("Failed to render activities on map:", error);
    }
}

document.addEventListener("DOMContentLoaded", initHomeMap);