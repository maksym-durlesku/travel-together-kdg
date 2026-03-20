import { csrfHeaderName, csrfToken } from "./csrf.js";

/* ---------------- UTIL ---------------- */

function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

/* ---------------- RENDER ---------------- */

function renderGroups(groups) {
    const container = document.getElementById("travel-groups-container");
    const noGroupsMsg = document.getElementById("no-groups-message");

    if (!container) return;

    if (!groups || groups.length === 0) {
        container.innerHTML = "";
        noGroupsMsg?.classList.remove("d-none");
        return;
    }

    noGroupsMsg?.classList.add("d-none");

    container.innerHTML = groups.map(group => `
        <div class="col-md-6 col-xl-4" id="travel-group-${escapeHtml(String(group.id))}">
            <div class="card travel-group-card h-100 border-0 shadow-sm">
                <div class="card-body p-4">
                    <div class="d-flex justify-content-between align-items-start mb-3">
                        <h5 class="card-title fw-bold mb-0">Travel Group</h5>
                        <span class="badge rounded-pill text-bg-primary">
                            ${escapeHtml(group.transportType?.replace(/_/g, " "))}
                        </span>
                    </div>

                    <p class="card-text text-muted mb-4">
                        Group for shared sustainable travel.
                    </p>

                    <div class="travel-group-meta small">
                        <div class="mb-2">
                            <span class="fw-semibold">Created:</span>
                            <span>${escapeHtml(new Date(group.createdAt).toLocaleString())}</span>
                        </div>

                        ${group.activityTitle ? `
                        <div class="mb-2">
                            <span class="fw-semibold">Activity:</span>
                            <span>${escapeHtml(group.activityTitle)}</span>
                        </div>` : ""}
                    </div>
                </div>

                <div class="card-footer bg-white border-0 pt-0 pb-4 px-4 d-flex gap-2">
                    <a class="btn btn-outline-primary w-100" href="/travel-groups/${group.id}">
                        View
                    </a>

                    <button type="button"
                            class="btn btn-outline-danger w-100 delete-travel-group-btn"
                            data-travel-group-id="${group.id}">
                        Delete
                    </button>
                </div>
            </div>
        </div>
    `).join("");
}

/* ---------------- FETCH ---------------- */

async function loadGroups(transportType = "") {
    const url = transportType
        ? `/api/travel-groups?transportType=${encodeURIComponent(transportType)}`
        : `/api/travel-groups`;

    const res = await fetch(url);

    if (res.status === 204) return [];
    if (!res.ok) throw new Error(`Failed to load groups (${res.status})`);

    return res.json();
}

/* ---------------- INIT ---------------- */

async function init() {
    const container = document.getElementById("travel-groups-container");
    const select = document.getElementById("transportType");

    /* --- Restore filter --- */
    const saved = sessionStorage.getItem("transportFilter") ?? "";
    if (select) select.value = saved;

    /* --- Initial load --- */
    const groups = await loadGroups(saved);
    renderGroups(groups);

    /* --- Filter change --- */
    select?.addEventListener("change", async (e) => {
        const value = e.target.value;
        sessionStorage.setItem("transportFilter", value);

        const filtered = await loadGroups(value);
        renderGroups(filtered);
    });

    /* --- DELETE (delegated, FIXED WITH CSRF) --- */
    container?.addEventListener("click", async (e) => {
        const btn = e.target.closest(".delete-travel-group-btn");
        if (!btn) return;

        const id = btn.dataset.travelGroupId;
        if (!confirm("Delete this travel group?")) return;

        try {
            const res = await fetch(`/api/travel-groups/${id}`, {
                method: "DELETE",
                headers: {
                    [csrfHeaderName]: csrfToken
                }
            });

            if (res.ok) {
                document.getElementById(`travel-group-${id}`)?.remove();

                // show empty message if no cards left
                if (container.children.length === 0) {
                    document.getElementById("no-groups-message")?.classList.remove("d-none");
                }
            } else {
                alert(`Delete failed (${res.status})`);
            }
        } catch (err) {
            console.error(err);
            alert("Network error while deleting.");
        }
    });
}

document.addEventListener("DOMContentLoaded", init);