document.addEventListener("DOMContentLoaded", async () => {
    const mapEl = document.getElementById("digitalFarmMap");
    if (!mapEl || typeof L === "undefined") return;

    const config = window.FARM_MAP_CONFIG || {};

    // Normal Road Map (OpenStreetMap)
    const normalLayer = L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        subdomains: ["a", "b", "c"],
        maxNativeZoom: 19,
        maxZoom: 22,
        attribution: "&copy; <a href=\"https://www.openstreetmap.org/copyright\">OpenStreetMap</a> contributors"
    });

    // Satellite / Aerial Imagery (Esri World Imagery)
    const satelliteLayer = L.tileLayer(
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}",
        {
            maxNativeZoom: 19,
            maxZoom: 22,
            attribution: "Tiles &copy; Esri &mdash; Source: Esri, Maxar, Earthstar Geographics, and the GIS User Community"
        }
    );

    const map = L.map(mapEl, {
        center: [20.5937, 78.9629],
        zoom: 5,
        maxZoom: 22,
        layers: [normalLayer]
    });

    L.control.layers(
        { "Normal Map": normalLayer, "Satellite View": satelliteLayer },
        {},
        { position: "topright" }
    ).addTo(map);

    const btnNormal = document.getElementById("btnNormalMap");
    const btnSatellite = document.getElementById("btnSatelliteMap");

    const syncButtons = (isSatellite) => {
        if (!btnNormal || !btnSatellite) return;
        btnNormal.className = isSatellite ? "btn btn-farm-outline" : "btn btn-farm-primary";
        btnSatellite.className = isSatellite ? "btn btn-farm-primary" : "btn btn-farm-outline";
    };

    const activateNormal = () => {
        if (map.hasLayer(satelliteLayer)) map.removeLayer(satelliteLayer);
        if (!map.hasLayer(normalLayer)) map.addLayer(normalLayer);
        syncButtons(false);
    };

    const activateSatellite = () => {
        if (map.hasLayer(normalLayer)) map.removeLayer(normalLayer);
        if (!map.hasLayer(satelliteLayer)) map.addLayer(satelliteLayer);
        syncButtons(true);
    };

    if (btnNormal && btnSatellite) {
        btnNormal.addEventListener("click", activateNormal);
        btnSatellite.addEventListener("click", activateSatellite);
    }

    map.on("baselayerchange", (event) => {
        syncButtons(event.layer === satelliteLayer);
    });

    // Load farm markers from Spring Boot API
    const markersById = new Map();
    try {
        const keywordParam = config.keyword ? `?keyword=${encodeURIComponent(config.keyword)}` : "";
        const res = await fetch(`/farm-map/api/farms${keywordParam}`);
        if (res.ok) {
            const farms = await res.json();
            const bounds = [];

            farms.forEach((f) => {
                const popupHtml = `
                    <div style="min-width: 190px;">
                        <div class="fw-bold text-success mb-1">${f.farmName}</div>
                        <div class="small mb-1"><strong>Farmer:</strong> ${f.farmerName}</div>
                        <div class="small mb-1"><strong>Location:</strong> ${f.village}, ${f.district}</div>
                        <div class="small mb-2"><strong>Area:</strong> ${f.totalLandArea} ${f.landAreaUnit}</div>
                        <a href="/farms/${f.id}" class="btn btn-sm btn-success text-white w-100">
                            View Farm Details
                        </a>
                    </div>
                `;
                const marker = L.marker([f.latitude, f.longitude]).addTo(map).bindPopup(popupHtml);
                markersById.set(String(f.id), { marker, farm: f });
                bounds.push([f.latitude, f.longitude]);
            });

            if (config.focusFarmId && markersById.has(String(config.focusFarmId))) {
                const target = markersById.get(String(config.focusFarmId));
                map.setView([target.farm.latitude, target.farm.longitude], 14);
                target.marker.openPopup();
            } else if (bounds.length === 1) {
                map.setView(bounds[0], 13);
            } else if (bounds.length > 1) {
                map.fitBounds(bounds, { padding: [40, 40], maxZoom: 14 });
            }
        }
    } catch (err) {
        console.error("Failed to load farm markers:", err);
    }

    // Side list click -> focus marker
    document.querySelectorAll(".farm-focus-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            const farmId = btn.getAttribute("data-farm-id");
            const entry = markersById.get(String(farmId));
            if (entry) {
                map.setView([entry.farm.latitude, entry.farm.longitude], 14);
                entry.marker.openPopup();
            }
        });
    });
});
