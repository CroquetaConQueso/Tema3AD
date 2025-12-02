package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.model.Estudiante;
import com.mycompany.ad_tema3.model.Curso;
import com.mycompany.ad_tema3.model.Matricula;
import com.mycompany.ad_tema3.service.EstudianteService;
import com.mycompany.ad_tema3.service.CursoService;
import com.mycompany.ad_tema3.service.MatriculaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final CursoService cursoService;
    private final MatriculaService matriculaService;

    public EstudianteController(EstudianteService estudianteService,
                                CursoService cursoService,
                                MatriculaService matriculaService) {
        this.estudianteService = estudianteService;
        this.cursoService = cursoService;
        this.matriculaService = matriculaService;
    }

    // =========================================================
    // Helpers
    // =========================================================

    private String normalizar(String texto) {
        return (texto == null) ? null : texto.trim();
    }

    private Map<String, String> validarEstudiante(Estudiante e) {
        Map<String, String> errores = new LinkedHashMap<>();

        // DNI
        e.setDni(normalizar(e.getDni()));
        if (e.getDni() == null || e.getDni().isBlank()) {
            errores.put("dni", "El DNI es obligatorio.");
        } else if (e.getDni().length() != 9) {
            errores.put("dni", "El DNI debe tener exactamente 9 caracteres.");
        }

        // Nombre
        e.setNombre(normalizar(e.getNombre()));
        if (e.getNombre() == null || e.getNombre().isBlank()) {
            errores.put("nombre", "El nombre es obligatorio.");
        } else if (e.getNombre().length() > 50) {
            errores.put("nombre", "El nombre no puede superar 50 caracteres.");
        }

        // Apellidos
        e.setApellidos(normalizar(e.getApellidos()));
        if (e.getApellidos() == null || e.getApellidos().isBlank()) {
            errores.put("apellidos", "Los apellidos son obligatorios.");
        } else if (e.getApellidos().length() > 80) {
            errores.put("apellidos", "Los apellidos no pueden superar 80 caracteres.");
        }

        // Fecha nacimiento
        if (e.getFechaNacimiento() == null) {
            errores.put("fechaNacimiento", "La fecha de nacimiento es obligatoria.");
        } else if (e.getFechaNacimiento().isAfter(LocalDate.now())) {
            errores.put("fechaNacimiento", "La fecha de nacimiento debe ser anterior a hoy.");
        }

        // Email
        e.setEmail(normalizar(e.getEmail()));
        if (e.getEmail() == null || e.getEmail().isBlank()) {
            errores.put("email", "El email es obligatorio.");
        } else if (!e.getEmail().contains("@")) {
            errores.put("email", "El formato del email no parece válido.");
        } else if (e.getEmail().length() > 100) {
            errores.put("email", "El email no puede superar 100 caracteres.");
        }

        // Teléfono
        e.setTelefono(normalizar(e.getTelefono()));
        if (e.getTelefono() == null || e.getTelefono().isBlank()) {
            errores.put("telefono", "El teléfono es obligatorio.");
        } else if (!e.getTelefono().matches("\\d{9}")) {
            errores.put("telefono", "El teléfono debe tener 9 dígitos.");
        }

        // Fecha alta
        if (e.getFechaAlta() == null) {
            errores.put("fechaAlta", "La fecha de alta es obligatoria.");
        } else if (e.getFechaAlta().isAfter(LocalDate.now())) {
            errores.put("fechaAlta", "La fecha de alta no puede ser futura.");
        }

        return errores;
    }

    private void cargarModeloComun(Model model, String tabActiva) {
        if (!model.containsAttribute("filtroEstudiante")) {
            model.addAttribute("filtroEstudiante", new FiltroEstudiante());
        }
        if (!model.containsAttribute("filtroCurso")) {
            model.addAttribute("filtroCurso", new FiltroCurso());
        }
        if (!model.containsAttribute("filtroMatricula")) {
            model.addAttribute("filtroMatricula", new FiltroMatricula());
        }

        if (!model.containsAttribute("estudianteForm")) {
            model.addAttribute("estudianteForm", new Estudiante());
        }
        if (!model.containsAttribute("cursoForm")) {
            model.addAttribute("cursoForm", new Curso());
        }
        if (!model.containsAttribute("matriculaForm")) {
            model.addAttribute("matriculaForm", new Matricula());
        }

        if (!model.containsAttribute("estudiantes")) {
            model.addAttribute("estudiantes", estudianteService.buscar(null));
        }
        if (!model.containsAttribute("cursos")) {
            model.addAttribute("cursos", cursoService.buscar(null));
        }
        if (!model.containsAttribute("matriculas")) {
            model.addAttribute("matriculas", matriculaService.buscar(null));
        }

        model.addAttribute("tabActiva", tabActiva);
    }

    // =========================================================
    // NUEVO
    // =========================================================

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        Estudiante e = new Estudiante();
        e.setActivo(true);
        e.setFechaAlta(LocalDate.now());

        model.addAttribute("estudiante", e);
        return "estudiante-form";
    }

    // =========================================================
    // GUARDAR (alta / modificación)
    // =========================================================

    @PostMapping("/guardar")
    public String guardarEstudiante(@ModelAttribute("estudiante") Estudiante estudiante,
                                    Model model) {

        Map<String, String> errores = validarEstudiante(estudiante);

        if (!errores.isEmpty()) {
            model.addAttribute("erroresEstudiante", errores);
            model.addAttribute("estudiante", estudiante);
            return "estudiante-form";
        }

        try {
            estudianteService.guardar(estudiante);
        } catch (DataIntegrityViolationException ex) {
            errores.put("dni", "Ya existe un estudiante con ese DNI.");
            model.addAttribute("erroresEstudiante", errores);
            model.addAttribute("estudiante", estudiante);
            return "estudiante-form";
        }

        return "redirect:/?tab=estudiantes";
    }

    // =========================================================
    // BUSCAR (GET y POST)
    // =========================================================

    // Si el formulario hace GET
    @GetMapping("/buscar")
    public String buscarEstudiantesGet(@ModelAttribute("filtroEstudiante") FiltroEstudiante filtro,
                                       Model model) {
        return buscarEstudiantes(filtro, model);
    }

    // Si el formulario hace POST
    @PostMapping("/buscar")
    public String buscarEstudiantes(@ModelAttribute("filtroEstudiante") FiltroEstudiante filtro,
                                    Model model) {

        List<Estudiante> resultado = estudianteService.buscar(filtro);

        model.addAttribute("filtroEstudiante", filtro);
        model.addAttribute("estudiantes", resultado);

        // resto de listas sin filtrar
        model.addAttribute("cursos", cursoService.buscar(null));
        model.addAttribute("matriculas", matriculaService.buscar(null));

        // formularios vacíos por defecto
        model.addAttribute("estudianteForm", new Estudiante());
        model.addAttribute("cursoForm", new Curso());
        model.addAttribute("matriculaForm", new Matricula());

        model.addAttribute("filtroCurso", new FiltroCurso());
        model.addAttribute("filtroMatricula", new FiltroMatricula());

        model.addAttribute("tabActiva", "estudiantes");
        return "index";
    }

    // =========================================================
    // MODIFICAR (cargar existente)
    // =========================================================

    @GetMapping("/editar/{id}")
    public String editarEstudiante(@PathVariable("id") Long id, Model model) {
        Estudiante e = estudianteService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado: " + id));

        model.addAttribute("estudiante", e);
        return "estudiante-form";
    }

    // =========================================================
    // ELIMINAR
    // =========================================================

    // Enlace GET: /estudiantes/eliminar/{id}
    @GetMapping("/eliminar/{id}")
    public String eliminarEstudiantePorPath(@PathVariable("id") Long id) {
        estudianteService.eliminarPorId(id);
        return "redirect:/?tab=estudiantes";
    }

    // Form POST: /estudiantes/eliminar
    @PostMapping("/eliminar")
    public String eliminarEstudiante(@RequestParam("id") Long id) {
        estudianteService.eliminarPorId(id);
        return "redirect:/?tab=estudiantes";
    }

    @PostMapping("/eliminar-varios")
    public String eliminarVarios(@RequestParam(name = "idsSeleccionados", required = false) List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            estudianteService.eliminarVarios(ids);
        }
        return "redirect:/?tab=estudiantes";
    }

    // =========================================================
    // INSPECCIONAR (mostrar seleccionados)
    // =========================================================

    @PostMapping("/inspeccionar")
    public String inspeccionarSeleccionados(@RequestParam(name = "idsSeleccionados", required = false) List<Long> ids,
                                            Model model) {

        List<Estudiante> todos = estudianteService.buscar(null);
        List<Estudiante> seleccionados = Collections.emptyList();

        if (ids != null && !ids.isEmpty()) {
            seleccionados = todos.stream()
                    .filter(e -> e.getIdEstudiante() != null && ids.contains(e.getIdEstudiante()))
                    .collect(Collectors.toList());
        }

        model.addAttribute("estudiantesSeleccionados", seleccionados);

        cargarModeloComun(model, "estudiantes");
        return "index";
    }
}
