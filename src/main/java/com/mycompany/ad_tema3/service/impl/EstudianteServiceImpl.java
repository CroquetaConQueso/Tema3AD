package com.mycompany.ad_tema3.service.impl;

import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.model.Estudiante;
import com.mycompany.ad_tema3.repository.EstudianteRepository;
import com.mycompany.ad_tema3.service.EstudianteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EstudianteServiceImpl implements EstudianteService {

    private final EstudianteRepository repo;

    public EstudianteServiceImpl(EstudianteRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Estudiante> buscar(FiltroEstudiante filtro) {
        // NUEVO: si no hay filtro -> TODOS
        if (filtro == null || !filtro.tieneCriterios()) {
            return repo.findAll();
        }

        List<Estudiante> todos = repo.findAll();

        return todos.stream()
                .filter(e -> coincideTexto(filtro.getDni(), e.getDni()))
                .filter(e -> coincideTexto(filtro.getNombre(), e.getNombre()))
                .filter(e -> coincideTexto(filtro.getApellidos(), e.getApellidos()))
                .filter(e -> coincideTexto(filtro.getEmail(), e.getEmail()))
                .filter(e -> filtro.getActivo() == null
                        || e.isActivo() == filtro.getActivo())
                .collect(Collectors.toList());
    }

    private boolean coincideTexto(String filtro, String valor) {
        if (filtro == null || filtro.isBlank()) {
            return true; // no filtra por este campo
        }
        if (valor == null) return false;
        return valor.toLowerCase().contains(filtro.toLowerCase());
    }

    @Override
    public Estudiante guardar(Estudiante estudiante) {
        return repo.save(estudiante);
    }

    @Override
    public Optional<Estudiante> buscarPorId(Long id) {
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
