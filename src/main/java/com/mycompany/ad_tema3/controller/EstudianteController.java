package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.model.Estudiante;
import com.mycompany.ad_tema3.service.EstudianteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    // --- Alta ---
    @GetMapping("/nuevo")
    public String nuevoEstudiante(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        return "estudiante-form";
    }

    // --- Editar ---
    @GetMapping("/editar/{id}")
    public String editarEstudiante(@PathVariable Long id, Model model, RedirectAttributes redirectAttrs) {
        Estudiante est = estudianteService.buscarPorId(id).orElse(null);

        if (est == null) {
            redirectAttrs.addFlashAttribute("mensajeError", "El estudiante con id " + id + " no existe.");
            return "redirect:/?tab=estudiantes";
        }

        model.addAttribute("estudiante", est);
        return "estudiante-form";
    }

    // --- Guardar (alta o edición) ---
    @PostMapping("/guardar")
    public String guardarEstudiante(@ModelAttribute("estudiante") Estudiante estudiante,
                                    RedirectAttributes redirectAttrs) {

        // Si estudiante.getId() != null -> JPA hará UPDATE
        // Si es null -> INSERT
        estudianteService.guardar(estudiante);

        redirectAttrs.addFlashAttribute("mensajeExito", "Estudiante guardado correctamente.");
        return "redirect:/?tab=estudiantes";
    }

    // --- Eliminar 1 ---
    @GetMapping("/eliminar/{id}")
    public String eliminarEstudiante(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        estudianteService.eliminarPorId(id);
        redirectAttrs.addFlashAttribute("mensajeExito", "Estudiante eliminado correctamente.");
        return "redirect:/?tab=estudiantes";
    }

    // --- Eliminar múltiples ---
    @PostMapping("/eliminar-multiples")
    public String eliminarMultiples(@RequestParam(value = "idsSeleccionados", required = false) Long[] ids,
                                    RedirectAttributes redirectAttrs) {
        if (ids != null && ids.length > 0) {
            estudianteService.eliminarVarios(ids);
            redirectAttrs.addFlashAttribute("mensajeExito", "Estudiantes eliminados correctamente.");
        } else {
            redirectAttrs.addFlashAttribute("mensajeError", "No hay estudiantes seleccionados para eliminar.");
        }
        return "redirect:/?tab=estudiantes";
    }
}
