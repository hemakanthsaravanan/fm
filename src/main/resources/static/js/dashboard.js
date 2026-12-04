document.addEventListener("DOMContentLoaded", () => {
    const sidebarEl = document.getElementById("dashboardSidebar");
    const sidebarLinks = document.querySelectorAll(".sidebar-link");

    const offcanvasInstance =
        sidebarEl && window.bootstrap ? bootstrap.Offcanvas.getOrCreateInstance(sidebarEl) : null;

    sidebarLinks.forEach((link) => {
        link.addEventListener("click", () => {
            if (offcanvasInstance && sidebarEl.classList.contains("show")) {
                offcanvasInstance.hide();
            }
        });
    });
});
