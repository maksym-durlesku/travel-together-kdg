import { csrfHeaderName, csrfToken } from "../csrf.js";

console.log("friends.js loaded");

function buildFavoriteCard(userId, fullName, email, profileUrl) {
    const card = document.createElement("div");
    card.className = "border rounded-3 p-3 mb-3 bg-white";
    card.dataset.favoriteUserId = userId;

    card.innerHTML = `
        <h3 class="h6 fw-bold mb-1">
            <a href="${profileUrl}">${fullName}</a>
        </h3>
        <p class="text-muted small mb-0">${email}</p>
    `;

    return card;
}

function removeFavoritesEmptyMessage() {
    const container = document.getElementById("favorite-friends-container");
    if (!container) return;
    const empty = container.querySelector(".text-muted");
    if (empty) empty.remove();
}

function addFavoritesEmptyMessageIfNeeded() {
    const container = document.getElementById("favorite-friends-container");
    if (!container) return;
    const cards = container.querySelectorAll(".border.rounded-3");
    if (cards.length === 0) {
        const msg = document.createElement("div");
        msg.className = "text-muted";
        msg.textContent = "No favorite friends yet.";
        container.appendChild(msg);
    }
}

document.addEventListener("click", async (event) => {

    const favoriteBtn = event.target.closest(".favorite-btn");

    if (favoriteBtn) {
        const userId = favoriteBtn.dataset.userId;
        favoriteBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/${userId}/favorite`, {
                method: "POST",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                favoriteBtn.classList.remove("favorite-btn", "btn-outline-warning");
                favoriteBtn.classList.add("unfavorite-btn", "btn-warning");
                favoriteBtn.disabled = false;

                const card = favoriteBtn.closest(".border.rounded-3");
                const nameEl = card.querySelector("h3 a");
                const emailEl = card.querySelector("p.text-muted");

                const fullName = nameEl ? nameEl.textContent.trim() : "";
                const email = emailEl ? emailEl.textContent.trim() : "";
                const profileUrl = nameEl ? nameEl.getAttribute("href") : "#";

                removeFavoritesEmptyMessage();
                const favContainer = document.getElementById("favorite-friends-container");
                if (favContainer) {
                    favContainer.appendChild(
                        buildFavoriteCard(userId, fullName, email, profileUrl)
                    );
                }

                return;
            }

            favoriteBtn.disabled = false;
            alert("Could not add favorite.");

        } catch (error) {
            console.error(error);
            favoriteBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }

    const unfavoriteBtn = event.target.closest(".unfavorite-btn");

    if (unfavoriteBtn) {
        const userId = unfavoriteBtn.dataset.userId;
        unfavoriteBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/${userId}/favorite`, {
                method: "DELETE",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                unfavoriteBtn.classList.remove("unfavorite-btn", "btn-warning");
                unfavoriteBtn.classList.add("favorite-btn", "btn-outline-warning");
                unfavoriteBtn.disabled = false;

                const favContainer = document.getElementById("favorite-friends-container");
                if (favContainer) {
                    const favCard = favContainer.querySelector(
                        `[data-favorite-user-id="${userId}"]`
                    );
                    if (favCard) favCard.remove();
                    addFavoritesEmptyMessageIfNeeded();
                }

                return;
            }

            unfavoriteBtn.disabled = false;
            alert("Could not remove favorite.");

        } catch (error) {
            console.error(error);
            unfavoriteBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }

    const removeBtn = event.target.closest(".remove-friend-btn");

    if (removeBtn) {
        if (!confirm("Are you sure you want to remove this friend?")) return;

        const userId = removeBtn.dataset.userId;
        removeBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/${userId}`, {
                method: "DELETE",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                removeBtn.closest(".border.rounded-3")?.remove();

                const favContainer = document.getElementById("favorite-friends-container");
                if (favContainer) {
                    favContainer.querySelector(
                        `[data-favorite-user-id="${userId}"]`
                    )?.remove();
                    addFavoritesEmptyMessageIfNeeded();
                }

                return;
            }

            removeBtn.disabled = false;
            alert("Could not remove friend.");

        } catch (error) {
            console.error(error);
            removeBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }

    const acceptBtn = event.target.closest(".accept-btn");

    if (acceptBtn) {
        const friendId = acceptBtn.dataset.friendId;
        acceptBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/${friendId}/accept`, {
                method: "POST",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                const card = acceptBtn.closest(".border.rounded-3");
                const nameEl = card.querySelector("h3 a");
                const emailEl = card.querySelector("p.text-muted");

                const fullName = nameEl ? nameEl.textContent.trim() : "";
                const email = emailEl ? emailEl.textContent.trim() : "";
                const profileUrl = nameEl ? nameEl.getAttribute("href") : "#";
                const userId = profileUrl.split("/").pop();

                card.remove();

                const friendsContainer = document.getElementById("friends-container");
                if (friendsContainer) {
                    const emptyMsg = friendsContainer.querySelector(".text-muted");
                    if (emptyMsg) emptyMsg.remove();

                    const newCard = document.createElement("div");
                    newCard.className = "border rounded-3 p-3 mb-3 bg-white";
                    newCard.innerHTML = `
                        <div class="d-flex flex-column gap-2">
                            <div>
                                <h3 class="h6 fw-bold mb-1">
                                    <a href="${profileUrl}">${fullName}</a>
                                </h3>
                                <p class="text-muted small mb-0">${email}</p>
                            </div>
                            <div class="d-flex gap-2 flex-wrap">
                                <button type="button"
                                    class="btn btn-outline-warning btn-sm favorite-btn"
                                    data-user-id="${userId}">
                                    Favorite
                                </button>
                                <button type="button"
                                    class="btn btn-outline-danger btn-sm remove-friend-btn"
                                    data-user-id="${userId}">
                                    Remove
                                </button>
                            </div>
                        </div>
                    `;
                    friendsContainer.appendChild(newCard);
                }

                return;
            }

            acceptBtn.disabled = false;
            alert("Could not accept request.");

        } catch (error) {
            console.error(error);
            acceptBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }
    const declineBtn = event.target.closest(".decline-btn");

    if (declineBtn) {
        const friendId = declineBtn.dataset.friendId;
        declineBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/${friendId}/decline`, {
                method: "POST",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                declineBtn.closest(".border.rounded-3")?.remove();
                return;
            }

            declineBtn.disabled = false;
            alert("Could not decline request.");

        } catch (error) {
            console.error(error);
            declineBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }

    const cancelBtn = event.target.closest(".cancel-request-btn");

    if (cancelBtn) {
        if (!confirm("Cancel this friend request?")) return;

        const userId = cancelBtn.dataset.userId;
        cancelBtn.disabled = true;

        try {
            const response = await fetch(`/api/friends/request/${userId}`, {
                method: "DELETE",
                headers: { [csrfHeaderName]: csrfToken }
            });

            if (response.ok) {
                cancelBtn.closest(".border.rounded-3")?.remove();
                return;
            }

            cancelBtn.disabled = false;
            alert("Could not cancel request.");

        } catch (error) {
            console.error(error);
            cancelBtn.disabled = false;
            alert("Network error.");
        }

        return;
    }
});