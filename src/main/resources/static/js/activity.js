document.addEventListener("DOMContentLoaded", () => {
    // 1. Delete confirmation modal on activity-list.html
    const deleteModal = document.getElementById("deleteActivityModal");
    if (deleteModal) {
        deleteModal.addEventListener("show.bs.modal", (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const activityId = trigger.getAttribute("data-activity-id");
            const activityName = trigger.getAttribute("data-activity-name");
            const nameEl = document.getElementById("deleteActivityName");
            const formEl = document.getElementById("deleteActivityForm");
            if (nameEl) {
                nameEl.textContent = `${activityName} (#${activityId})`;
            }
            if (formEl) {
                formEl.setAttribute("action", `/activities/delete/${activityId}`);
            }
        });
    }

    // 2. Dependent dropdowns on activity-form.html (Farmer -> Farm -> Crop)
    const farmerSelect = document.getElementById("farmerId");
    const farmSelect = document.getElementById("farmId");
    const cropSelect = document.getElementById("cropId");

    const resetSelect = (selectEl, placeholderText) => {
        if (!selectEl) return;
        selectEl.innerHTML = "";
        const defaultOpt = document.createElement("option");
        defaultOpt.value = "";
        defaultOpt.textContent = placeholderText;
        selectEl.appendChild(defaultOpt);
    };

    if (farmerSelect && farmSelect) {
        farmerSelect.addEventListener("change", async () => {
            const farmerId = farmerSelect.value;
            resetSelect(farmSelect, "-- Select Farm --");
            resetSelect(cropSelect, "-- Select Crop (Optional) --");

            if (!farmerId) return;

            try {
                const response = await fetch(`/activities/api/farms?farmerId=${encodeURIComponent(farmerId)}`);
                if (!response.ok) return;
                const farms = await response.json();
                farms.forEach((farm) => {
                    const option = document.createElement("option");
                    option.value = farm.id;
                    option.textContent = farm.farmName;
                    farmSelect.appendChild(option);
                });
            } catch (err) {
                console.error("Failed to load farms for farmer:", err);
            }
        });
    }

    if (farmSelect && cropSelect) {
        farmSelect.addEventListener("change", async () => {
            const farmId = farmSelect.value;
            resetSelect(cropSelect, "-- Select Crop (Optional) --");

            if (!farmId) return;

            try {
                const response = await fetch(`/activities/api/crops?farmId=${encodeURIComponent(farmId)}`);
                if (!response.ok) return;
                const crops = await response.json();
                crops.forEach((crop) => {
                    const option = document.createElement("option");
                    option.value = crop.id;
                    option.textContent = crop.cropVariety
                        ? `${crop.cropName} (${crop.cropVariety})`
                        : crop.cropName;
                    cropSelect.appendChild(option);
                });
            } catch (err) {
                console.error("Failed to load crops for farm:", err);
            }
        });
    }

    // 3. Filter bar dependent dropdown on activity-list.html (Farmer -> Farm)
    const filterFarmer = document.getElementById("filterFarmer");
    const filterFarm = document.getElementById("filterFarm");
    if (filterFarmer && filterFarm) {
        filterFarmer.addEventListener("change", async () => {
            const farmerId = filterFarmer.value;
            resetSelect(filterFarm, "All Farms");
            if (!farmerId) return;

            try {
                const response = await fetch(`/activities/api/farms?farmerId=${encodeURIComponent(farmerId)}`);
                if (!response.ok) return;
                const farms = await response.json();
                farms.forEach((farm) => {
                    const option = document.createElement("option");
                    option.value = farm.id;
                    option.textContent = farm.farmName;
                    filterFarm.appendChild(option);
                });
            } catch (err) {
                console.error("Failed to load farms for filter:", err);
            }
        });
    }
});
