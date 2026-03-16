const input = document.getElementById("location") || document.getElementById("departureLocation");
const suggestions = document.getElementById("locationSuggestions");
const latInput = document.getElementById("lat");
const lonInput = document.getElementById("lon");

if (input && suggestions && latInput && lonInput) {
    const placeIdInput = document.getElementById(input.id === "location" ? "placeId" : "departurePlaceId");
    let timer;

    input.addEventListener("input", () => {
        latInput.value = "";
        lonInput.value = "";
        if (placeIdInput) {
            placeIdInput.value = "";
        }

        const query = input.value.trim();
        suggestions.textContent = "";
        clearTimeout(timer);

        if (query.length < 3) {
            return;
        }

        timer = setTimeout(async () => {
            try {
                const res = await fetch(
                    `https://photon.komoot.io/api/?q=${encodeURIComponent(query)}&limit=5&bbox=-10,35,40,72`
                );

                const data = await res.json();
                const fragment = document.createDocumentFragment();

                suggestions.style.width = `${input.offsetWidth}px`;

                for (const feature of data.features || []) {
                    const props = feature.properties || {};
                    const line1 = [props.street || props.name || "", props.housenumber || ""]
                        .filter(Boolean)
                        .join(" ")
                        .trim();

                    const line2 = [
                        props.postcode || "",
                        props.city || props.town || props.county || props.country || ""
                    ]
                        .filter(Boolean)
                        .join(", ")
                        .trim();

                    const text = [line1, line2].filter(Boolean).join(", ");

                    const placeId = props.osm_type && props.osm_id
                        ? `${props.osm_type}:${props.osm_id}`
                        : (props.osm_id ? `osm:${props.osm_id}` : null);

                    const [lon, lat] = feature.geometry?.coordinates || [];

                    if (!text || !placeId || lat == null || lon == null) {
                        continue;
                    }

                    const button = document.createElement("button");
                    button.className = "list-group-item list-group-item-action";
                    button.type = "button";
                    button.textContent = text;

                    button.onclick = () => {
                        input.value = text;
                        latInput.value = lat;
                        lonInput.value = lon;
                        if (placeIdInput) {
                            placeIdInput.value = placeId;
                        }
                        suggestions.textContent = "";
                    };

                    fragment.appendChild(button);
                }

                suggestions.textContent = "";
                suggestions.appendChild(fragment);
            } catch (error) {
                console.error("Location search failed:", error);
            }
        }, 250);
    });
}