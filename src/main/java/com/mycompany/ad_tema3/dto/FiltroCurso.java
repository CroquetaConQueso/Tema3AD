package com.mycompany.ad_tema3.dto;

import java.time.LocalDate;

public class FiltroCurso {

    private String codigo;
    private String nombre;
    private LocalDate fechaInicioDesde;
    private LocalDate fechaInicioHasta;
    private Boolean activo;

    public boolean tieneCriterios() {
        return noVacio(codigo) || noVacio(nombre)
                || fechaInicioDesde != null || fechaInicioHasta != null
                || activo != null;
    }

    private boolean noVacio(String txt) {
        return txt != null && !txt.isBlank();
    }

    // Getters y setters

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public LocalDate getFechaInicioDesde() { return fechaInicioDesde; }

    public void setFechaInicioDesde(LocalDate fechaInicioDesde) {
        this.fechaInicioDesde = fechaInicioDesde;
    }

    public LocalDate getFechaInicioHasta() { return fechaInicioHasta; }

    public void setFechaInicioHasta(LocalDate fechaInicioHasta) {
        this.fechaInicioHasta = fechaInicioHasta;
    }

    public Boolean getActivo() { return activo; }

    public void setActivo(Boolean activo) { this.activo = activo; }
}
