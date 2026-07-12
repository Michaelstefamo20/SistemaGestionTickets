package pe.gob.csjl.soporte.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomAuthenticationFailureHandler failureHandler;

    public SecurityConfig(
            CustomAuthenticationSuccessHandler successHandler,
            CustomAuthenticationFailureHandler failureHandler) {

        this.successHandler = successHandler;
        this.failureHandler = failureHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/img/**",
                        "/login",
                        "/login-admin",
                        "/registro/**",
                        "/recuperar",
                        "/acceso-denegado"
                ).permitAll()

                .requestMatchers(
                        "/admin/dashboard",
                        "/admin/usuarios/**",
                        "/admin/reportes/**",
                        "/admin/panel/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                        "/admin/tickets/**",
                        "/admin/equipos/**"
                ).hasAnyRole("ADMIN", "TECNICO")

                .requestMatchers("/tecnico/**")
                .hasRole("TECNICO")

                .requestMatchers("/usuario/**")
                .hasRole("USUARIO")

                .requestMatchers("/dashboard")
                .authenticated()

                .anyRequest()
                .authenticated()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(successHandler)
                .failureHandler(failureHandler)
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .exceptionHandling(exception -> exception
                .accessDeniedPage("/acceso-denegado")
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}