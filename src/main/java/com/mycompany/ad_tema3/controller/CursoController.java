package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.model.Curso;
import com.mycompany.ad_tema3.service.CursoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping("/nuevo")
    public String nuevoCurso(Model model) {
        model.addAttribute("curso", new Curso());
        return "curso-form";
    }

    @GetMapping("/editar/{id}")
    public String editarCurso(@PathVariable Long id, Model model, RedirectAttributes redirectAttrs) {
        Curso c = cursoService.buscarPorId(id).orElse(null);
        if (c == null) {
            redirectAttrs.addFlashAttribute("mensajeError", "El curso con id " + id + " no existe.");
            return "redirect:/?tab=cursos";
        }
        model.addAttribute("curso", c);
        return "curso-form";
    }

    @PostMapping("/guardar")
    public String guardarCurso(@ModelAttribute("curso") Curso curso,
                               RedirectAttributes redirectAttrs) {

        cursoService.guardar(curso);
        redirectAttrs.addFlashAttribute("mensajeExito", "Curso guardado correctamente.");
        return "redirect:/?tab=cursos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCurso(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        cursoService.eliminarPorId(id);
        redirectAttrs.addFlashAttribute("mensajeExito", "Curso eliminado correctamente.");
        return "redirect:/?tab=cursos";
    }

    @PostMapping("/eliminar-multiples")
    public String eliminarMultiples(@RequestParam(value = "idsSeleccionados", required = false) Long[] ids,
                                    RedirectAttributes redirectAttrs) {
        if (ids != null && ids.length > 0) {
            cursoService.eliminarVarios(ids);
            redirectAttrs.addFlashAttribute("mensajeExito", "Cursos eliminados correctamente.");
        } else {
            redirectAttrs.addFlashAttribute("mensajeError", "No hay cursos seleccionados para eliminar.");
        }
        return "redirect:/?tab=cursos";
    }
}
