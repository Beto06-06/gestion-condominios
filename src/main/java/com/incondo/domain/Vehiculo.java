package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "vehiculo")
public class Vehiculo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vehiculo")
    private Integer idVehiculo;

    @ManyToOne
    @JoinColumn(name = "id_condominio", nullable = false)
    private Condominio condominio;

    @Column(name = "placa")
    @NotBlank(message = "{validacion.requerido}")
    @Size(max = 20, message = "{validacion.longitud}")
    private String placa;

    @Column(name = "marca")
    @Size(max = 60, message = "{validacion.longitud}")
    private String marca;

    @Column(name = "modelo")
    @Size(max = 60, message = "{validacion.longitud}")
    private String modelo;

    @Column(name = "color")
    @Size(max = 40, message = "{validacion.longitud}")
    private String color;
}
