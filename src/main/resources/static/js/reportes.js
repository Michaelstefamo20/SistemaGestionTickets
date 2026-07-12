(function () {

    const graficos = {};

    function moneda(valor) {

        const numero = Number(valor || 0);

        return "S/ " + numero.toFixed(2);
    }

    function destruirGraficos() {

        Object.values(graficos)
            .forEach(grafico => {

                if (grafico) {
                    grafico.destroy();
                }
            });
    }

    function crearGrafico(
            id,
            tipo,
            etiquetas,
            datasets,
            opciones = {}) {

        const canvas =
            document.getElementById(id);

        if (!canvas) {
            return;
        }

        if (graficos[id]) {
            graficos[id].destroy();
        }

        graficos[id] = new Chart(
            canvas,
            {
                type: tipo,

                data: {
                    labels: etiquetas,
                    datasets: datasets
                },

                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            position: "bottom"
                        }
                    },
                    ...opciones
                }
            }
        );
    }

    function mostrarResumen(resumen) {

        document.getElementById(
            "resumenTotalTickets"
        ).textContent =
            resumen.totalTickets || 0;

        document.getElementById(
            "resumenAbiertos"
        ).textContent =
            resumen.abiertos || 0;

        document.getElementById(
            "resumenProceso"
        ).textContent =
            resumen.enProceso || 0;

        document.getElementById(
            "resumenResueltos"
        ).textContent =
            resumen.resueltos || 0;

        document.getElementById(
            "resumenIngresos"
        ).textContent =
            moneda(resumen.ingresos);

        document.getElementById(
            "resumenUtilidad"
        ).textContent =
            moneda(resumen.utilidad);

        document.getElementById(
            "indicadorCostos"
        ).textContent =
            moneda(resumen.costos);

        document.getElementById(
            "indicadorMaximo"
        ).textContent =
            moneda(resumen.precioMaximo);

        document.getElementById(
            "indicadorMinimo"
        ).textContent =
            moneda(resumen.precioMinimo);

        document.getElementById(
            "indicadorPromedio"
        ).textContent =
            moneda(resumen.precioPromedio);

        document.getElementById(
            "indicadorEliminados"
        ).textContent =
            resumen.eliminados || 0;
    }

    function mostrarGraficos(datos) {

        crearGrafico(
            "graficoTicketsFechas",
            "bar",
            datos.ticketsPorFecha.etiquetas,
            [
                {
                    label: "Tickets",
                    data:
                        datos.ticketsPorFecha.valores,
                    borderWidth: 1
                }
            ]
        );

        crearGrafico(
            "graficoEstados",
            "doughnut",
            datos.ticketsPorEstado.etiquetas,
            [
                {
                    label: "Tickets",
                    data:
                        datos.ticketsPorEstado.valores
                }
            ]
        );

        crearGrafico(
            "graficoTecnicos",
            "bar",
            datos.productividadTecnicos.etiquetas,
            [
                {
                    label: "Asignados",
                    data:
                        datos.productividadTecnicos
                            .asignados
                },
                {
                    label: "Resueltos",
                    data:
                        datos.productividadTecnicos
                            .resueltos
                }
            ]
        );

        crearGrafico(
            "graficoFinanciero",
            "line",
            datos.reporteFinanciero.etiquetas,
            [
                {
                    label: "Ingresos",
                    data:
                        datos.reporteFinanciero
                            .ingresos
                },
                {
                    label: "Costos",
                    data:
                        datos.reporteFinanciero
                            .costos
                },
                {
                    label: "Utilidad",
                    data:
                        datos.reporteFinanciero
                            .utilidades
                }
            ]
        );

        crearGrafico(
            "graficoServicios",
            "bar",
            datos.serviciosSolicitados.etiquetas,
            [
                {
                    label: "Solicitudes",
                    data:
                        datos.serviciosSolicitados
                            .valores
                }
            ],
            {
                indexAxis: "y"
            }
        );

        crearGrafico(
            "graficoEquipos",
            "pie",
            datos.inventarioEquipos.etiquetas,
            [
                {
                    label: "Equipos",
                    data:
                        datos.inventarioEquipos
                            .valores
                }
            ]
        );
    }

    function mostrarTabla(filas) {

        const cuerpo =
            document.getElementById(
                "cuerpoTablaReportes"
            );

        if (!cuerpo) {
            return;
        }

        if (!filas || filas.length === 0) {

            cuerpo.innerHTML = `
                <tr>
                    <td colspan="9"
                        class="text-center text-muted">
                        No existen tickets en el periodo.
                    </td>
                </tr>
            `;

            return;
        }

        cuerpo.innerHTML = filas.map(fila => `

            <tr>

                <td>${fila.codigo || ""}</td>

                <td>${fila.titulo || ""}</td>

                <td>${fila.fecha || ""}</td>

                <td>${fila.estado || ""}</td>

                <td>${fila.tecnico || ""}</td>

                <td>${fila.servicio || ""}</td>

                <td>${moneda(fila.ingreso)}</td>

                <td>${moneda(fila.costo)}</td>

                <td class="${
                    Number(fila.utilidad) >= 0
                        ? "text-success fw-bold"
                        : "text-danger fw-bold"
                }">
                    ${moneda(fila.utilidad)}
                </td>

            </tr>

        `).join("");
    }

    function actualizarEnlaces(
            inicio,
            fin) {

        const pdf =
            document.getElementById(
                "btnReportePdf"
            );

        const excel =
            document.getElementById(
                "btnReporteExcel"
            );

        const parametros =
            "?inicio="
            + encodeURIComponent(inicio)
            + "&fin="
            + encodeURIComponent(fin);

        if (pdf) {
            pdf.href =
                "/admin/reportes/estadisticas/pdf"
                + parametros;
        }

        if (excel) {
            excel.href =
                "/admin/reportes/estadisticas/excel"
                + parametros;
        }
    }

    async function cargarReportes() {

        const panel =
            document.getElementById(
                "panelReportes"
            );

        if (!panel) {
            return;
        }

        const inicio =
            document.getElementById(
                "reporteFechaInicio"
            ).value;

        const fin =
            document.getElementById(
                "reporteFechaFin"
            ).value;

        const mensaje =
            document.getElementById(
                "mensajeReporte"
            );

        if (!inicio || !fin) {

            mensaje.innerHTML = `
                <div class="alert alert-warning">
                    Debe seleccionar las dos fechas.
                </div>
            `;

            return;
        }

        mensaje.innerHTML = `
            <div class="alert alert-info">
                <span class="spinner-border
                             spinner-border-sm">
                </span>
                Actualizando reportes...
            </div>
        `;

        try {

            const respuesta = await fetch(
                "/admin/reportes/estadisticas/datos"
                + "?inicio="
                + encodeURIComponent(inicio)
                + "&fin="
                + encodeURIComponent(fin),
                {
                    headers: {
                        "X-Requested-With":
                            "XMLHttpRequest"
                    },
                    credentials:
                        "same-origin"
                }
            );

            if (!respuesta.ok) {

                throw new Error(
                    "No se pudieron consultar "
                    + "los reportes."
                );
            }

            const datos =
                await respuesta.json();

            mostrarResumen(datos.resumen);
            mostrarGraficos(datos);
            mostrarTabla(datos.detalleTickets);

            actualizarEnlaces(
                inicio,
                fin
            );

            mensaje.innerHTML = "";

        } catch (error) {

            mensaje.innerHTML = `
                <div class="alert alert-danger">
                    <i class="bi bi-exclamation-triangle-fill"></i>
                    ${error.message}
                </div>
            `;
        }
    }

    function inicializarBuscador() {

        const buscador =
            document.getElementById(
                "buscarDetalleReporte"
            );

        if (!buscador) {
            return;
        }

        buscador.addEventListener(
            "input",
            function () {

                const texto =
                    this.value
                        .toLowerCase()
                        .trim();

                document.querySelectorAll(
                    "#tablaDetalleReportes tbody tr"
                ).forEach(fila => {

                    fila.style.display =
                        fila.innerText
                            .toLowerCase()
                            .includes(texto)
                            ? ""
                            : "none";
                });
            }
        );
    }

    window.inicializarReportes =
            function () {

        if (
            !document.getElementById(
                "panelReportes"
            )
        ) {
            return;
        }

        destruirGraficos();

        if (window.intervaloReportes) {
            clearInterval(
                window.intervaloReportes
            );
        }

        const filtrar =
            document.getElementById(
                "btnFiltrarReportes"
            );

        const actualizar =
            document.getElementById(
                "btnActualizarReportes"
            );

        if (filtrar) {
            filtrar.addEventListener(
                "click",
                cargarReportes
            );
        }

        if (actualizar) {
            actualizar.addEventListener(
                "click",
                cargarReportes
            );
        }

        inicializarBuscador();
        cargarReportes();

        /*
         * Actualiza automáticamente cada 30 segundos.
         */
        window.intervaloReportes =
            setInterval(
                function () {

                    if (
                        document.getElementById(
                            "panelReportes"
                        )
                    ) {
                        cargarReportes();
                    }
                },
                30000
            );
    };

})();