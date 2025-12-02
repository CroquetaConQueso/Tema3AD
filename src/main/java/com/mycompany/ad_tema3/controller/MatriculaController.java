package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.model.Curso;
import com.mycompany.ad_tema3.model.Estudiante;
import com.mycompany.ad_tema3.model.Matricula;
import com.mycompany.ad_tema3.service.CursoService;
import com.mycompany.ad_tema3.service.EstudianteService;
import com.mycompany.ad_tema3.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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

    // ======================= LISTAR / BUSCAR (GET) =======================

    @GetMapping({"", "/buscar"})
    public String listarOModFiltrar(@ModelAttribute("filtroMatricula") FiltroMatricula filtro,
                                    Model model) {

        List<Matricula> lista = matriculaService.buscar(filtro);

        model.addAttribute("activeTab", "matriculas");
        model.addAttribute("filtroMatricula", filtro);

        model.addAttribute("listaMatriculas", lista);
        model.addAttribute("listaEstudiantes", Collections.emptyList());
        model.addAttribute("listaCursos", Collections.emptyList());

        return "index";
    }

    // ======================= BUSCAR (POST) -> delega ======================

    @PostMapping("/buscar")
    public String buscarPost(@ModelAttribute("filtroMatricula") FiltroMatricula filtro,
                             Model model) {
        return listarOModFiltrar(filtro, model);
    }

    @GetMapping("/limpiar")
    public String limpiarFiltros() {
        return "redirect:/?tab=matriculas";
    }

    // ======================= NUEVA / EDITAR ========================

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Matricula matricula = new Matricula();
        matricula.setActivo(true);
        matricula.setPagado(false);
        if (matricula.getFechaMatricula() == null) {
            matricula.setFechaMatricula(LocalDate.now());
        }

        cargarListasEstudiantesYCursos(model);
        model.addAttribute("matricula", matricula);
        model.addAttribute("modo", "nuevo");
        return "matricula-form";
    }

    @GetMapping("/nueva")
    public String aliasNueva() {
        return "redirect:/matriculas/nuevo";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Long id,
                                          Model model,
                                          RedirectAttributes redirectAttrs) {
        Optional<Matricula> optMatricula = matriculaService.buscarPorId(id);
        if (optMatricula.isEmpty()) {
            redirectAttrs.addFlashAttribute("mensajeError",
                    "No se ha encontrado la matrícula con id " + id);
            return "redirect:/?tab=matriculas";
        }

        cargarListasEstudiantesYCursos(model);
        model.addAttribute("matricula", optMatricula.get());
        model.addAttribute("modo", "editar");
        return "matricula-form";
    }

    // ======================= GUARDAR ===============================

    @PostMapping("/guardar")
    public String guardarMatricula(
            @Valid @ModelAttribute("matricula") Matricula matricula,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (bindingResult.hasErrors()) {
            cargarListasEstudiantesYCursos(model);
            model.addAttribute("modo",
                    (matricula.getIdMatricula() == null) ? "nuevo" : "editar");
            return "matricula-form";
        }

        if (matricula.getFechaMatricula() == null) {
            matricula.setFechaMatricula(LocalDate.now());
        }

        try {
            matriculaService.guardar(matricula);
        } catch (DataIntegrityViolationException ex) {
            cargarListasEstudiantesYCursos(model);
            model.addAttribute("modo",
                    (matricula.getIdMatricula() == null) ? "nuevo" : "editar");
            model.addAttribute("errorGlobal",
                    "No se ha podido guardar la matrícula. " +
                    "Revisa estudiante, curso, forma de pago y posibles datos duplicados.");
            return "matricula-form";
        }

        redirectAttrs.addFlashAttribute("mensajeExito",
                "Matrícula guardada correctamente.");
        return "redirect:/?tab=matriculas";
    }

    // ======================= ELIMINAR ==============================

    @GetMapping("/eliminar/{id}")
    public String eliminarMatricula(@PathVariable("id") Long id,
                                    RedirectAttributes redirectAttrs) {
        matriculaService.eliminarPorId(id);
        redirectAttrs.addFlashAttribute("mensajeExito",
                "Matrícula eliminada correctamente.");
        return "redirect:/?tab=matriculas";
    }

    @PostMapping("/eliminar-multiples")
    public String eliminarVarias(
            @RequestParam(value = "idsSeleccionados", required = false) List<Long> ids,
            RedirectAttributes redirectAttrs) {

        if (ids == null || ids.isEmpty()) {
            redirectAttrs.addFlashAttribute("mensajeError",
                    "No se ha seleccionado ninguna matrícula para eliminar.");
        } else {
            matriculaService.eliminarVarios(ids);
            redirectAttrs.addFlashAttribute("mensajeExito",
                    "Se han eliminado " + ids.size() + " matrículas.");
        }

        return "redirect:/?tab=matriculas";
    }

    // ======================= INSPECCIONAR ==========================

    @PostMapping("/inspeccionar")
    public String inspeccionarMatriculas(
            @RequestParam(value = "idsSeleccionados", required = false) List<Long> ids,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (ids == null || ids.isEmpty()) {
            redirectAttrs.addFlashAttribute("mensajeError",
                    "No se ha seleccionado ninguna matrícula para inspeccionar.");
            return "redirect:/?tab=matriculas";
        }

        List<Matricula> matriculasInspeccion = ids.stream()
                .map(matriculaService::buscarPorId)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        model.addAttribute("matriculasInspeccion", matriculasInspeccion);
        model.addAttribute("activeTab", "matriculas");
        model.addAttribute("listaMatriculas", matriculaService.buscar(null));
        model.addAttribute("listaEstudiantes", Collections.emptyList());
        model.addAttribute("listaCursos", Collections.emptyList());

        return "index";
    }

    // ======================= HELPERS ===============================

    private void cargarListasEstudiantesYCursos(Model model) {
        List<Estudiante> estudiantes = estudianteService.buscar(null);
        List<Curso> cursos = cursoService.buscar(null);

        model.addAttribute("estudiantes", estudiantes);
        model.addAttribute("cursos", cursos);
    }
}
