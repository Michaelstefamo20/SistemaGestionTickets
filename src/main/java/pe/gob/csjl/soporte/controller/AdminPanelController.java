package pe.gob.csjl.soporte.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import pe.gob.csjl.soporte.model.Equipo;
import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.AreaRepository;
import pe.gob.csjl.soporte.repository.CategoriaRepository;
import pe.gob.csjl.soporte.repository.EquipoRepository;
import pe.gob.csjl.soporte.repository.EstadoTicketRepository;
import pe.gob.csjl.soporte.repository.PrioridadRepository;
import pe.gob.csjl.soporte.repository.RolRepository;
import pe.gob.csjl.soporte.repository.TicketRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class AdminPanelController {

    private final UsuarioRepository usuarioRepository;
    private final TicketRepository ticketRepository;
    private final EquipoRepository equipoRepository;
    private final RolRepository rolRepository;
    private final AreaRepository areaRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrioridadRepository prioridadRepository;
    private final EstadoTicketRepository estadoTicketRepository;

    public AdminPanelController(
            UsuarioRepository usuarioRepository,
            TicketRepository ticketRepository,
            EquipoRepository equipoRepository,
            RolRepository rolRepository,
            AreaRepository areaRepository,
            CategoriaRepository categoriaRepository,
            PrioridadRepository prioridadRepository,
            EstadoTicketRepository estadoTicketRepository) {

        this.usuarioRepository = usuarioRepository;
        this.ticketRepository = ticketRepository;
        this.equipoRepository = equipoRepository;
        this.rolRepository = rolRepository;
        this.areaRepository = areaRepository;
        this.categoriaRepository = categoriaRepository;
        this.prioridadRepository = prioridadRepository;
        this.estadoTicketRepository = estadoTicketRepository;
    }

    // ==========================
    // USUARIOS
    // ==========================

    @GetMapping("/admin/panel/usuarios")
    public String usuarios(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioRepository.findAll()
        );

        return "admin/fragments/usuarios-panel";
    }

    @GetMapping("/admin/panel/usuarios/nuevo")
    public String nuevoUsuario(Model model) {

        Usuario usuario = new Usuario();

        usuario.setEstado(true);

        model.addAttribute("usuario", usuario);

        cargarCombosUsuario(model);

        return "admin/fragments/usuario-form-panel";
    }

    @GetMapping("/admin/panel/usuarios/editar/{id}")
    public String editarUsuario(
            @PathVariable Long id,
            Model model) {

        Usuario usuario = usuarioRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado."
                        )
                );

        model.addAttribute("usuario", usuario);

        cargarCombosUsuario(model);

        return "admin/fragments/usuario-form-panel";
    }

    // ==========================
    // TICKETS
    // ==========================

    @GetMapping("/admin/panel/tickets")
    public String tickets(Model model) {

        model.addAttribute(
                "tickets",
                ticketRepository.findAll()
        );

        return "admin/fragments/tickets-panel";
    }

    @GetMapping("/admin/panel/tickets/nuevo")
    public String nuevoTicket(Model model) {

        model.addAttribute(
                "ticket",
                new Ticket()
        );

        cargarCombosTicket(model);

        return "admin/fragments/ticket-form-panel";
    }

    @GetMapping("/admin/panel/tickets/editar/{id}")
    public String editarTicket(
            @PathVariable Long id,
            Model model) {

        Ticket ticket = ticketRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ticket no encontrado."
                        )
                );

        model.addAttribute("ticket", ticket);

        cargarCombosTicket(model);

        return "admin/fragments/ticket-form-panel";
    }

    // ==========================
    // EQUIPOS
    // ==========================

    @GetMapping("/admin/panel/equipos")
    public String equipos(Model model) {

        model.addAttribute(
                "equipos",
                equipoRepository.findAll()
        );

        return "admin/fragments/equipos-panel";
    }

    @GetMapping("/admin/panel/equipos/nuevo")
    public String nuevoEquipo(Model model) {

        Equipo equipo = new Equipo();

        equipo.setEstado("OPERATIVO");

        model.addAttribute("equipo", equipo);

        return "admin/fragments/equipo-form-panel";
    }

    @GetMapping("/admin/panel/equipos/editar/{id}")
    public String editarEquipo(
            @PathVariable Long id,
            Model model) {

        Equipo equipo = equipoRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Equipo no encontrado."
                        )
                );

        model.addAttribute("equipo", equipo);

        return "admin/fragments/equipo-form-panel";
    }

    // ==========================
    // REPORTES Y CONFIGURACIÓN
    // ==========================

    @GetMapping("/admin/panel/reportes")
    public String reportes() {

        return "admin/fragments/reportes-panel";
    }

    @GetMapping("/admin/panel/configuracion")
    public String configuracion(Model model) {

        model.addAttribute(
                "roles",
                rolRepository.findAll()
        );

        model.addAttribute(
                "areas",
                areaRepository.findAll()
        );

        return "admin/fragments/configuracion-panel";
    }

    private void cargarCombosUsuario(Model model) {

        model.addAttribute(
                "roles",
                rolRepository.findAll()
        );

        model.addAttribute(
                "areas",
                areaRepository.findAll()
        );
    }

    private void cargarCombosTicket(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioRepository.findAll()
        );

        model.addAttribute(
                "categorias",
                categoriaRepository.findAll()
        );

        model.addAttribute(
                "prioridades",
                prioridadRepository.findAll()
        );

        model.addAttribute(
                "estados",
                estadoTicketRepository.findAll()
        );

        model.addAttribute(
                "equipos",
                equipoRepository.findAll()
        );
    }
}