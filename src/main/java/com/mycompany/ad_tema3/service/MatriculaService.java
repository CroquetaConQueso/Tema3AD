package com.mycompany.ad_tema3.service;

import com.mycompany.ad_tema3.dto.FiltroMatricula;
import com.mycompany.ad_tema3.model.Matricula;

import java.util.List;
import java.util.Optional;

public interface MatriculaService {

    List<Matricula> buscar(FiltroMatricula filtro);

    Matricula guardar(Matricula matricula);

    Optional<Matricula> buscarPorId(Long id);

    void eliminarPorId(Long id);

    void eliminarVarios(List<Long> ids);
}
