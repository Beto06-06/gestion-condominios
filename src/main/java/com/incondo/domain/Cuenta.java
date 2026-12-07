package com.incondo.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cuenta")
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuenta")
    private Integer idCuenta;

    @NotBlank(message = "{validacion.requerido}")
    @Email(message = "{validacion.correo}")
    @Size(max = 150, message = "{validacion.longitud}")
    private String correo;

    private String contrasena;
    private String cedula;

    @Size(max = 150, message = "{validacion.longitud}")
    private String nombre;

    @Column(name = "super_admin")
    private boolean superAdmin;
}
