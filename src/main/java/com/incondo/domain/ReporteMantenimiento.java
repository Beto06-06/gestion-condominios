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
@Table(name = "reporte_mantenimiento")
public class ReporteMantenimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reporte_mantenimiento")
    private Integer idReporteMantenimiento;

    @ManyToOne
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;

    @ManyToOne
    @JoinColumn(name = "id_filial")
    private Filial filial;

    @ManyToOne
    @JoinColumn(name = "id_area_comun")
    private AreaComun areaComun;

    @NotBlank(message = "{validacion.requerido}")
    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_reporte", nullable = false)
    private LocalDateTime fechaReporte;

    @ManyToOne
    @JoinColumn(name = "id_estado_reporte", nullable = false)
    private EstadoReporte estadoReporte;

    @ManyToOne
    @JoinColumn(name = "id_empleado_puesto")
    private EmpleadoPuesto responsable;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "solucion", columnDefinition = "TEXT")
    private String solucion;
}
