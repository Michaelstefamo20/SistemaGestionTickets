package pe.gob.csjl.soporte.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.gob.csjl.soporte.dto.UsuarioRegistroDTO;
import pe.gob.csjl.soporte.service.UsuarioService;

@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String mostrarFormulario(Model model) {

        if (!model.containsAttribute("usuario")) {
            model.addAttribute(
                    "usuario",
                    new UsuarioRegistroDTO()
            );
        }

        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @ModelAttribute("usuario") UsuarioRegistroDTO dto,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            usuarioService.registrarUsuario(dto);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Cuenta creada correctamente. Ya puede iniciar sesión."
            );

            return "redirect:/login";

        } catch (RuntimeException e) {

            model.addAttribute("usuario", dto);
            model.addAttribute("error", e.getMessage());

            return "auth/registro";
        }
    }

    @PostMapping("/registro/validar-codigo")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validarCodigo(
            @RequestParam("codigo") String codigo) {

        Map<String, Object> respuesta = new HashMap<>();

        try {

            String rol = usuarioService.validarCodigoAcceso(codigo);

            if (rol == null) {

                respuesta.put("valido", false);
                respuesta.put(
                        "mensaje",
                        "Código de autorización incorrecto."
                );

                return ResponseEntity.ok(respuesta);
            }

            respuesta.put("valido", true);
            respuesta.put("rol", rol);
            respuesta.put(
                    "mensaje",
                    "Código válido para el rol " + rol + "."
            );

            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {

            respuesta.put("valido", false);
            respuesta.put(
                    "mensaje",
                    "No se pudo validar el código."
            );

            return ResponseEntity.ok(respuesta);
        }
    }
}