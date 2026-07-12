package pe.gob.csjl.soporte.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationFailureHandler
        implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {

        boolean accesoEspecial =
                "true".equals(request.getParameter("accesoEspecial"));

        if (accesoEspecial) {
            response.sendRedirect(
                    request.getContextPath() + "/login-admin?error"
            );
            return;
        }

        response.sendRedirect(
                request.getContextPath() + "/login?error"
        );
    }
}