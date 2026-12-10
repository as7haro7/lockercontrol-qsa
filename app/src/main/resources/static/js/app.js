document.addEventListener("DOMContentLoaded", () => {
    const sidebarToggle = document.querySelector("[data-sidebar-toggle]");
    if (sidebarToggle) {
        const shell = sidebarToggle.closest(".lc-shell");
        sidebarToggle.addEventListener("click", () => {
            const collapsed = shell.classList.toggle("lc-sidebar-collapsed");
            const label = collapsed ? "Mostrar menú lateral" : "Contraer menú lateral";
            sidebarToggle.setAttribute("aria-expanded", String(!collapsed));
            sidebarToggle.setAttribute("aria-label", label);
            sidebarToggle.title = label;
        });
    }

    document.querySelectorAll('.modal[data-auto-open="true"]').forEach((modalEl) => {
        if (window.bootstrap && window.bootstrap.Modal) {
            if (modalEl.dataset.returnUrl) {
                modalEl.addEventListener("hidden.bs.modal", () => location.assign(modalEl.dataset.returnUrl), { once: true });
            }
            const modal = window.bootstrap.Modal.getOrCreateInstance(modalEl);
            modal.show();
        }
    });

    const modalPassword = document.getElementById("modalPassword");
    if (modalPassword) {
        modalPassword.addEventListener("show.bs.modal", (event) => {
            const trigger = event.relatedTarget;
            if (!trigger) {
                return;
            }
            const userId = trigger.getAttribute("data-user-id");
            const username = trigger.getAttribute("data-username");
            const form = document.getElementById("formCambiarPassword");
            const targetName = document.getElementById("passwordTargetUsername");
            const inputPass = document.getElementById("nuevaContrasena");
            if (form && userId) {
                form.setAttribute("action", `/usuarios/${userId}/password`);
            }
            if (targetName) {
                targetName.textContent = username || "";
            }
            if (inputPass) {
                inputPass.value = "";
            }
        });
    }

    document.querySelectorAll("[data-table-tools]").forEach((wrapper) => {
        const tableId = wrapper.getAttribute("data-table-tools");
        const table = document.getElementById(tableId);
        if (!table) {
            return;
        }
        const searchInput = wrapper.querySelector("[data-filter-search]");
        const statusSelect = wrapper.querySelector("[data-filter-status]");
        const counterEl = wrapper.querySelector("[data-filter-count]");
        const emptyFilterEl = document.getElementById(tableId + "-empty-filter");
        const rows = Array.from(table.querySelectorAll("tbody tr"));

        const applyFilters = () => {
            const term = searchInput ? searchInput.value.trim().toLowerCase() : "";
            const status = statusSelect ? statusSelect.value : "TODOS";
            let visibleCount = 0;

            rows.forEach((row) => {
                const text = row.textContent.toLowerCase();
                const rowStatus = row.getAttribute("data-status") || "";
                const matchesTerm = term === "" || text.includes(term);
                const matchesStatus = status === "TODOS" || rowStatus === status;
                const visible = matchesTerm && matchesStatus;
                row.classList.toggle("d-none", !visible);
                if (visible) {
                    visibleCount++;
                }
            });

            if (counterEl) {
                counterEl.textContent = visibleCount === 1
                    ? "1 registro"
                    : `${visibleCount} registros`;
            }
            if (emptyFilterEl) {
                emptyFilterEl.classList.toggle("d-none", visibleCount > 0 || rows.length === 0);
            }
        };

        if (searchInput) {
            searchInput.addEventListener("input", applyFilters);
        }
        if (statusSelect) {
            statusSelect.addEventListener("change", applyFilters);
        }
    });
});
