package com.mycompany.ad_tema3.dto;

public class FiltroEstudiante {

    private String dni;
    private String nombre;
    private String apellidos;
    private String email;
    private Boolean activo;   // null = todos

    public boolean tieneCriterios() {
        return noVacio(dni) || noVacio(nombre) || noVacio(apellidos)
                || noVacio(email) || activo != null;
    }

    private boolean noVacio(String txt) {
        return txt != null && !txt.isBlank();
    }

    // Getters y setters

    public String getDni() { return dni; }

    public void setDni(String dni) { this.dni = dni; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }

    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public Boolean getActivo() { return activo; }

    public void setActivo(Boolean activo) { this.activo = activo; }
}
