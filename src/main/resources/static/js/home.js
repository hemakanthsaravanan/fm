document.addEventListener("DOMContentLoaded", () => {
    const navbar = document.querySelector(".farm-navbar");
    const navCollapse = document.getElementById("mainNavbar");

    const navLinks = document.querySelectorAll(".farm-navbar .nav-link");
    const sections = document.querySelectorAll("header[id], section[id]");

    // Add shadow to sticky navbar on scroll and highlight active nav link
    const updateNavbarState = () => {
        if (navbar) {
            navbar.classList.toggle("scrolled", window.scrollY > 12);
        }

        if (navLinks.length && sections.length) {
            const scrollPosition = window.scrollY + 110;
            let currentId = sections[0].getAttribute("id");

            sections.forEach((section) => {
                if (scrollPosition >= section.offsetTop) {
                    currentId = section.getAttribute("id");
                }
            });

            navLinks.forEach((link) => {
                const isActive = link.getAttribute("href") === `#${currentId}`;
                link.classList.toggle("active", isActive);
                if (isActive) {
                    link.setAttribute("aria-current", "page");
                } else {
                    link.removeAttribute("aria-current");
                }
            });
        }
    };
    updateNavbarState();
    window.addEventListener("scroll", updateNavbarState, { passive: true });

    // Collapse mobile menu when a navigation link or navbar auth button is clicked
    if (navCollapse && window.bootstrap) {
        const bsCollapse = bootstrap.Collapse.getOrCreateInstance(navCollapse, { toggle: false });
        navCollapse.querySelectorAll(".nav-link, [data-auth-action]").forEach((item) => {
            item.addEventListener("click", () => {
                if (navCollapse.classList.contains("show")) {
                    bsCollapse.hide();
                }
            });
        });
    }

    // Gentle scroll reveal for feature and step cards
    const revealItems = document.querySelectorAll(".reveal-item");
    if ("IntersectionObserver" in window) {
        const observer = new IntersectionObserver(
            (entries) => {
                entries.forEach((entry) => {
                    if (entry.isIntersecting) {
                        entry.target.classList.add("is-visible");
                        observer.unobserve(entry.target);
                    }
                });
            },
            { threshold: 0.12 }
        );
        revealItems.forEach((item) => observer.observe(item));
    } else {
        revealItems.forEach((item) => item.classList.add("is-visible"));
    }
});
