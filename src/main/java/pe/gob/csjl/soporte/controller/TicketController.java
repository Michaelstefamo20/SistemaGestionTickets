package pe.gob.csjl.soporte.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.repository.CategoriaRepository;
import pe.gob.csjl.soporte.repository.EstadoTicketRepository;
import pe.gob.csjl.soporte.repository.PrioridadRepository;
import pe.gob.csjl.soporte.repository.TicketRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class TicketController {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrioridadRepository prioridadRepository;
    private final EstadoTicketRepository estadoTicketRepository;

    public TicketController(
            TicketRepository ticketRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            PrioridadRepository prioridadRepository,
            EstadoTicketRepository estadoTicketRepository) {

        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.prioridadRepository = prioridadRepository;
        this.estadoTicketRepository = estadoTicketRepository;
    }

    @GetMapping("/admin/tickets")
    public String listarTickets(Model model) {

        model.addAttribute("tickets", ticketRepository.findAll());

        return "admin/tickets";
    }

    @GetMapping("/admin/tickets/nuevo")
    public String nuevoTicket(Model model) {

        model.addAttribute("ticket", new Ticket());

        cargarCombos(model);

        return "admin/ticket-form";
    }

    @PostMapping("/admin/tickets/guardar")
    public String guardarTicket(
            @ModelAttribute Ticket ticket,
            RedirectAttributes redirectAttributes) {

        ticketRepository.save(ticket);

        redirectAttributes.addFlashAttribute(
                "success",
                "Ticket guardado correctamente."
        );

        return "redirect:/admin/tickets";
    }

    @GetMapping("/admin/tickets/editar/{id}")
    public String editarTicket(@PathVariable Long id, Model model) {

        Ticket ticket = ticketRepository.findById(id).orElseThrow();

        model.addAttribute("ticket", ticket);

        cargarCombos(model);

        return "admin/ticket-form";
    }

    @GetMapping("/admin/tickets/eliminar/{id}")
    public String eliminarTicket(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        ticketRepository.deleteById(id);

        redirectAttributes.addFlashAttribute(
                "success",
                "Ticket eliminado correctamente."
        );

        return "redirect:/admin/tickets";
    }

    private void cargarCombos(Model model){

        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("categorias", categoriaRepository.findAll());
        model.addAttribute("prioridades", prioridadRepository.findAll());
        model.addAttribute("estados", estadoTicketRepository.findAll());

    }

}