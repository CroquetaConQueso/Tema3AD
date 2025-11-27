package com.mycompany.ad_tema3.service;

import com.mycompany.ad_tema3.dto.FiltroEstudiante;
import com.mycompany.ad_tema3.model.Estudiante;

import java.util.List;
import java.util.Optional;

public interface EstudianteService {

    List<Estudiante> buscar(FiltroEstudiante filtro);

    Estudiante guardar(Estudiante estudiante);

    Optional<Estudiante> buscarPorId(Long id);

    void eliminarPorId(Long id);

    void eliminarVarios(List<Long> ids);
}
