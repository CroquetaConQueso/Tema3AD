package com.mycompany.ad_tema3.dto;

import java.time.LocalDate;

public class FiltroMatricula {

    private String dniEstudiante;
    private String codigoCurso;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private Boolean pagado;

    public boolean tieneCriterios() {
        return noVacio(dniEstudiante) || noVacio(codigoCurso)
                || fechaDesde != null || fechaHasta != null
                || pagado != null;
    }

    private boolean noVacio(String txt) {
        return txt != null && !txt.isBlank();
    }

    // Getters y setters

    public String getDniEstudiante() { return dniEstudiante; }

    public void setDniEstudiante(String dniEstudiante) {
        this.dniEstudiante = dniEstudiante;
    }

    public String getCodigoCurso() { return codigoCurso; }

    public void setCodigoCurso(String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public LocalDate getFechaDesde() { return fechaDesde; }

    public void setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public LocalDate getFechaHasta() { return fechaHasta; }

    public void setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public Boolean getPagado() { return pagado; }

    public void setPagado(Boolean pagado) { this.pagado = pagado; }
}
