package com.mycompany.ad_tema3.controller;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.service.CursoService;
import com.mycompany.ad_tema3.service.EstudianteService;
import com.mycompany.ad_tema3.service.MatriculaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;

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

    @GetMapping({"/", "/index"})
    public String verIndex(
            @RequestParam(name = "tab", required = false) String tab,
            Model model) {

        String activeTab = (tab == null || tab.isBlank()) ? "estudiantes" : tab;
        model.addAttribute("activeTab", activeTab);

        // Filtros vacíos por defecto
        model.addAttribute("filtroEstudiante", new FiltroEstudiante());
        model.addAttribute("filtroCurso", new FiltroCurso());
        model.addAttribute("filtroMatricula", new FiltroMatricula());

        switch (activeTab) {
            case "cursos" -> {
                model.addAttribute("listaCursos", cursoService.buscar(null));
                model.addAttribute("listaEstudiantes", Collections.emptyList());
                model.addAttribute("listaMatriculas", Collections.emptyList());
            }
            case "matriculas" -> {
                model.addAttribute("listaMatriculas", matriculaService.buscar(null));
                model.addAttribute("listaEstudiantes", Collections.emptyList());
                model.addAttribute("listaCursos", Collections.emptyList());
            }
            default -> { // estudiantes
                model.addAttribute("listaEstudiantes", estudianteService.buscar(null));
                model.addAttribute("listaCursos", Collections.emptyList());
                model.addAttribute("listaMatriculas", Collections.emptyList());
            }
        }

        return "index";
    }
}
