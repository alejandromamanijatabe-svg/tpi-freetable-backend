package com.restaurant.restaurantApi.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.restaurant.restaurantApi.enums.OrderStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@jakarta.persistence.Table(name = "table_order")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_order")
    private Integer idOrder;

    @ManyToMany(mappedBy = "listPedidos", cascade = CascadeType.MERGE, fetch = FetchType.EAGER)
    @ToString.Exclude
    private List<Product> products = new ArrayList<>();

    @Column(name = "total_price")
    @NotNull
    private Double totalPrice;

    @JoinColumn(name = "id_mesa", referencedColumnName = "id_mesa")
    @JsonIgnore
    @ManyToOne(cascade = CascadeType.ALL)
    @ToString.Exclude
    private Mesa mesa;

    @NotNull
    @Column(name = "date_order")
    private LocalDateTime dateOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_order")
    private OrderStatus statusOrder;

    public void deleteMesa() {
        this.mesa = null;
    }
}
