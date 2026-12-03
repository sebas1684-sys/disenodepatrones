package pe.edu.utp.tucanchaya.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import pe.edu.utp.tucanchaya.model.enums.EstadoCancha;

/**
 * Espacio deportivo que el cliente puede reservar por bloques horarios.
 */
@Entity
@Table(name = "cancha")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80, nullable = false)
    private String nombre;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPorHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCancha estado;

    @ManyToOne(optional = false)
    @JoinColumn(name = "complejo_id")
    private ComplejoDeportivo complejo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "deporte_id")
    private Deporte deporte;

    @JsonIgnore
    @OneToMany(mappedBy = "cancha")
    private List<HorarioAtencion> horarios = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "cancha")
    private List<Disponibilidad> disponibilidades = new ArrayList<>();

    public Cancha() {
    }

    public Cancha(String nombre, Integer capacidad, BigDecimal precioPorHora, EstadoCancha estado) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.precioPorHora = precioPorHora;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public BigDecimal getPrecioPorHora() {
        return precioPorHora;
    }

    public void setPrecioPorHora(BigDecimal precioPorHora) {
        this.precioPorHora = precioPorHora;
    }

    public EstadoCancha getEstado() {
        return estado;
    }

    public void setEstado(EstadoCancha estado) {
        this.estado = estado;
    }

    public ComplejoDeportivo getComplejo() {
        return complejo;
    }

    public void setComplejo(ComplejoDeportivo complejo) {
        this.complejo = complejo;
    }

    public Deporte getDeporte() {
        return deporte;
    }

    public void setDeporte(Deporte deporte) {
        this.deporte = deporte;
    }

    public List<HorarioAtencion> getHorarios() {
        return horarios;
    }

    public void setHorarios(List<HorarioAtencion> horarios) {
        this.horarios = horarios;
    }

    public List<Disponibilidad> getDisponibilidades() {
        return disponibilidades;
    }

    public void setDisponibilidades(List<Disponibilidad> disponibilidades) {
        this.disponibilidades = disponibilidades;
    }
}
