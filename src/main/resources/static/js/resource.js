document.addEventListener("DOMContentLoaded", () => {
    // 1. Update Stock modal on resource-list.html
    const updateStockModal = document.getElementById("updateStockModal");
    if (updateStockModal) {
        updateStockModal.addEventListener("show.bs.modal", (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const id = trigger.getAttribute("data-resource-id");
            const name = trigger.getAttribute("data-resource-name");
            const qty = trigger.getAttribute("data-resource-qty");
            const unit = trigger.getAttribute("data-resource-unit");

            const nameEl = document.getElementById("stockResourceName");
            const unitEl = document.getElementById("stockResourceUnit");
            const qtyInput = document.getElementById("modalNewQuantity");
            const formEl = document.getElementById("updateStockForm");

            if (nameEl) nameEl.textContent = `${name} (#${id})`;
            if (unitEl) unitEl.textContent = unit || "units";
            if (qtyInput) qtyInput.value = qty || "0";
            if (formEl) formEl.setAttribute("action", `/resources/${id}/stock`);
        });
    }

    // 2. Delete Resource modal on resource-list.html
    const deleteModal = document.getElementById("deleteResourceModal");
    if (deleteModal) {
        deleteModal.addEventListener("show.bs.modal", (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const id = trigger.getAttribute("data-resource-id");
            const name = trigger.getAttribute("data-resource-name");
            const nameEl = document.getElementById("deleteResourceName");
            const formEl = document.getElementById("deleteResourceForm");

            if (nameEl) nameEl.textContent = `${name} (#${id})`;
            if (formEl) formEl.setAttribute("action", `/resources/delete/${id}`);
        });
    }
});
