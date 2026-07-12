package pe.gob.csjl.soporte.controller;

import java.security.Principal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.EquipoRepository;
import pe.gob.csjl.soporte.repository.TicketRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class DashboardController {

    private final UsuarioRepository usuarioRepository;
    private final TicketRepository ticketRepository;
    private final EquipoRepository equipoRepository;

    public DashboardController(
            UsuarioRepository usuarioRepository,
            TicketRepository ticketRepository,
            EquipoRepository equipoRepository) {

        this.usuarioRepository = usuarioRepository;
        this.ticketRepository = ticketRepository;
        this.equipoRepository = equipoRepository;
    }

    /*
     * Distribuye al usuario según su rol.
     */
    @GetMapping("/dashboard")
    public String redirigirPorRol(
            Authentication authentication) {

        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN")
                );

        boolean tecnico = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_TECNICO")
                );

        if (admin) {
            return "redirect:/admin/dashboard";
        }

        if (tecnico) {
            return "redirect:/tecnico/dashboard";
        }

        return "redirect:/usuario/dashboard";
    }

    /*
     * Dashboard del administrador.
     */
    @GetMapping("/admin/dashboard")
    public String dashboardAdministrador(
            Model model,
            Principal principal) {

        cargarUsuarioLogueado(model, principal);

        model.addAttribute(
                "totalUsuarios",
                usuarioRepository.count()
        );

        model.addAttribute(
                "totalTickets",
                ticketRepository.count()
        );

        model.addAttribute(
                "totalTecnicos",
                usuarioRepository.countByRolNombre("TECNICO")
        );

        model.addAttribute(
                "totalEquipos",
                equipoRepository.count()
        );

        model.addAttribute(
                "tickets",
                ticketRepository.findAll()
        );

        return "admin/dashboard";
    }

    /*
     * Dashboard del técnico.
     */
    @GetMapping("/tecnico/dashboard")
    public String dashboardTecnico(
            Model model,
            Principal principal) {

        cargarUsuarioLogueado(model, principal);

        model.addAttribute(
                "totalTickets",
                ticketRepository.count()
        );

        model.addAttribute(
                "totalEquipos",
                equipoRepository.count()
        );

        model.addAttribute(
                "tickets",
                ticketRepository.findAll()
        );

        return "tecnico/dashboard";
    }

    /*
     * Dashboard del usuario normal.
     */
   

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "auth/acceso-denegado";
    }

    private void cargarUsuarioLogueado(
            Model model,
            Principal principal) {

        if (principal == null) {
            return;
        }

        Usuario usuario = usuarioRepository
                .findByCorreo(principal.getName())
                .orElse(null);

        model.addAttribute("usuarioLogueado", usuario);
    }
}