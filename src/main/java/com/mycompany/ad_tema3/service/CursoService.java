package com.mycompany.ad_tema3.service;

import com.mycompany.ad_tema3.dto.FiltroCurso;
import com.mycompany.ad_tema3.model.Curso;

import java.util.List;
import java.util.Optional;

public interface CursoService {

    List<Curso> buscar(FiltroCurso filtro);

    Curso guardar(Curso curso);

    Optional<Curso> buscarPorId(Long id);

    void eliminarPorId(Long id);

    void eliminarVarios(List<Long> ids);
}
