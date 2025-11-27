package com.mycompany.ad_tema3.service.impl;

import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.model.Matricula;
import com.mycompany.ad_tema3.repository.MatriculaRepository;
import com.mycompany.ad_tema3.service.MatriculaService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MatriculaServiceImpl implements MatriculaService {

    private final MatriculaRepository repo;

    public MatriculaServiceImpl(MatriculaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Matricula> buscar(FiltroMatricula filtro) {
        // NUEVO: si no hay filtro -> TODOS
        if (filtro == null || !filtro.tieneCriterios()) {
            return repo.findAll();
        }

        List<Matricula> todas = repo.findAll();

        return todas.stream()
                .filter(m -> coincideTexto(
                        filtro.getDniEstudiante(),
                        m.getEstudiante() != null ? m.getEstudiante().getDni() : null))
                .filter(m -> coincideTexto(
                        filtro.getCodigoCurso(),
                        m.getCurso() != null ? m.getCurso().getCodigo() : null))
                .filter(m -> entreFechas(
                        filtro.getFechaDesde(),
                        filtro.getFechaHasta(),
                        m.getFechaMatricula()))
                .filter(m -> filtro.getPagado() == null
                        || m.isPagado() == filtro.getPagado())
                .collect(Collectors.toList());
    }

    private boolean coincideTexto(String filtro, String valor) {
        if (filtro == null || filtro.isBlank()) {
            return true;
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
    public Matricula guardar(Matricula matricula) {
        return repo.save(matricula);
    }

    @Override
    public Optional<Matricula> buscarPorId(Long id) {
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
