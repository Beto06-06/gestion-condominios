package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reserva")
public class Reserva implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer idReserva;

    @ManyToOne
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @ManyToOne
    @NotNull(message = "{validacion.requerido}")
    @JoinColumn(name = "id_area_comun", nullable = false)
    private AreaComun areaComun;

    @NotNull(message = "{validacion.requerido}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "{validacion.requerido}")
    @DateTimeFormat(pattern = "HH:mm")
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @NotNull(message = "{validacion.requerido}")
    @DateTimeFormat(pattern = "HH:mm")
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @ManyToOne
    @JoinColumn(name = "id_estado_reserva", nullable = false)
    private EstadoReserva estadoReserva;

    public boolean esProxima(LocalDateTime ahora) {
        return fecha.atTime(horaInicio).isAfter(ahora);
    }

    public boolean isConfirmada() {
        return EstadoReserva.CONFIRMADA.equals(estadoReserva.getNombre());
    }
}
