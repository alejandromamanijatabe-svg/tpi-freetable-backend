package com.restaurant.restaurantApi.model;

import com.restaurant.restaurantApi.enums.MesaStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mesa")
@Data
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mesa")
    private Integer idMesa;

    @OneToMany(mappedBy = "mesa", fetch = FetchType.EAGER)
    @ToString.Exclude
    private List<Order> listPedidos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_mesa")
    private MesaStatus estadoMesa = MesaStatus.DISPONIBLE;

    @NotNull
    @Column(name = "position_mesa")
    private Integer positionMesa;

    @NotNull
    @Column(name = "numero_mesa")
    private Integer numeroMesa;

    public void addOrder(Order order) {
        this.listPedidos.add(order);
    }
}
