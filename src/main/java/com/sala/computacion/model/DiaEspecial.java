package com.sala.computacion.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "dias_especiales")
public class DiaEspecial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La fecha es obligatoria")
    @Column(nullable = false, unique = true)
    private LocalDate fecha;

    @Size(max = 200)
    @Column(length = 200)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDia tipo;

    public enum TipoDia {
        FERIADO("Feriado"),
        NO_LABORAL("No laboral");

        private final String descripcion;
        TipoDia(String descripcion) { this.descripcion = descripcion; }
        public String getDescripcion() { return descripcion; }
    }

    // Constructors
    public DiaEspecial() {}

    public DiaEspecial(LocalDate fecha, String motivo, TipoDia tipo) {
        this.fecha = fecha;
        this.motivo = motivo;
        this.tipo = tipo;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public TipoDia getTipo() { return tipo; }
    public void setTipo(TipoDia tipo) { this.tipo = tipo; }
}
