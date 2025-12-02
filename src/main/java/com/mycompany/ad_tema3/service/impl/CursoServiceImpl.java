package com.mycompany.ad_tema3.service.impl;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.model.Curso;
import com.mycompany.ad_tema3.repository.CursoRepository;
import com.mycompany.ad_tema3.service.CursoService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CursoServiceImpl implements CursoService {

    private final CursoRepository repo;

    public CursoServiceImpl(CursoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Curso> buscar(FiltroCurso filtro) {
        // Si no hay filtro -> devolver todos
        if (filtro == null || !filtro.tieneCriterios()) {
            return repo.findAll();
        }

        List<Curso> todos = repo.findAll();
        final Boolean activoFiltro = filtro.getActivo(); // puede ser null

        return todos.stream()
                .filter(c -> coincideTexto(filtro.getCodigo(), c.getCodigo()))
                .filter(c -> coincideTexto(filtro.getNombre(), c.getNombre()))
                .filter(c -> entreFechas(
                        filtro.getFechaInicioDesde(),
                        filtro.getFechaInicioHasta(),
                        c.getFechaInicio()))
                .filter(c ->
                        // si no hay filtro por activo, pasa todo
                        activoFiltro == null
                                // si hay filtro, comparamos con el boolean del curso
                                || (activoFiltro ? c.isActivo() : !c.isActivo())
                )
                .collect(Collectors.toList());
    }

    private boolean coincideTexto(String filtro, String valor) {
        if (filtro == null || filtro.isBlank()) {
            return true; // sin filtro -> siempre coincide
        }
        if (valor == null) return false;
        return valor.toLowerCase().contains(filtro.toLowerCase());
    }

    private boolean entreFechas(LocalDate desde, LocalDate hasta, LocalDate valor) {
        if (valor == null) return false;
        if (desde != null && valor.isBefore(desde)) return false;
        if (hasta != null && valor.isAfter(hasta)) return false;
        return true;
    }

    @Override
    public Curso guardar(Curso curso) {
        // descripcion puede ser null, la BD lo permite
        return repo.save(curso);
    }

    @Override
    public Optional<Curso> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Override
    public void eliminarPorId(Long id) {
        repo.deleteById(id);
    }

    @Override
    public void eliminarVarios(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            repo.deleteAllById(ids);
        }
    }
}
