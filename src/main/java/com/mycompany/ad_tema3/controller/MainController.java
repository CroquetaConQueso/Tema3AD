package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.service.CursoService;
import com.mycompany.ad_tema3.service.EstudianteService;
import com.mycompany.ad_tema3.service.MatriculaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
public class MainController {

    private final EstudianteService estudianteService;
    private final CursoService cursoService;
    private final MatriculaService matriculaService;

    public MainController(EstudianteService estudianteService,
                          CursoService cursoService,
                          MatriculaService matriculaService) {
        this.estudianteService = estudianteService;
        this.cursoService = cursoService;
        this.matriculaService = matriculaService;
    }

    // ================== PÁGINA PRINCIPAL / CAMBIO DE TAB ==================

    @GetMapping({"/", "/index"})
    public String verIndex(
            @RequestParam(name = "tab", required = false) String tab,
            Model model) {

        String activeTab = (tab == null || tab.isBlank()) ? "estudiantes" : tab;
        model.addAttribute("activeTab", activeTab);

        // MOSTRAR TODO POR DEFECTO SEGÚN LA PESTAÑA ACTIVA
        if ("cursos".equals(activeTab)) {
            model.addAttribute("listaCursos", cursoService.buscar(null));
            model.addAttribute("listaEstudiantes", Collections.emptyList());
            model.addAttribute("listaMatriculas", Collections.emptyList());
        } else if ("matriculas".equals(activeTab)) {
            model.addAttribute("listaMatriculas", matriculaService.buscar(null));
            model.addAttribute("listaEstudiantes", Collections.emptyList());
            model.addAttribute("listaCursos", Collections.emptyList());
        } else { // estudiantes por defecto
            model.addAttribute("listaEstudiantes", estudianteService.buscar(null));
            model.addAttribute("listaCursos", Collections.emptyList());
            model.addAttribute("listaMatriculas", Collections.emptyList());
        }

        return "index";
    }

    // ================== ESTUDIANTES ==================

    @GetMapping("/estudiantes/buscar")
    public String buscarEstudiantes(
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellidos,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String activo,
            Model model) {

        FiltroEstudiante filtro = new FiltroEstudiante();
        filtro.setDni(dni);
        filtro.setNombre(nombre);
        filtro.setApellidos(apellidos);
        filtro.setEmail(email);

        if ("true".equalsIgnoreCase(activo)) {
            filtro.setActivo(Boolean.TRUE);
        } else if ("false".equalsIgnoreCase(activo)) {
            filtro.setActivo(Boolean.FALSE);
        } else {
            filtro.setActivo(null);
        }

        var lista = estudianteService.buscar(filtro);

        model.addAttribute("listaEstudiantes", lista);
        model.addAttribute("listaCursos", Collections.emptyList());
        model.addAttribute("listaMatriculas", Collections.emptyList());

        model.addAttribute("filtroEstudiante", filtro);
        model.addAttribute("activeTab", "estudiantes");

        return "index";
    }

    @PostMapping("/estudiantes/eliminar-multiples")
    public String eliminarEstudiantesMultiples(
            @RequestParam(name = "idsSeleccionados", required = false)
            List<Long> ids) {

        estudianteService.eliminarVarios(ids);
        return "redirect:/?tab=estudiantes";
    }

    @GetMapping("/estudiantes/eliminar/{id}")
    public String eliminarEstudiante(@PathVariable Long id) {
        estudianteService.eliminarPorId(id);
        return "redirect:/?tab=estudiantes";
    }

    @GetMapping("/estudiantes/nuevo")
    public String nuevoEstudiante() {
        return "redirect:/?tab=estudiantes";
    }

    @GetMapping("/estudiantes/editar/{id}")
    public String editarEstudiante(@PathVariable Long id) {
        return "redirect:/?tab=estudiantes";
    }

    // ================== CURSOS ==================

    @GetMapping("/cursos/buscar")
    public String buscarCursos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicioDesde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicioHasta,
            @RequestParam(required = false) String activo,
            Model model) {

        FiltroCurso filtro = new FiltroCurso();
        filtro.setCodigo(codigo);
        filtro.setNombre(nombre);
        filtro.setFechaInicioDesde(fechaInicioDesde);
        filtro.setFechaInicioHasta(fechaInicioHasta);

        if ("true".equalsIgnoreCase(activo)) {
            filtro.setActivo(Boolean.TRUE);
        } else if ("false".equalsIgnoreCase(activo)) {
            filtro.setActivo(Boolean.FALSE);
        } else {
            filtro.setActivo(null);
        }

        var lista = cursoService.buscar(filtro);

        model.addAttribute("listaEstudiantes", Collections.emptyList());
        model.addAttribute("listaCursos", lista);
        model.addAttribute("listaMatriculas", Collections.emptyList());

        model.addAttribute("filtroCurso", filtro);
        model.addAttribute("activeTab", "cursos");

        return "index";
    }

    @PostMapping("/cursos/eliminar-multiples")
    public String eliminarCursosMultiples(
            @RequestParam(name = "idsSeleccionados", required = false)
            List<Long> ids) {

        cursoService.eliminarVarios(ids);
        return "redirect:/?tab=cursos";
    }

    @GetMapping("/cursos/eliminar/{id}")
    public String eliminarCurso(@PathVariable Long id) {
        cursoService.eliminarPorId(id);
        return "redirect:/?tab=cursos";
    }

    @GetMapping("/cursos/nuevo")
    public String nuevoCurso() {
        return "redirect:/?tab=cursos";
    }

    @GetMapping("/cursos/editar/{id}")
    public String editarCurso(@PathVariable Long id) {
        return "redirect:/?tab=cursos";
    }

    // ================== MATRICULAS ==================

    @GetMapping("/matriculas/buscar")
    public String buscarMatriculas(
            @RequestParam(required = false) String dniEstudiante,
            @RequestParam(required = false) String codigoCurso,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) String pagado,
            Model model) {

        FiltroMatricula filtro = new FiltroMatricula();
        filtro.setDniEstudiante(dniEstudiante);
        filtro.setCodigoCurso(codigoCurso);
        filtro.setFechaDesde(fechaDesde);
        filtro.setFechaHasta(fechaHasta);

        if ("true".equalsIgnoreCase(pagado)) {
            filtro.setPagado(Boolean.TRUE);
        } else if ("false".equalsIgnoreCase(pagado)) {
            filtro.setPagado(Boolean.FALSE);
        } else {
            filtro.setPagado(null);
        }

        var lista = matriculaService.buscar(filtro);

        model.addAttribute("listaEstudiantes", Collections.emptyList());
        model.addAttribute("listaCursos", Collections.emptyList());
        model.addAttribute("listaMatriculas", lista);

        model.addAttribute("filtroMatricula", filtro);
        model.addAttribute("activeTab", "matriculas");

        return "index";
    }

    @PostMapping("/matriculas/eliminar-multiples")
    public String eliminarMatriculasMultiples(
            @RequestParam(name = "idsSeleccionados", required = false)
            List<Long> ids) {

        matriculaService.eliminarVarios(ids);
        return "redirect:/?tab=matriculas";
    }

    @GetMapping("/matriculas/eliminar/{id}")
    public String eliminarMatricula(@PathVariable Long id) {
        matriculaService.eliminarPorId(id);
        return "redirect:/?tab=matriculas";
    }

    @GetMapping("/matriculas/nueva")
    public String nuevaMatricula() {
        return "redirect:/?tab=matriculas";
    }

    @GetMapping("/matriculas/editar/{id}")
    public String editarMatricula(@PathVariable Long id) {
        return "redirect:/?tab=matriculas";
    }
}
