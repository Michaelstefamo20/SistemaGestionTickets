document.addEventListener(
    "DOMContentLoaded",
    function () {

        const wrapper =
            document.getElementById("wrapper");

        const sidebarToggle =
            document.getElementById(
                "sidebarToggle"
            );

        const contenidoInicio =
            document.getElementById(
                "contenidoInicio"
            );

        const panelAjax =
            document.getElementById(
                "panelAjax"
            );

        const tituloSeccion =
            document.getElementById(
                "tituloSeccion"
            );

        const menuButtons =
            document.querySelectorAll(
                ".menu-button[data-url]"
            );

        const dashboardButton =
            document.querySelector(
                '.menu-button[data-section="inicio"]'
            );

        /* =====================================
           FECHA Y HORA
        ===================================== */

        function actualizarFechaHora() {

            const ahora = new Date();

            const fecha =
                ahora.toLocaleDateString(
                    "es-PE",
                    {
                        weekday: "long",
                        year: "numeric",
                        month: "long",
                        day: "numeric"
                    }
                );

            const hora =
                ahora.toLocaleTimeString(
                    "es-PE"
                );

            const contenedor =
                document.getElementById(
                    "fechaHora"
                );

            if (contenedor) {

                contenedor.innerHTML =
                    fecha
                    + "<br>"
                    + hora;
            }
        }

        /* =====================================
           MARCAR MENÚ ACTIVO
        ===================================== */

        function marcarActivo(elemento) {

            document
                .querySelectorAll(
                    ".menu-button"
                )
                .forEach(button => {

                    button.classList.remove(
                        "active"
                    );
                });

            document
                .querySelectorAll(
                    ".sidebar li"
                )
                .forEach(li => {

                    li.classList.remove(
                        "active"
                    );
                });

            if (!elemento) {
                return;
            }

            elemento.classList.add(
                "active"
            );

            const li =
                elemento.closest("li");

            if (li) {

                li.classList.add(
                    "active"
                );
            }
        }

        function obtenerTitulo(button) {

            const span =
                button.querySelector(
                    "span"
                );

            return span
                ? span.textContent.trim()
                : "Panel";
        }

        /* =====================================
           CARGAR CONTENIDO AJAX
        ===================================== */

        async function cargarContenido(
                url,
                titulo,
                botonActivo = null) {

            if (!url) {
                return;
            }

            if (!contenidoInicio
                    || !panelAjax
                    || !tituloSeccion) {

                console.error(
                    "No se encontraron los "
                    + "contenedores principales."
                );

                return;
            }

            contenidoInicio.classList.add(
                "d-none"
            );

            panelAjax.classList.remove(
                "d-none"
            );

            panelAjax.innerHTML = `
                <div class="loading-panel">

                    <div
                        class="spinner-border text-primary"
                        role="status">
                    </div>

                    <span>
                        Cargando contenido...
                    </span>

                </div>
            `;

            tituloSeccion.textContent =
                titulo || "Panel";

            if (botonActivo) {

                marcarActivo(
                    botonActivo
                );
            }

            try {

                const respuesta =
                    await fetch(
                        url,
                        {
                            method: "GET",

                            headers: {
                                "X-Requested-With":
                                    "XMLHttpRequest"
                            },

                            credentials:
                                "same-origin"
                        }
                    );

                if (
                    respuesta.status === 401
                ) {

                    window.location.href =
                        "/login";

                    return;
                }

                if (
                    respuesta.status === 403
                ) {

                    window.location.href =
                        "/acceso-denegado";

                    return;
                }

                if (!respuesta.ok) {

                    throw new Error(
                        "No se pudo cargar "
                        + "la sección. Código: "
                        + respuesta.status
                    );
                }

                const html =
                    await respuesta.text();

                panelAjax.innerHTML =
                    html;

                inicializarBuscadores();

                /*
                 * Inicializa los seis gráficos
                 * cuando se carga el fragmento.
                 */
                if (
                    typeof window
                        .inicializarReportes
                    === "function"
                    &&
                    document.getElementById(
                        "panelReportes"
                    )
                ) {

                    window
                        .inicializarReportes();
                }

            } catch (error) {

                panelAjax.innerHTML = `
                    <div class="alert alert-danger">

                        <i class="bi bi-exclamation-triangle-fill"></i>

                        ${error.message}

                    </div>
                `;

                console.error(
                    "Error al cargar el panel:",
                    error
                );
            }
        }

        /* =====================================
           VOLVER AL DASHBOARD
        ===================================== */

        function volverAlDashboard() {

            if (
                window.intervaloReportes
            ) {

                clearInterval(
                    window.intervaloReportes
                );

                window.intervaloReportes =
                    null;
            }

            panelAjax.classList.add(
                "d-none"
            );

            contenidoInicio.classList.remove(
                "d-none"
            );

            tituloSeccion.textContent =
                "Dashboard";

            marcarActivo(
                dashboardButton
            );
        }

        /* =====================================
           BOTONES PRINCIPALES DEL MENÚ
        ===================================== */

        menuButtons.forEach(button => {

            button.addEventListener(
                "click",
                function () {

                    cargarContenido(
                        this.dataset.url,
                        obtenerTitulo(this),
                        this
                    );
                }
            );
        });

        if (dashboardButton) {

            dashboardButton.addEventListener(
                "click",
                volverAlDashboard
            );
        }

        /* =====================================
           BOTONES DINÁMICOS
        ===================================== */

        document.addEventListener(
            "click",
            function (event) {

                const botonPanel =
                    event.target.closest(
                        ".cargar-panel"
                    );

                if (botonPanel) {

                    event.preventDefault();

                    cargarContenido(
                        botonPanel.dataset.url,
                        botonPanel.dataset.title
                            || "Panel",
                        buscarBotonMenu(
                            botonPanel.dataset.url
                        )
                    );

                    return;
                }

                const botonSeccion =
                    event.target.closest(
                        ".cargar-seccion"
                    );

                if (botonSeccion) {

                    event.preventDefault();

                    cargarContenido(
                        botonSeccion.dataset.url,
                        botonSeccion.dataset.title
                            || "Panel",
                        buscarBotonMenu(
                            botonSeccion.dataset.url
                        )
                    );
                }
            }
        );

        /* =====================================
           FORMULARIOS AJAX
        ===================================== */

        document.addEventListener(
            "submit",
            async function (event) {

                const formulario =
                    event.target.closest(
                        ".formulario-ajax"
                    );

                if (!formulario) {
                    return;
                }

                event.preventDefault();

                const botonGuardar =
                    formulario.querySelector(
                        'button[type="submit"]'
                    );

                const textoOriginal =
                    botonGuardar
                        ? botonGuardar.innerHTML
                        : "";

                formulario
                    .querySelectorAll(
                        ".alert"
                    )
                    .forEach(alerta => {

                        alerta.remove();
                    });

                if (botonGuardar) {

                    botonGuardar.disabled =
                        true;

                    botonGuardar.innerHTML = `
                        <span
                            class="spinner-border spinner-border-sm"
                            role="status">
                        </span>

                        Guardando...
                    `;
                }

                try {

                    const datos =
                        new FormData(
                            formulario
                        );

                    const respuesta =
                        await fetch(
                            formulario.action,
                            {
                                method:
                                    formulario.method
                                        .toUpperCase(),

                                body: datos,

                                credentials:
                                    "same-origin",

                                redirect:
                                    "follow",

                                headers: {
                                    "X-Requested-With":
                                        "XMLHttpRequest"
                                }
                            }
                        );

                    if (
                        respuesta.status === 401
                        ||
                        respuesta.url.includes(
                            "/login"
                        )
                    ) {

                        window.location.href =
                            "/login";

                        return;
                    }

                    if (
                        respuesta.status === 403
                    ) {

                        window.location.href =
                            "/acceso-denegado";

                        return;
                    }

                    if (!respuesta.ok) {

                        throw new Error(
                            "No se pudo guardar "
                            + "la información. Código: "
                            + respuesta.status
                        );
                    }

                    const returnUrl =
                        formulario.dataset
                            .returnUrl;

                    const returnTitle =
                        formulario.dataset
                            .returnTitle
                        || "Panel";

                    if (!returnUrl) {

                        throw new Error(
                            "El formulario no tiene "
                            + "data-return-url."
                        );
                    }

                    await cargarContenido(
                        returnUrl,
                        returnTitle,
                        buscarBotonMenu(
                            returnUrl
                        )
                    );

                } catch (error) {

                    const alerta =
                        document.createElement(
                            "div"
                        );

                    alerta.className =
                        "alert alert-danger mb-3";

                    alerta.innerHTML = `
                        <i class="bi bi-exclamation-triangle-fill"></i>

                        ${error.message}
                    `;

                    formulario.prepend(
                        alerta
                    );

                    console.error(
                        "Error al guardar:",
                        error
                    );

                } finally {

                    if (botonGuardar) {

                        botonGuardar.disabled =
                            false;

                        botonGuardar.innerHTML =
                            textoOriginal;
                    }
                }
            }
        );

        /* =====================================
           BUSCAR BOTÓN DEL MENÚ
        ===================================== */

        function buscarBotonMenu(url) {

            if (!url) {
                return null;
            }

            if (
                url.includes(
                    "/usuarios"
                )
            ) {

                return document.querySelector(
                    '.menu-button[data-url="/admin/panel/usuarios"]'
                );
            }

            if (
                url.includes(
                    "/tickets"
                )
            ) {

                return document.querySelector(
                    '.menu-button[data-url="/admin/panel/tickets"]'
                );
            }

            if (
                url.includes(
                    "/equipos"
                )
            ) {

                return document.querySelector(
                    '.menu-button[data-url="/admin/panel/equipos"]'
                );
            }

            if (
                url.includes(
                    "/reportes"
                )
            ) {

                return document.querySelector(
                    '.menu-button[data-url="/admin/panel/reportes"]'
                );
            }

            if (
                url.includes(
                    "/configuracion"
                )
            ) {

                return document.querySelector(
                    '.menu-button[data-url="/admin/panel/configuracion"]'
                );
            }

            return null;
        }

        /* =====================================
           OCULTAR Y MOSTRAR SIDEBAR
        ===================================== */

        if (
            sidebarToggle
            && wrapper
        ) {

            sidebarToggle.addEventListener(
                "click",
                function () {

                    wrapper.classList.toggle(
                        "sidebar-collapsed"
                    );

                    localStorage.setItem(
                        "sidebarCollapsed",
                        wrapper.classList
                            .contains(
                                "sidebar-collapsed"
                            )
                    );
                }
            );
        }

        const sidebarGuardado =
            localStorage.getItem(
                "sidebarCollapsed"
            );

        if (
            sidebarGuardado === "true"
            && wrapper
        ) {

            wrapper.classList.add(
                "sidebar-collapsed"
            );
        }

        /* =====================================
           BUSCADORES DE TABLAS
        ===================================== */

        function inicializarBuscadores() {

            document
                .querySelectorAll(
                    "[data-table-search]"
                )
                .forEach(input => {

                    if (
                        input.dataset
                            .searchInitialized
                        === "true"
                    ) {
                        return;
                    }

                    input.dataset
                        .searchInitialized =
                        "true";

                    input.addEventListener(
                        "input",
                        function () {

                            const selector =
                                this.dataset
                                    .tableSearch;

                            if (!selector) {
                                return;
                            }

                            const texto =
                                this.value
                                    .toLowerCase()
                                    .trim();

                            document
                                .querySelectorAll(
                                    selector
                                    + " tbody tr"
                                )
                                .forEach(fila => {

                                    const contenido =
                                        fila.innerText
                                            .toLowerCase();

                                    fila.style.display =
                                        contenido.includes(
                                            texto
                                        )
                                        ? ""
                                        : "none";
                                });
                        }
                    );
                });
        }

        /* =====================================
           INICIO
        ===================================== */

        actualizarFechaHora();

        setInterval(
            actualizarFechaHora,
            1000
        );
    }
);