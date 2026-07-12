package pe.gob.csjl.soporte.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.gob.csjl.soporte.model.Comentario;
import pe.gob.csjl.soporte.model.EstadoTicket;
import pe.gob.csjl.soporte.model.HistorialTicket;
import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.CategoriaRepository;
import pe.gob.csjl.soporte.repository.ComentarioRepository;
import pe.gob.csjl.soporte.repository.EquipoRepository;
import pe.gob.csjl.soporte.repository.EstadoTicketRepository;
import pe.gob.csjl.soporte.repository.HistorialTicketRepository;
import pe.gob.csjl.soporte.repository.PrioridadRepository;
import pe.gob.csjl.soporte.repository.TicketRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class UsuarioTicketController {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrioridadRepository prioridadRepository;
    private final EstadoTicketRepository estadoTicketRepository;
    private final EquipoRepository equipoRepository;
    private final ComentarioRepository comentarioRepository;
    private final HistorialTicketRepository historialTicketRepository;

    public UsuarioTicketController(
            TicketRepository ticketRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            PrioridadRepository prioridadRepository,
            EstadoTicketRepository estadoTicketRepository,
            EquipoRepository equipoRepository,
            ComentarioRepository comentarioRepository,
            HistorialTicketRepository historialTicketRepository) {

        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.prioridadRepository = prioridadRepository;
        this.estadoTicketRepository = estadoTicketRepository;
        this.equipoRepository = equipoRepository;
        this.comentarioRepository = comentarioRepository;
        this.historialTicketRepository = historialTicketRepository;
    }

    @GetMapping("/usuario/dashboard")
    public String dashboardUsuario(
            Model model,
            Principal principal) {

        Usuario usuario = obtenerUsuario(principal);

        List<Ticket> tickets =
                ticketRepository
                        .findByUsuarioCorreoOrderByFechaCreacionDesc(
                                usuario.getCorreo()
                        );

        model.addAttribute("usuarioLogueado", usuario);

        model.addAttribute(
                "totalTickets",
                ticketRepository.countByUsuarioCorreo(
                        usuario.getCorreo()
                )
        );

        model.addAttribute(
                "ticketsAbiertos",
                ticketRepository
                        .countByUsuarioCorreoAndEstadoNombre(
                                usuario.getCorreo(),
                                "ABIERTO"
                        )
        );

        model.addAttribute(
                "ticketsProceso",
                ticketRepository
                        .countByUsuarioCorreoAndEstadoNombre(
                                usuario.getCorreo(),
                                "EN_PROCESO"
                        )
        );

        long resueltos =
                ticketRepository
                        .countByUsuarioCorreoAndEstadoNombre(
                                usuario.getCorreo(),
                                "RESUELTO"
                        )
                +
                ticketRepository
                        .countByUsuarioCorreoAndEstadoNombre(
                                usuario.getCorreo(),
                                "CERRADO"
                        );

        model.addAttribute("ticketsResueltos", resueltos);

        model.addAttribute(
                "ticketsRecientes",
                tickets.stream()
                        .limit(5)
                        .toList()
        );

        return "usuario/dashboard";
    }

    @GetMapping("/usuario/tickets")
    public String misTickets(
            Model model,
            Principal principal) {

        Usuario usuario = obtenerUsuario(principal);

        model.addAttribute("usuarioLogueado", usuario);

        model.addAttribute(
                "tickets",
                ticketRepository
                        .findByUsuarioCorreoOrderByFechaCreacionDesc(
                                usuario.getCorreo()
                        )
        );

        return "usuario/mis-tickets";
    }

    @GetMapping("/usuario/tickets/nuevo")
    public String nuevoTicket(
            Model model,
            Principal principal) {

        model.addAttribute(
                "usuarioLogueado",
                obtenerUsuario(principal)
        );

        model.addAttribute("ticket", new Ticket());

        cargarCombos(model);

        return "usuario/ticket-form";
    }

    @PostMapping("/usuario/tickets/guardar")
    public String guardarTicket(
            @ModelAttribute("ticket") Ticket ticket,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario = obtenerUsuario(principal);

            validarTicket(ticket);

            EstadoTicket estadoAbierto =
                    estadoTicketRepository
                            .findByNombre("ABIERTO");

            if (estadoAbierto == null) {
                throw new RuntimeException(
                        "No existe el estado ABIERTO."
                );
            }

            ticket.setId(null);
            ticket.setCodigo(null);
            ticket.setUsuario(usuario);
            ticket.setTecnico(null);
            ticket.setEstado(estadoAbierto);
            ticket.setFechaCreacion(LocalDateTime.now());
            ticket.setFechaCierre(null);

            Ticket guardado =
                    ticketRepository.save(ticket);

            guardado.setCodigo(
                    "TK-2026-"
                    + String.format(
                            "%03d",
                            guardado.getId()
                    )
            );

            ticketRepository.save(guardado);

            HistorialTicket historial =
                    new HistorialTicket();

            historial.setTicket(guardado);
            historial.setEstadoAnterior(null);
            historial.setEstadoNuevo("ABIERTO");
            historial.setObservacion(
                    "Ticket creado por el usuario."
            );

            historialTicketRepository.save(historial);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ticket registrado correctamente con el código "
                    + guardado.getCodigo()
                    + "."
            );

            return "redirect:/usuario/tickets";

        } catch (RuntimeException e) {

            model.addAttribute(
                    "usuarioLogueado",
                    obtenerUsuario(principal)
            );

            model.addAttribute("ticket", ticket);
            model.addAttribute("error", e.getMessage());

            cargarCombos(model);

            return "usuario/ticket-form";
        }
    }

    @GetMapping("/usuario/tickets/{id}")
    public String detalleTicket(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        Usuario usuario = obtenerUsuario(principal);

        Ticket ticket =
                obtenerTicketDelUsuario(
                        id,
                        usuario.getCorreo()
                );

        model.addAttribute("usuarioLogueado", usuario);
        model.addAttribute("ticket", ticket);

        model.addAttribute(
                "comentarios",
                comentarioRepository
                        .findByTicketIdOrderByFechaAsc(id)
        );

        model.addAttribute(
                "historial",
                historialTicketRepository
                        .findByTicketIdOrderByFechaAsc(id)
        );

        model.addAttribute(
                "nuevoComentario",
                new Comentario()
        );

        return "usuario/ticket-detalle";
    }

    @PostMapping("/usuario/tickets/{id}/comentarios")
    public String agregarComentario(
            @PathVariable Long id,
            @ModelAttribute("nuevoComentario")
            Comentario nuevoComentario,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = obtenerUsuario(principal);

        Ticket ticket =
                obtenerTicketDelUsuario(
                        id,
                        usuario.getCorreo()
                );

        String texto = nuevoComentario.getComentario();

        if (texto == null
                || texto.trim().length() < 3) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El comentario debe tener al menos 3 caracteres."
            );

            return "redirect:/usuario/tickets/" + id;
        }

        if (texto.trim().length() > 1000) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El comentario no puede superar los 1000 caracteres."
            );

            return "redirect:/usuario/tickets/" + id;
        }

        Comentario comentario = new Comentario();

        comentario.setComentario(texto.trim());
        comentario.setUsuario(usuario);
        comentario.setTicket(ticket);

        comentarioRepository.save(comentario);

        redirectAttributes.addFlashAttribute(
                "success",
                "Comentario agregado correctamente."
        );

        return "redirect:/usuario/tickets/" + id;
    }

    private Ticket obtenerTicketDelUsuario(
            Long id,
            String correo) {

        return ticketRepository
                .findByIdAndUsuarioCorreo(id, correo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ticket no encontrado o sin autorización."
                        )
                );
    }

    private Usuario obtenerUsuario(
            Principal principal) {

        if (principal == null) {
            throw new RuntimeException(
                    "No existe una sesión activa."
            );
        }

        return usuarioRepository
                .findByCorreo(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado."
                        )
                );
    }

    private void cargarCombos(Model model) {

        model.addAttribute(
                "categorias",
                categoriaRepository.findAll()
        );

        model.addAttribute(
                "prioridades",
                prioridadRepository.findAll()
        );

        model.addAttribute(
                "equipos",
                equipoRepository.findAll()
        );
    }

    private void validarTicket(Ticket ticket) {

        if (ticket.getTitulo() == null
                || ticket.getTitulo()
                        .trim()
                        .length() < 5) {

            throw new RuntimeException(
                    "El título debe tener al menos 5 caracteres."
            );
        }

        if (ticket.getDescripcion() == null
                || ticket.getDescripcion()
                        .trim()
                        .length() < 10) {

            throw new RuntimeException(
                    "La descripción debe tener al menos 10 caracteres."
            );
        }

        if (ticket.getCategoria() == null
                || ticket.getCategoria().getId() == null) {

            throw new RuntimeException(
                    "Debe seleccionar una categoría."
            );
        }

        if (ticket.getPrioridad() == null
                || ticket.getPrioridad().getId() == null) {

            throw new RuntimeException(
                    "Debe seleccionar una prioridad."
            );
        }
    }
}