function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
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

    return activities.filter(
        activity =>
            typeof activity.latitude === "number" &&
            typeof activity.longitude === "number" &&
            (
                activity.latitude !== 0 ||
                activity.longitude !== 0
            )
    );
}

window.initHomeMap = async function () {

    const mapElement =
        document.getElementById("homeMap");

    if (!mapElement) {
        return;
    }

    const map =
        new google.maps.Map(
            mapElement,
            {
                zoom: 7,
                center: {
                    lat: 51.2194,
                    lng: 4.4025
                }
            }
        );

    let activeInfoWindow = null;

    try {

        const activities =
            await loadActivities();

        const activityList =
            document.getElementById(
                "activityList"
            );

        const bounds =
            new google.maps.LatLngBounds();

        activities.forEach(
            activity => {

                const lat =
                    activity.latitude;

                const lng =
                    activity.longitude;

                const date =
                    new Date(
                        activity.startTime
                    );

                const startTime =
                    !activity.startTime
                        ? "Unknown time"
                        : Number.isNaN(
                            date.getTime()
                        )
                            ? activity.startTime
                            : date.toLocaleString();

                const locationText =
                    activity.locationLabel &&
                    activity.locationLabel.trim()
                        ? activity.locationLabel
                        : "Unknown location";

                const verifiedBadge =
                    activity.verified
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

                const marker =
                    new google.maps.Marker({
                        position: {
                            lat,
                            lng
                        },
                        map,
                        title: activity.title
                    });

                const infoWindow =
                    new google.maps.InfoWindow({
                        content: `
                            <div style="min-width:170px">

                                <strong>
                                    ${escapeHtml(
                            activity.title ||
                            "Activity"
                        )}
                                    ${verifiedBadge}
                                </strong>

                                <br>

                                <span>
                                    ${escapeHtml(
                            locationText
                        )}
                                </span>

                                <br>

                                <small>
                                    ${escapeHtml(
                            startTime
                        )}
                                </small>

                                <br>

                                <a href="/activities/${encodeURIComponent(activity.id)}">
                                    View activity
                                </a>

                            </div>
                        `
                    });

                marker.addListener(
                    "click",
                    () => {

                        if (activeInfoWindow) {
                            activeInfoWindow.close();
                        }

                        infoWindow.open({
                            anchor: marker,
                            map
                        });

                        activeInfoWindow =
                            infoWindow;
                    }
                );

                const card =
                    document.createElement(
                        "div"
                    );

                card.className =
                    "activity-card";

                card.innerHTML = `
                    <div class="activity-card-title">
                        ${escapeHtml(
                    activity.title ||
                    "Activity"
                )}
                    </div>

                    <div class="activity-card-location">
                        ${escapeHtml(
                    locationText
                )}
                    </div>

                    <div class="activity-card-time">
                        ${escapeHtml(
                    startTime
                )}
                    </div>
                `;

                card.addEventListener(
                    "click",
                    () => {

                        map.panTo({
                            lat,
                            lng
                        });

                        map.setZoom(14);

                        if (activeInfoWindow) {
                            activeInfoWindow.close();
                        }

                        infoWindow.open({
                            anchor: marker,
                            map
                        });

                        activeInfoWindow =
                            infoWindow;
                    }
                );

                activityList
                    ?.appendChild(card);

                bounds.extend({
                    lat,
                    lng
                });

            }
        );

        if (
            activities.length > 0
        ) {

            map.fitBounds(
                bounds
            );

        }

    } catch (error) {

        console.error(
            "Failed to render activities on map:",
            error
        );

    }
};