package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.model.Curso;
import com.mycompany.ad_tema3.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    // =========================================================
    // LISTAR / BUSCAR (GET)
    // =========================================================
    @GetMapping({"", "/buscar"})
    public String listarOBuscar(@ModelAttribute("filtroCurso") FiltroCurso filtro,
                                Model model) {

        List<Curso> cursos = cursoService.buscar(filtro);

        model.addAttribute("filtroEstudiante", new FiltroEstudiante());
        model.addAttribute("filtroCurso", filtro);
        model.addAttribute("filtroMatricula", new FiltroMatricula());

        model.addAttribute("listaCursos", cursos);
        model.addAttribute("listaEstudiantes", Collections.emptyList());
        model.addAttribute("listaMatriculas", Collections.emptyList());

        model.addAttribute("activeTab", "cursos");

        return "index";
    }

    // =========================================================
    // BUSCAR (POST) -> delega al GET
    // =========================================================
    @PostMapping("/buscar")
    public String buscarPost(@ModelAttribute("filtroCurso") FiltroCurso filtro,
                             Model model) {
        return listarOBuscar(filtro, model);
    }

    // =========================================================
    // LIMPIAR FILTROS
    // =========================================================
    @GetMapping("/limpiar")
    public String limpiarFiltros() {
        return "redirect:/?tab=cursos";
    }

    // =========================================================
    // NUEVO
    // =========================================================
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Curso curso = new Curso();
        curso.setActivo(true);

        model.addAttribute("curso", curso);
        model.addAttribute("modo", "nuevo");
        return "curso-form";
    }

    // =========================================================
    // EDITAR
    // =========================================================
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id,
                                          Model model,
                                          RedirectAttributes redirectAttrs) {

        Optional<Curso> opt = cursoService.buscarPorId(id);
        if (opt.isEmpty()) {
            redirectAttrs.addFlashAttribute("mensajeError",
                    "No se ha encontrado el curso con id " + id);
            return "redirect:/?tab=cursos";
        }

        model.addAttribute("curso", opt.get());
        model.addAttribute("modo", "editar");
        return "curso-form";
    }

    // =========================================================
    // GUARDAR
    // =========================================================
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("curso") Curso curso,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttrs) {

        // Bean Validation
        if (bindingResult.hasErrors()) {
            model.addAttribute("modo",
                    (curso.getIdCurso() == null) ? "nuevo" : "editar");
            return "curso-form";
        }

        try {
            cursoService.guardar(curso);
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("modo",
                    (curso.getIdCurso() == null) ? "nuevo" : "editar");
            model.addAttribute("errorGlobal",
                    "No se ha podido guardar el curso. " +
                    "Es posible que ya exista otro curso con el mismo código u otros datos duplicados.");
            return "curso-form";
        }

        redirectAttrs.addFlashAttribute("mensajeExito",
                "Curso guardado correctamente.");
        return "redirect:/?tab=cursos";
    }

    // =========================================================
    // ELIMINAR
    // =========================================================

    @GetMapping("/eliminar/{id}")
    public String eliminarUno(@PathVariable("id") Long id,
                              RedirectAttributes redirectAttrs) {
        cursoService.eliminarPorId(id);
        redirectAttrs.addFlashAttribute("mensajeExito",
                "Curso eliminado correctamente.");
        return "redirect:/?tab=cursos";
    }

    @PostMapping("/eliminar-multiples")
    public String eliminarVarios(@RequestParam(value = "idsSeleccionados", required = false) List<Long> ids,
                                 RedirectAttributes redirectAttrs) {

        if (ids == null || ids.isEmpty()) {
            redirectAttrs.addFlashAttribute("mensajeError",
                    "No se ha seleccionado ningún curso para eliminar.");
        } else {
            cursoService.eliminarVarios(ids);
            redirectAttrs.addFlashAttribute("mensajeExito",
                    "Se han eliminado " + ids.size() + " cursos.");
        }

        return "redirect:/?tab=cursos";
    }
}
