document.addEventListener("DOMContentLoaded", function () {
    const deleteModal = document.getElementById("confirmDeleteModal");
    if (deleteModal) {
        deleteModal.addEventListener("show.bs.modal", function (event) {
            const trigger = event.relatedTarget;
            if (!trigger) return;
            const actionUrl = trigger.getAttribute("data-delete-url");
            const label = trigger.getAttribute("data-delete-label") || "cet élément";
            const form = document.getElementById("confirmDeleteForm");
            const msg = document.getElementById("confirmDeleteMessage");
            if (form && actionUrl) {
                form.setAttribute("action", actionUrl);
            }
            if (msg) {
                msg.textContent = "Confirmez-vous la suppression définitive de : " + label + " ?";
            }
        });
    }
});
