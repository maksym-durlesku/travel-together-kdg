import { csrfHeaderName, csrfToken } from "../csrf.js";

console.log("friends.js loaded");

document.addEventListener("click", async (event) => {

    const favoriteBtn = event.target.closest(".favorite-btn");

    if (favoriteBtn) {

        const userId = favoriteBtn.dataset.userId;

        favoriteBtn.disabled = true;

        try {

            const response = await fetch(
                `/api/friends/${userId}/favorite`,
                {
                    method: "POST",
                    headers: {
                        [csrfHeaderName]: csrfToken
                    }
                }
            );

            if (response.ok) {
                location.reload();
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

            const response = await fetch(
                `/api/friends/${userId}/favorite`,
                {
                    method: "DELETE",
                    headers: {
                        [csrfHeaderName]: csrfToken
                    }
                }
            );

            if (response.ok) {
                location.reload();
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

        if (!confirm("Are you sure you want to remove this friend?")) {
            return;
        }

        const userId = removeBtn.dataset.userId;

        removeBtn.disabled = true;

        try {

            const response = await fetch(
                `/api/friends/${userId}`,
                {
                    method: "DELETE",
                    headers: {
                        [csrfHeaderName]: csrfToken
                    }
                }
            );

            if (response.ok) {
                location.reload();
                return;
            }

            removeBtn.disabled = false;
            alert("Could not remove friend.");

        } catch (error) {

            console.error(error);

            removeBtn.disabled = false;
            alert("Network error.");
        }
    }
});