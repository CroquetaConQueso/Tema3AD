package com.mycompany.ad_tema3.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula")
    private Long idMatricula;

    @NotNull(message = "El estudiante es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_estudiante", nullable = false)
    private Estudiante estudiante;

    @NotNull(message = "El curso es obligatorio")
    @ManyToOne
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @NotNull(message = "La fecha de matrícula es obligatoria")
    @Column(name = "fecha_matricula", nullable = false)
    private LocalDate fechaMatricula;

    @NotNull(message = "La forma de pago es obligatoria")
    @Column(name = "forma_pago", nullable = false, length = 20)
    private String formaPago;

    @Column(name = "pagado", nullable = false)
    private boolean pagado = false;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    // Constructor vacío obligatorio para JPA
    public Matricula() {
    }

    // Constructor de conveniencia (opcional)
    public Matricula(Estudiante estudiante,
                     Curso curso,
                     LocalDate fechaMatricula,
                     String formaPago,
                     boolean pagado,
                     boolean activo) {
        this.estudiante = estudiante;
        this.curso = curso;
        this.fechaMatricula = fechaMatricula;
        this.formaPago = formaPago;
        this.pagado = pagado;
        this.activo = activo;
    }

    public Long getIdMatricula() {
        return idMatricula;
    }

    public void setIdMatricula(Long idMatricula) {
        this.idMatricula = idMatricula;
    }

    // Alias para Thymeleaf: permite usar ${m.id} en tablas
    @Transient
    public Long getId() {
        return idMatricula;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public LocalDate getFechaMatricula() {
        return fechaMatricula;
    }

    public void setFechaMatricula(LocalDate fechaMatricula) {
        this.fechaMatricula = fechaMatricula;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public boolean isPagado() {
        return pagado;
    }

    public void setPagado(boolean pagado) {
        this.pagado = pagado;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
