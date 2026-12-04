package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "nota_guarda")
public class NotaGuarda implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nota_guarda")
    private Integer idNotaGuarda;

    @ManyToOne
    @JoinColumn(name = "id_empleado_puesto", nullable = false)
    private EmpleadoPuesto empleadoPuesto;

    @NotBlank(message = "{validacion.requerido}")
    @Column(name = "texto", columnDefinition = "TEXT")
    private String texto;

    @ManyToOne
    @JoinColumn(name = "id_prioridad_nota", nullable = false)
    private PrioridadNota prioridadNota;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @ManyToOne
    @JoinColumn(name = "id_empleado_atendio")
    private EmpleadoPuesto empleadoAtendio;

    @Column(name = "fecha_atencion")
    private LocalDateTime fechaAtencion;
}
