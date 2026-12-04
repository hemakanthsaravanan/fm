document.addEventListener("DOMContentLoaded", () => {
    // 1. Delete confirmation modal on expense-list.html & income-list.html
    const deleteModal = document.getElementById("deleteFinanceModal");
    if (deleteModal) {
        deleteModal.addEventListener("show.bs.modal", (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const deleteUrl = trigger.getAttribute("data-delete-url");
            const deleteLabel = trigger.getAttribute("data-delete-label");
            const labelEl = document.getElementById("deleteFinanceLabel");
            const formEl = document.getElementById("deleteFinanceForm");
            if (labelEl && deleteLabel) {
                labelEl.textContent = deleteLabel;
            }
            if (formEl && deleteUrl) {
                formEl.setAttribute("action", deleteUrl);
            }
        });
    }

    const resetSelect = (selectEl, placeholder) => {
        if (!selectEl) return;
        selectEl.innerHTML = "";
        const opt = document.createElement("option");
        opt.value = "";
        opt.textContent = placeholder;
        selectEl.appendChild(opt);
    };

    // 2. Dependent dropdowns on expense-form.html & income-form.html
    const formEl = document.querySelector("form[data-finance-mode]");
    const mode = formEl ? formEl.getAttribute("data-finance-mode") : null;
    const farmerSelect = document.getElementById("farmerId");
    const farmSelect = document.getElementById("farmId");
    const activitySelect = document.getElementById("activityId");
    const cropSelect = document.getElementById("cropId");

    if (farmerSelect && farmSelect && mode) {
        const basePath = mode === "expense" ? "/expenses" : "/incomes";

        farmerSelect.addEventListener("change", async () => {
            const farmerId = farmerSelect.value;
            resetSelect(farmSelect, "-- Select Farm --");
            if (activitySelect) resetSelect(activitySelect, "-- Select Activity (Optional) --");
            if (cropSelect) resetSelect(cropSelect, "-- Select Crop (Optional) --");
            if (!farmerId) return;

            try {
                const res = await fetch(`${basePath}/api/farms?farmerId=${encodeURIComponent(farmerId)}`);
                if (!res.ok) return;
                const farms = await res.json();
                farms.forEach((f) => {
                    const opt = document.createElement("option");
                    opt.value = f.id;
                    opt.textContent = f.farmName;
                    farmSelect.appendChild(opt);
                });
            } catch (err) {
                console.error("Failed to load farms:", err);
            }
        });

        farmSelect.addEventListener("change", async () => {
            const farmId = farmSelect.value;
            if (activitySelect) {
                resetSelect(activitySelect, "-- Select Activity (Optional) --");
                if (farmId) {
                    try {
                        const res = await fetch(`/expenses/api/activities?farmId=${encodeURIComponent(farmId)}`);
                        if (res.ok) {
                            const activities = await res.json();
                            activities.forEach((act) => {
                                const opt = document.createElement("option");
                                opt.value = act.id;
                                opt.textContent = `${act.activityName} (${act.activityDate})`;
                                activitySelect.appendChild(opt);
                            });
                        }
                    } catch (err) {
                        console.error("Failed to load activities:", err);
                    }
                }
            }

            if (cropSelect) {
                resetSelect(cropSelect, "-- Select Crop (Optional) --");
                if (farmId) {
                    try {
                        const res = await fetch(`/incomes/api/crops?farmId=${encodeURIComponent(farmId)}`);
                        if (res.ok) {
                            const crops = await res.json();
                            crops.forEach((crop) => {
                                const opt = document.createElement("option");
                                opt.value = crop.id;
                                opt.textContent = crop.cropVariety
                                    ? `${crop.cropName} (${crop.cropVariety})`
                                    : crop.cropName;
                                cropSelect.appendChild(opt);
                            });
                        }
                    } catch (err) {
                        console.error("Failed to load crops:", err);
                    }
                }
            }
        });
    }

    // 3. Auto-compute Total Income Amount = Quantity Sold * Price Per Unit
    const qtyInput = document.getElementById("quantitySold");
    const priceInput = document.getElementById("pricePerUnit");
    const totalInput = document.getElementById("totalAmount");
    if (qtyInput && priceInput && totalInput) {
        const updateTotal = () => {
            const qty = parseFloat(qtyInput.value);
            const price = parseFloat(priceInput.value);
            if (!Number.isNaN(qty) && !Number.isNaN(price) && qty > 0 && price > 0) {
                totalInput.value = (qty * price).toFixed(2);
            }
        };
        qtyInput.addEventListener("input", updateTotal);
        priceInput.addEventListener("input", updateTotal);
    }

    // 4. Filter bar dependent dropdown on list pages
    const filterFarmer = document.getElementById("filterFarmer");
    const filterFarm = document.getElementById("filterFarm");
    if (filterFarmer && filterFarm) {
        filterFarmer.addEventListener("change", async () => {
            const farmerId = filterFarmer.value;
            resetSelect(filterFarm, "All Farms");
            if (!farmerId) return;
            try {
                const res = await fetch(`/expenses/api/farms?farmerId=${encodeURIComponent(farmerId)}`);
                if (!res.ok) return;
                const farms = await res.json();
                farms.forEach((f) => {
                    const opt = document.createElement("option");
                    opt.value = f.id;
                    opt.textContent = f.farmName;
                    filterFarm.appendChild(opt);
                });
            } catch (err) {
                console.error("Failed to load filter farms:", err);
            }
        });
    }
});
