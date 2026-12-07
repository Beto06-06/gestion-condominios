package com.incondo.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "estado_reserva")
public class EstadoReserva implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String CONFIRMADA = "Confirmada";
    public static final String CANCELADA = "Cancelada";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estado_reserva")
    private Integer idEstadoReserva;

    @Column(nullable = false, length = 30)
    private String nombre;
}
