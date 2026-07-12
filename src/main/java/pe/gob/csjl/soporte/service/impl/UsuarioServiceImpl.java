package pe.gob.csjl.soporte.service.impl;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import pe.gob.csjl.soporte.dto.UsuarioRegistroDTO;
import pe.gob.csjl.soporte.model.Rol;
import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.RolRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;
import pe.gob.csjl.soporte.service.UsuarioService;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final Pattern PATRON_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)"
            + "(?=.*[@$!%*?&#._-])\\S{8,}$"
    );

    private static final Pattern PATRON_TELEFONO =
            Pattern.compile("^\\d{9}$");

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.registro.codigo-admin}")
    private String codigoAdmin;

    @Value("${app.registro.codigo-tecnico}")
    private String codigoTecnico;

    public UsuarioServiceImpl(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Usuario registrarUsuario(UsuarioRegistroDTO dto) {

        validarDatos(dto);

        String correoNormalizado = dto.getCorreo()
                .trim()
                .toLowerCase();

        if (usuarioRepository
                .findByCorreo(correoNormalizado)
                .isPresent()) {

            throw new RuntimeException(
                    "El correo ya se encuentra registrado."
            );
        }

        String nombreRol = determinarRol(dto);

        Rol rol = rolRepository.findByNombre(nombreRol);

        if (rol == null) {
            throw new RuntimeException(
                    "El rol " + nombreRol
                    + " no existe en la base de datos."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombres(dto.getNombres().trim());
        usuario.setApellidos(dto.getApellidos().trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setTelefono(dto.getTelefono().trim());

        usuario.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );

        usuario.setEstado(true);
        usuario.setFechaRegistro(LocalDateTime.now());

        /*
         * El área queda sin asignar durante el registro público.
         * El administrador podrá asignarla posteriormente.
         */
        usuario.setArea(null);

        usuario.setRol(rol);

        return usuarioRepository.save(usuario);
    }

    private String determinarRol(UsuarioRegistroDTO dto) {

        String rolSolicitado = dto.getRolSolicitado();

        if (rolSolicitado == null
                || rolSolicitado.isBlank()
                || rolSolicitado.equalsIgnoreCase("USUARIO")) {

            return "USUARIO";
        }

        rolSolicitado = rolSolicitado
                .trim()
                .toUpperCase();

        String rolPermitido =
                validarCodigoAcceso(dto.getCodigoAcceso());

        if (rolPermitido == null) {
            throw new RuntimeException(
                    "El código de autorización es incorrecto."
            );
        }

        if (!rolPermitido.equals(rolSolicitado)) {
            throw new RuntimeException(
                    "El código ingresado no autoriza el rol seleccionado."
            );
        }

        if (!rolSolicitado.equals("ADMIN")
                && !rolSolicitado.equals("TECNICO")) {

            throw new RuntimeException(
                    "El rol solicitado no está permitido."
            );
        }

        return rolSolicitado;
    }

    @Override
    public String validarCodigoAcceso(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        String codigoLimpio = codigo.trim();

        if (codigoLimpio.equals(codigoAdmin)) {
            return "ADMIN";
        }

        if (codigoLimpio.equals(codigoTecnico)) {
            return "TECNICO";
        }

        return null;
    }

    private void validarDatos(UsuarioRegistroDTO dto) {

        if (dto == null) {
            throw new RuntimeException(
                    "No se recibieron los datos del registro."
            );
        }

        if (dto.getNombres() == null
                || dto.getNombres().trim().length() < 3) {

            throw new RuntimeException(
                    "Los nombres deben tener al menos 3 caracteres."
            );
        }

        if (dto.getApellidos() == null
                || dto.getApellidos().trim().length() < 3) {

            throw new RuntimeException(
                    "Los apellidos deben tener al menos 3 caracteres."
            );
        }

        if (dto.getCorreo() == null
                || dto.getCorreo().isBlank()
                || !dto.getCorreo().contains("@")) {

            throw new RuntimeException(
                    "Ingrese un correo válido."
            );
        }

        if (dto.getTelefono() == null
                || !PATRON_TELEFONO
                        .matcher(dto.getTelefono().trim())
                        .matches()) {

            throw new RuntimeException(
                    "El teléfono debe contener exactamente 9 números."
            );
        }

        if (dto.getPassword() == null
                || !PATRON_PASSWORD
                        .matcher(dto.getPassword())
                        .matches()) {

            throw new RuntimeException(
                    "La contraseña debe tener mínimo 8 caracteres, "
                    + "una mayúscula, una minúscula, un número "
                    + "y un carácter especial."
            );
        }

        if (dto.getConfirmarPassword() == null
                || !dto.getPassword()
                        .equals(dto.getConfirmarPassword())) {

            throw new RuntimeException(
                    "Las contraseñas no coinciden."
            );
        }
    }
}