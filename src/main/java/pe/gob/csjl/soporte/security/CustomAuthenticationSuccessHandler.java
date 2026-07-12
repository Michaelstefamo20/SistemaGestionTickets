package pe.gob.csjl.soporte.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomAuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        boolean esAdmin = tieneRol(authentication, "ROLE_ADMIN");
        boolean esTecnico = tieneRol(authentication, "ROLE_TECNICO");
        boolean esUsuario = tieneRol(authentication, "ROLE_USUARIO");

        boolean accesoEspecial =
                "true".equals(request.getParameter("accesoEspecial"));

        /*
         * El acceso restringido solamente permite
         * administradores y técnicos.
         */
        if (accesoEspecial && !esAdmin && !esTecnico) {

            cerrarSesion(request);

            response.sendRedirect(
                    request.getContextPath()
                            + "/login-admin?rolError"
            );

            return;
        }

        if (esAdmin) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/dashboard"
            );
            return;
        }

        if (esTecnico) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/tecnico/dashboard"
            );
            return;
        }

        if (esUsuario) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/usuario/dashboard"
            );
            return;
        }

        cerrarSesion(request);

        response.sendRedirect(
                request.getContextPath()
                        + "/login?sinRol"
        );
    }

    private boolean tieneRol(
            Authentication authentication,
            String rol) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals(rol)
                );
    }

    private void cerrarSesion(HttpServletRequest request) {

        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }
}