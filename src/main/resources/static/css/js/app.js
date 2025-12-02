// app.js - Lógica de interfaz para la gestión de la academia.
// Todas las funciones están en el ámbito global para poder usarlas
// desde los atributos onclick del HTML.

/**
 * Marca / desmarca todos los checkboxes de una tabla.
 * Usa el checkbox de cabecera y marca solo los del <tbody>.
 * @param {HTMLInputElement} masterCheckbox
 * @param {string} tablaId - id del elemento <table>.
 */
function marcarTodos(masterCheckbox, tablaId) {
    const tabla = document.getElementById(tablaId);
    if (!tabla) return;

    // Marcamos todos los checkboxes del cuerpo de la tabla
    const checks = tabla.querySelectorAll("tbody input[type='checkbox']");
    checks.forEach(ch => ch.checked = masterCheckbox.checked);
}

/**
 * Devuelve un array con las filas <tr> seleccionadas (checkbox marcado)
 * dentro de una tabla.
 * @param {string} tablaId
 * @returns {HTMLTableRowElement[]}
 */
function obtenerFilasSeleccionadas(tablaId) {
    const tabla = document.getElementById(tablaId);
    if (!tabla) return [];
    const filas = [];
    tabla.querySelectorAll("tbody tr").forEach(tr => {
        const chk = tr.querySelector("input[type='checkbox']");
        if (chk && chk.checked) {
            filas.push(tr);
        }
    });
    return filas;
}

/**
 * Construye un bloque de texto con los datos de una fila.
 * Se omite la primera columna (checkbox).
 * @param {HTMLTableRowElement} fila
 * @returns {string}
 */
function textoDeFila(fila) {
    const celdas = Array.from(fila.querySelectorAll("td"));
    if (celdas.length === 0) return "";

    const datos = celdas
        .slice(1) // quitamos la celda del checkbox
        .filter(td => !td.classList.contains("acciones")) // fuera la columna de botones
        .map(td => td.innerText.trim());

    return datos.join(" | ");
}


/**
 * Abre el modal de inspección mostrando el texto indicado.
 * Usa el modal de Bootstrap con id "modalInspeccion".
 * @param {string} texto
 */
function mostrarEnModal(texto) {
    const pre = document.getElementById("contenidoInspeccion");
    if (pre) {
        pre.textContent = texto || "(Sin datos que mostrar)";
    }
    const modalEl = document.getElementById("modalInspeccion");
    if (!modalEl) return;

    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
}

/**
 * Inspecciona todos los registros seleccionados de una tabla.
 * @param {string} tipo - 'estudiantes' | 'cursos' | 'matriculas'
 */
function inspeccionarSeleccionados(tipo) {
    const mapa = {
        estudiantes: "tabla-estudiantes",
        cursos: "tabla-cursos",
        matriculas: "tabla-matriculas"
    };
    const tablaId = mapa[tipo];
    if (!tablaId) return;

    const filas = obtenerFilasSeleccionadas(tablaId);
    if (filas.length === 0) {
        alert("Selecciona al menos un registro.");
        return;
    }

    let texto = "";
    filas.forEach((fila, idx) => {
        texto += "Registro " + (idx + 1) + ":\n";
        texto += textoDeFila(fila) + "\n\n";
    });

    mostrarEnModal(texto.trim());
}

/**
 * Inspecciona una única fila a partir del botón "Inspeccionar" de esa fila.
 * @param {HTMLButtonElement} boton
 */
function inspeccionarFila(boton) {
    const fila = boton.closest("tr");
    if (!fila) return;
    const texto = textoDeFila(fila);
    mostrarEnModal(texto);
}

/**
 * Confirmación simple para eliminar un único registro.
 * Se devuelve true/false para permitir o cancelar el submit del formulario / enlace.
 */
function confirmarEliminacion() {
    return confirm("¿Seguro que deseas eliminar este registro?");
}

/**
 * Confirmación para eliminar varios registros seleccionados.
 */
function confirmarEliminacionMultiple() {
    return confirm("¿Seguro que deseas eliminar todos los registros seleccionados?");
}

/**
 * Escapa caracteres especiales para XML.
 * @param {string} str
 * @returns {string}
 */
function escapeXml(str) {
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&apos;");
}

/**
 * Exporta el contenido de una tabla a CSV o XML.
 * @param {string} tablaId
 * @param {string} nombreFichero
 * @param {string} formato - 'csv' | 'xml'
 */
