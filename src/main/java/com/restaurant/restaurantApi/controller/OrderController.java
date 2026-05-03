package com.restaurant.restaurantApi.controller;


import com.restaurant.restaurantApi.dto.Mensaje;
import com.restaurant.restaurantApi.model.Order;
import com.restaurant.restaurantApi.service.inter.IOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("order")
@Tag(name = "Order Controller", description = "API for order management")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final IOrderService iOrderService;

    public OrderController(IOrderService iOrderService) {
        this.iOrderService = iOrderService;
    }

    @Operation(description = "Given an order, saves it in the database")
    @PostMapping("saveOrder")
    public ResponseEntity<?> saveOrder(@Valid @RequestBody Order order, BindingResult bindingResult){
        if(bindingResult.hasErrors()) {
            logger.warn("Invalid fields for saving order");
            return new ResponseEntity<>(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        }
        try {
            Order savedOrder = this.iOrderService.saveOrder(order);
            logger.info("Order saved with id: {}", savedOrder.getIdOrder());
            return new ResponseEntity<>(savedOrder, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error saving order: {}", e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error saving order"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(description = "Given a tableId, returns all paid orders made at the table with that tableId")
    @GetMapping("getAllOrdersPagados/{idMesa}/{from}/{to}")
    public ResponseEntity<?> getAllOrdersPagados(@PathVariable("idMesa") Integer idMesa, @PathVariable(value = "from") String from,
                                                 @PathVariable(value = "to") String to){
        try {
            List<Order> orders = this.iOrderService.getAllOrdersPagados(idMesa, from, to);
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving paid orders for table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error retrieving orders"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(description = "Given an orderId, deletes the order with that orderId")
    @DeleteMapping("deleteOrder/{idOrder}")
    public ResponseEntity<?> deleteOrder(@PathVariable("idOrder") Integer idOrder){
        try {
            this.iOrderService.deleteOrder(idOrder);
            logger.info("Order deleted with id: {}", idOrder);
            return new ResponseEntity<>("Order has been deleted", HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error deleting order {}: {}", idOrder, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error deleting order"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(description = "Given a tableId, returns the confirmed order that belongs to that table")
    @GetMapping("getOrderConfirmado/{idMesa}")
    public ResponseEntity<?> getOrderConfirmado(@PathVariable("idMesa") Integer idMesa){
        try {
            Order order = this.iOrderService.getPedidoConfirmadoByIdMesa(idMesa);
            return new ResponseEntity<>(order, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving confirmed order for table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Order not found"), HttpStatus.NOT_FOUND);
        }
    }

    @Operation(description = "Given a tableId, pays the order for that table and returns the updated order")
    @PutMapping("pagarPedidoByMesaIdMesa/{idMesa}")
    public ResponseEntity<?> pagarPedidoByMesaIdMesa(@PathVariable("idMesa") Integer idMesa){
        try {
            Order order = this.iOrderService.pagarPedidoByMesaIdMesa(idMesa);
            logger.info("Order paid for table id: {}", idMesa);
            return new ResponseEntity<>(order, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error paying order for table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error paying order"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
