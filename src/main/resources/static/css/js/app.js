document.addEventListener("DOMContentLoaded", function () {

    // ====== CHECK-ALL POR TABLA ======
    const checkAllBoxes = Array.from(document.querySelectorAll(".check-all"));

    checkAllBoxes.forEach(checkAll => {
        checkAll.addEventListener("change", () => {
            const form = checkAll.closest(".list-form");
            if (!form) return;

            const checkboxes = Array.from(
                form.querySelectorAll('tbody input[type="checkbox"][name="idsSeleccionados"]')
            );

            checkboxes.forEach(ch => {
                ch.checked = checkAll.checked;
            });
        });
    });

    // ====== INSPECCIONAR INDIVIDUAL (alert provisional) ======
    const inspectButtons = Array.from(document.querySelectorAll(".btn-inspect"));

    inspectButtons.forEach(btn => {
        btn.addEventListener("click", () => {
            const tipo = btn.dataset.tipo || "elemento";
            const id = btn.dataset.id;
            alert("Inspeccionar " + tipo + " con id=" + id + " (popup pendiente).");
        });
    });

    // ====== INSPECCIONAR SELECCIONADOS ======
    const inspectSelectedButtons = Array.from(document.querySelectorAll(".btn-inspect-selected"));

    inspectSelectedButtons.forEach(btn => {
        btn.addEventListener("click", () => {
            const tipo = btn.dataset.tipo || "elementos";
            const form = btn.closest(".list-form");
            if (!form) return;

            const marcados = Array.from(
                form.querySelectorAll('tbody input[type="checkbox"][name="idsSeleccionados"]:checked')
            );

            if (marcados.length === 0) {
                alert("No hay " + tipo + " seleccionados.");
                return;
            }

            const ids = marcados.map(ch => ch.value);
            alert(
                "Inspeccionar " + tipo +
                " con ids: " + ids.join(", ") +
                " (inspección múltiple pendiente de implementar en detalle)."
            );
        });
    });
});