function exportarTabla(tablaId, nombreFichero, formato) {
    const tabla = document.getElementById(tablaId);
    if (!tabla) {
        alert("No se ha encontrado la tabla para exportar.");
        return;
    }

    formato = (formato || "csv").toLowerCase();

    // Cabeceras (ignorando la primera si está vacía / checkbox)
    const ths = Array.from(tabla.querySelectorAll("thead th"));
    const cabeceras = ths
        .map(th => th.innerText.trim())
        .filter(txt => txt !== "");

    // Filas de datos
    const filasDatos = [];
    tabla.querySelectorAll("tbody tr").forEach(tr => {
        const celdas = Array.from(tr.querySelectorAll("td")).slice(1); // saltar checkbox
        const valores = celdas.map(td => td.innerText.trim());
        if (valores.some(v => v !== "")) {
            filasDatos.push(valores);
        }
    });

    if (filasDatos.length === 0) {
        alert("No hay datos para exportar.");
        return;
    }

    let contenido = "";
    let mime = "text/plain;charset=utf-8";

    if (formato === "csv") {
        // CSV simple usando ; como separador
        const aCsv = (celdas) =>
            celdas.map(v => `"${String(v).replace(/"/g, '""')}"`).join(";");
        const lineas = [];
        lineas.push(aCsv(cabeceras));
        filasDatos.forEach(fila => lineas.push(aCsv(fila)));
        contenido = lineas.join("\n");
        mime = "text/csv;charset=utf-8";
    } else if (formato === "xml") {
        // XML sencillo <tabla><fila><columna nombre="...">valor</columna>...</fila>...</tabla>
        const lineasXml = [];
        lineasXml.push('<?xml version="1.0" encoding="UTF-8"?>');
        lineasXml.push("<tabla>");
        filasDatos.forEach(fila => {
            lineasXml.push("  <fila>");
            fila.forEach((valor, idx) => {
                const nombreCol = cabeceras[idx] || ("Columna" + (idx + 1));
                lineasXml.push(
                    `    <columna nombre="${escapeXml(nombreCol)}">${escapeXml(valor)}</columna>`
                );
            });
            lineasXml.push("  </fila>");
        });
        lineasXml.push("</tabla>");
        contenido = lineasXml.join("\n");
        mime = "application/xml;charset=utf-8";
    } else {
        alert("Formato de exportación no soportado: " + formato);
        return;
    }

    const blob = new Blob([contenido], { type: mime });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = nombreFichero || ("export." + formato);
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}

/**
 * Configura filtros en vivo para un formulario + tabla.
 * Cada vez que el usuario escribe en los inputs de texto o
 * cambia selects dentro del formulario, se filtrarán las filas de la tabla.
 * @param {string} formularioId
 * @param {string} tablaId
 */
function configurarFiltroEnVivo(formularioId, tablaId) {
    const form = document.getElementById(formularioId);
    const tabla = document.getElementById(tablaId);
    if (!form || !tabla) return;

    const aplicarFiltro = () => {
        const campos = Array.from(
            form.querySelectorAll("input[type='text'], select")
        );

        const filtros = campos
            .map(c => c.value.trim().toUpperCase())
            .filter(v => v.length > 0);

        const filas = tabla.querySelectorAll("tbody tr");
        if (filtros.length === 0) {
            filas.forEach(tr => tr.style.display = "");
            return;
        }

        filas.forEach(tr => {
            const texto = tr.innerText.toUpperCase();
            const coincide = filtros.every(f => texto.includes(f));
            tr.style.display = coincide ? "" : "none";
        });
    };

    // Eventos
    form.addEventListener("input", function (e) {
        const target = e.target;
        if (target.matches("input[type='text']")) {
            aplicarFiltro();
        }
    });

    form.addEventListener("change", function (e) {
        const target = e.target;
        if (target.matches("select")) {
            aplicarFiltro();
        }
    });
}

/**
 * Inicialización cuando el DOM está listo.
 */
document.addEventListener("DOMContentLoaded", function () {
    // Filtros en vivo para cada pestaña
    configurarFiltroEnVivo("filtro-estudiantes", "tabla-estudiantes");
    configurarFiltroEnVivo("filtro-cursos", "tabla-cursos");
    configurarFiltroEnVivo("filtro-matriculas", "tabla-matriculas");
});
