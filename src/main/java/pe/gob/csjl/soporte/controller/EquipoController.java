package pe.gob.csjl.soporte.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import pe.gob.csjl.soporte.model.Equipo;
import pe.gob.csjl.soporte.repository.EquipoRepository;

@Controller
public class EquipoController {

    private final EquipoRepository equipoRepository;

    public EquipoController(EquipoRepository equipoRepository) {
        this.equipoRepository = equipoRepository;
    }

    @GetMapping("/admin/equipos")
    public String listarEquipos(Model model) {
        model.addAttribute("equipos", equipoRepository.findAll());
        return "admin/equipos";
    }

    @GetMapping("/admin/equipos/nuevo")
    public String nuevoEquipo(Model model) {
        model.addAttribute("equipo", new Equipo());
        return "admin/equipo-form";
    }

    @PostMapping("/admin/equipos/guardar")
    public String guardarEquipo(@ModelAttribute Equipo equipo) {
        equipoRepository.save(equipo);
        return "redirect:/admin/equipos";
    }

    @GetMapping("/admin/equipos/editar/{id}")
    public String editarEquipo(@PathVariable Long id, Model model) {
        Equipo equipo = equipoRepository.findById(id).orElseThrow();
        model.addAttribute("equipo", equipo);
        return "admin/equipo-form";
    }

    @GetMapping("/admin/equipos/eliminar/{id}")
    public String eliminarEquipo(@PathVariable Long id) {
        equipoRepository.deleteById(id);
        return "redirect:/admin/equipos";
    }
}