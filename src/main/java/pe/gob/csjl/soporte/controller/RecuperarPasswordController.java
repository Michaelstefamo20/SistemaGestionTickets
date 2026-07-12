package pe.gob.csjl.soporte.controller;

import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.gob.csjl.soporte.dto.RecuperarPasswordDTO;
import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class RecuperarPasswordController {

    private static final Pattern PATRON_PASSWORD = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)"
            + "(?=.*[@$!%*?&#._-])\\S{8,}$"
    );

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RecuperarPasswordController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/recuperar")
    public String mostrarFormulario(Model model) {

        if (!model.containsAttribute("recuperacion")) {
            model.addAttribute(
                    "recuperacion",
                    new RecuperarPasswordDTO()
            );
        }

        return "auth/recuperar";
    }

    @PostMapping("/recuperar")
    public String recuperarPassword(
            @ModelAttribute("recuperacion")
            RecuperarPasswordDTO dto,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            validarDatos(dto);

            String correo = dto.getCorreo()
                    .trim()
                    .toLowerCase();

            Usuario usuario = usuarioRepository
                    .findByCorreo(correo)
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "No se pudo procesar la solicitud."
                            )
                    );

            usuario.setPassword(
                    passwordEncoder.encode(
                            dto.getNuevaPassword()
                    )
            );

            usuarioRepository.save(usuario);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "La contraseña fue actualizada correctamente."
            );

            return "redirect:/login";

        } catch (RuntimeException e) {

            model.addAttribute(
                    "recuperacion",
                    dto
            );

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            return "auth/recuperar";
        }
    }

    private void validarDatos(RecuperarPasswordDTO dto) {

        if (dto.getCorreo() == null
                || dto.getCorreo().isBlank()
                || !dto.getCorreo().contains("@")) {

            throw new RuntimeException(
                    "Ingrese un correo válido."
            );
        }

        if (dto.getNuevaPassword() == null
                || !PATRON_PASSWORD
                        .matcher(dto.getNuevaPassword())
                        .matches()) {

            throw new RuntimeException(
                    "La contraseña debe tener mínimo 8 caracteres, "
                    + "una mayúscula, una minúscula, un número "
                    + "y un carácter especial."
            );
        }

        if (dto.getConfirmarPassword() == null
                || !dto.getNuevaPassword()
                        .equals(dto.getConfirmarPassword())) {

            throw new RuntimeException(
                    "Las contraseñas no coinciden."
            );
        }
    }
}