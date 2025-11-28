package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.model.Matricula;
import com.mycompany.ad_tema3.service.MatriculaService;
import com.mycompany.ad_tema3.service.EstudianteService;
import com.mycompany.ad_tema3.service.CursoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final EstudianteService estudianteService;
    private final CursoService cursoService;

    public MatriculaController(MatriculaService matriculaService,
                               EstudianteService estudianteService,
                               CursoService cursoService) {
        this.matriculaService = matriculaService;
        this.estudianteService = estudianteService;
        this.cursoService = cursoService;
    }

    @GetMapping("/nueva")
    public String nuevaMatricula(Model model) {
        Matricula m = new Matricula();
        model.addAttribute("matricula", m);
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "matricula-form";
    }

    @GetMapping("/editar/{id}")
    public String editarMatricula(@PathVariable Long id, Model model, RedirectAttributes redirectAttrs) {
        Matricula m = matriculaService.buscarPorId(id).orElse(null);
        if (m == null) {
            redirectAttrs.addFlashAttribute("mensajeError", "La matrícula con id " + id + " no existe.");
            return "redirect:/?tab=matriculas";
        }
        model.addAttribute("matricula", m);
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "matricula-form";
    }

    @PostMapping("/guardar")
    public String guardarMatricula(@ModelAttribute("matricula") Matricula matricula,
                                   RedirectAttributes redirectAttrs) {

        matriculaService.guardar(matricula);
        redirectAttrs.addFlashAttribute("mensajeExito", "Matrícula guardada correctamente.");
        return "redirect:/?tab=matriculas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarMatricula(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        matriculaService.eliminarPorId(id);
        redirectAttrs.addFlashAttribute("mensajeExito", "Matrícula eliminada correctamente.");
        return "redirect:/?tab=matriculas";
    }

    @PostMapping("/eliminar-multiples")
    public String eliminarMultiples(@RequestParam(value = "idsSeleccionados", required = false) Long[] ids,
                                    RedirectAttributes redirectAttrs) {
        if (ids != null && ids.length > 0) {
            matriculaService.eliminarVarios(ids);
            redirectAttrs.addFlashAttribute("mensajeExito", "Matrículas eliminadas correctamente.");
        } else {
            redirectAttrs.addFlashAttribute("mensajeError", "No hay matrículas seleccionadas para eliminar.");
        }
        return "redirect:/?tab=matriculas";
    }
}
