package pe.gob.csjl.soporte.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        for (Usuario usuario : usuarioRepository.findAll()) {

            String passwordActual = usuario.getPassword();

            if (passwordActual == null || passwordActual.isBlank()) {
                continue;
            }

            /*
             * Solo cifra contraseñas que todavía están
             * guardadas como texto normal.
             */
            if (!esPasswordBCrypt(passwordActual)) {

                usuario.setPassword(
                        passwordEncoder.encode(passwordActual)
                );

                usuarioRepository.save(usuario);

                System.out.println(
                        "Contraseña actualizada con BCrypt: "
                                + usuario.getCorreo()
                );
            }
        }
    }

    private boolean esPasswordBCrypt(String password) {

        return password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}