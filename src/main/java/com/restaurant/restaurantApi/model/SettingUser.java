package com.restaurant.restaurantApi.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;

@Entity
@Table(name = "settingUser")
@Data
public class SettingUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_setting_user")
    private Integer idSettingUser;

    @NotBlank
    @Column(name = "nombre_usuario")
    private String nombreUsuario;

    @Column(name = "cant_mesas")
    private Integer cantMesas = 10;

    @Column(name = "imagen_data")
    private String imagenData;
}
