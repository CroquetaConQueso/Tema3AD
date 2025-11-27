package com.mycompany.ad_tema3.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estudiante", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @Column(name = "fecha_matricula", nullable = false)
    private LocalDate fechaMatricula;

    @Column(name = "forma_pago", length = 20)
    private String formaPago;

    @Column(name = "pagado", nullable = false)
    private boolean pagado = false;

    // ====== Getters & Setters ======

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Estudiante getEstudiante() { return estudiante; }

    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }

    public Curso getCurso() { return curso; }

    public void setCurso(Curso curso) { this.curso = curso; }

    public LocalDate getFechaMatricula() { return fechaMatricula; }

    public void setFechaMatricula(LocalDate fechaMatricula) {
        this.fechaMatricula = fechaMatricula;
    }

    public String getFormaPago() { return formaPago; }

    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }

    public boolean isPagado() { return pagado; }

    public void setPagado(boolean pagado) { this.pagado = pagado; }
}
