document.addEventListener("DOMContentLoaded", function () {

    const password = document.getElementById("password");
    const confirmar = document.getElementById("confirmar");
    const seguridad = document.getElementById("seguridad");
    const coincide = document.getElementById("coincide");

    const codigoAcceso =
        document.getElementById("codigoAcceso");

    const botonValidar =
        document.getElementById("validarCodigo");

    const rolSolicitado =
        document.getElementById("rolSolicitado");

    const rolDetectado =
        document.getElementById("rolDetectado");

    const estadoRol =
        document.getElementById("estadoRol");

    const mensajeRol =
        document.getElementById("mensajeRol");

    const csrfMeta =
        document.querySelector('meta[name="_csrf"]');

    const csrfHeaderMeta =
        document.querySelector('meta[name="_csrf_header"]');

    const csrfToken =
        csrfMeta ? csrfMeta.content : "";

    const csrfHeader =
        csrfHeaderMeta
            ? csrfHeaderMeta.content
            : "X-CSRF-TOKEN";

    const patronPassword =
        /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#._-]).{8,}$/;

    function comprobarSeguridadPassword() {

        if (!password || !seguridad) {
            return;
        }

        if (patronPassword.test(password.value)) {

            seguridad.textContent =
                "Contraseña segura.";

            seguridad.className =
                "form-text text-success";

        } else {

            seguridad.textContent =
                "Mínimo 8 caracteres, una mayúscula, " +
                "una minúscula, un número y un símbolo.";

            seguridad.className =
                "form-text text-danger";
        }
    }

    function comprobarCoincidencia() {

        if (!password || !confirmar || !coincide) {
            return;
        }

        if (confirmar.value.length === 0) {
            coincide.textContent = "";
            return;
        }

        if (password.value === confirmar.value) {

            coincide.textContent =
                "Las contraseñas coinciden.";

            coincide.className =
                "form-text text-success";

        } else {

            coincide.textContent =
                "Las contraseñas no coinciden.";

            coincide.className =
                "form-text text-danger";
        }
    }

    function mostrarRolUsuario() {

        rolSolicitado.value = "USUARIO";

        rolDetectado.innerHTML = `
            <i class="bi bi-person-fill"></i>
            <span>USUARIO</span>
        `;

        rolDetectado.className =
            "rol-detectado rol-usuario";

        estadoRol.textContent =
            "Usuario normal";

        estadoRol.className =
            "badge bg-secondary";

        mensajeRol.textContent =
            "Sin código, la cuenta se registrará como usuario normal.";

        mensajeRol.className =
            "text-muted";
    }

    function mostrarRolAutorizado(rol) {

        rolSolicitado.value = rol;

        if (rol === "ADMIN") {

            rolDetectado.innerHTML = `
                <i class="bi bi-shield-lock-fill"></i>
                <span>ADMIN</span>
            `;

            rolDetectado.className =
                "rol-detectado rol-admin";

            estadoRol.textContent =
                "Administrador autorizado";

            estadoRol.className =
                "badge bg-danger";

        } else {

            rolDetectado.innerHTML = `
                <i class="bi bi-tools"></i>
                <span>TECNICO</span>
            `;

            rolDetectado.className =
                "rol-detectado rol-tecnico";

            estadoRol.textContent =
                "Técnico autorizado";

            estadoRol.className =
                "badge bg-warning text-dark";
        }

        mensajeRol.textContent =
            "Código válido. El rol se asignará automáticamente.";

        mensajeRol.className =
            "text-success";
    }

    async function validarCodigoAcceso() {

        const codigo =
            codigoAcceso.value.trim();

        if (codigo === "") {

            mostrarRolUsuario();

            mensajeRol.textContent =
                "Ingrese un código de autorización.";

            mensajeRol.className =
                "text-danger";

            return;
        }

        botonValidar.disabled = true;

        botonValidar.innerHTML = `
            <span class="spinner-border spinner-border-sm"></span>
            Validando...
        `;

        try {

            const datos =
                new URLSearchParams();

            datos.append("codigo", codigo);

            const headers = {
                "Content-Type":
                    "application/x-www-form-urlencoded"
            };

            if (csrfToken) {
                headers[csrfHeader] = csrfToken;
            }

            const respuesta = await fetch(
                "/registro/validar-codigo",
                {
                    method: "POST",
                    headers: headers,
                    body: datos.toString()
                }
            );

            const tipoContenido =
                respuesta.headers.get("content-type") || "";

            if (!respuesta.ok) {
                throw new Error(
                    "Error del servidor: " +
                    respuesta.status
                );
            }

            if (!tipoContenido.includes("application/json")) {
                throw new Error(
                    "El servidor no devolvió una respuesta JSON."
                );
            }

            const resultado =
                await respuesta.json();

            if (!resultado.valido) {

                mostrarRolUsuario();

                mensajeRol.textContent =
                    resultado.mensaje ||
                    "Código incorrecto.";

                mensajeRol.className =
                    "text-danger";

                return;
            }

            mostrarRolAutorizado(
                resultado.rol
            );

        } catch (error) {

            mostrarRolUsuario();

            mensajeRol.textContent =
                error.message;

            mensajeRol.className =
                "text-danger";

        } finally {

            botonValidar.disabled = false;

            botonValidar.innerHTML = `
                <i class="bi bi-shield-check"></i>
                Validar código
            `;
        }
    }

    if (password) {

        password.addEventListener(
            "input",
            function () {

                comprobarSeguridadPassword();
                comprobarCoincidencia();
            }
        );
    }

    if (confirmar) {

        confirmar.addEventListener(
            "input",
            comprobarCoincidencia
        );
    }

    if (codigoAcceso) {

        codigoAcceso.addEventListener(
            "input",
            function () {

                mostrarRolUsuario();
            }
        );
    }

    if (botonValidar) {

        botonValidar.addEventListener(
            "click",
            validarCodigoAcceso
        );
    }

    mostrarRolUsuario();
});