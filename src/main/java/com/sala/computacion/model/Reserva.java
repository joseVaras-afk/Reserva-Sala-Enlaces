package com.sala.computacion.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas",
    uniqueConstraints = @UniqueConstraint(columnNames = {"fecha", "bloque"}))
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del profesor es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nombreProfesor;

    @NotBlank(message = "El curso es obligatorio")
    @Size(max = 50, message = "El curso no puede superar 50 caracteres")
    @Column(nullable = false, length = 50)
    private String curso;

    @NotBlank(message = "La asignatura es obligatoria")
    @Size(max = 100, message = "La asignatura no puede superar 100 caracteres")
    @Column(nullable = false, length = 100)
    private String asignatura;

    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "El bloque es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Bloque bloque;

    @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
    @Column(length = 500)
    private String programasInsumos;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @Column
    private LocalDateTime modificadoEn;

    @PrePersist
    protected void onCreate() {
        creadoEn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        modificadoEn = LocalDateTime.now();
    }

    // Constructors
    public Reserva() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreProfesor() { return nombreProfesor; }
    public void setNombreProfesor(String nombreProfesor) { this.nombreProfesor = nombreProfesor; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public String getAsignatura() { return asignatura; }
    public void setAsignatura(String asignatura) { this.asignatura = asignatura; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Bloque getBloque() { return bloque; }
    public void setBloque(Bloque bloque) { this.bloque = bloque; }

    public String getProgramasInsumos() { return programasInsumos; }
    public void setProgramasInsumos(String programasInsumos) { this.programasInsumos = programasInsumos; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public LocalDateTime getModificadoEn() { return modificadoEn; }
}
