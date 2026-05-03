package com.restaurant.restaurantApi.service.impl;


import com.restaurant.restaurantApi.enums.MesaStatus;
import com.restaurant.restaurantApi.model.Mesa;
import com.restaurant.restaurantApi.model.Order;
import com.restaurant.restaurantApi.repo.ITableRepo;
import com.restaurant.restaurantApi.service.inter.IMesaService;
import com.restaurant.restaurantApi.service.inter.IOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MesaServiceImpl implements IMesaService {

    private static final Logger logger = LoggerFactory.getLogger(MesaServiceImpl.class);

    private final ITableRepo iTableRepo;
    private final IOrderService orderService;

    public MesaServiceImpl(ITableRepo iTableRepo, IOrderService orderService) {
        this.iTableRepo = iTableRepo;
        this.orderService = orderService;
    }

    @Override
    public Mesa saveMesa(Mesa mesa) {
        try {
            Mesa savedMesa = this.iTableRepo.save(mesa);
            logger.info("Mesa saved with id: {}", savedMesa.getIdMesa());
            return savedMesa;
        } catch (Exception e) {
            logger.error("Error saving mesa: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Mesa getMesaById(Integer idMesa) {
        try {
            return this.iTableRepo.findById(idMesa).orElseThrow(() -> new RuntimeException("Mesa not found with id: " + idMesa));
        } catch (Exception e) {
            logger.error("Error retrieving mesa with id {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public List<Mesa> findAllMesas() {
        try {
            List<Mesa> mesas = (List<Mesa>) this.iTableRepo.findAll();
            logger.info("Retrieved {} mesas", mesas.size());
            return mesas;
        } catch (Exception e) {
            logger.error("Error retrieving all mesas: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Mesa addOrderByIdMesa(Integer idMesa, Order order) {
        try {
            Mesa mesa = this.getMesaById(idMesa);
            this.orderService.updateOrder(mesa, order);
            Mesa savedMesa = this.iTableRepo.save(mesa);
            logger.info("Order added to mesa id: {}", idMesa);
            return savedMesa;
        } catch (Exception e) {
            logger.error("Error adding order to mesa {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public Mesa changeEstadoMesa(Integer idMesa, MesaStatus newEstadoMesa) {
        try {
            Mesa mesa = this.getMesaById(idMesa);
            mesa.setEstadoMesa(newEstadoMesa);
            Mesa savedMesa = this.saveMesa(mesa);
            logger.info("Estado mesa changed for id: {}", idMesa);
            return savedMesa;
        } catch (Exception e) {
            logger.error("Error changing estado mesa for id {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public void deleteMesaById(Integer idMesa) {
        try {
            Mesa mesa = this.getMesaById(idMesa);
            List<Order> orders = mesa.getListPedidos();
            this.orderService.deleteOrders(orders);
            this.iTableRepo.deleteById(idMesa);
            logger.info("Mesa deleted with id: {}", idMesa);
        } catch (Exception e) {
            logger.error("Error deleting mesa with id {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public Mesa updatePositionMesa(Integer idMesa, Integer position) {
        try {
            Mesa mesa = this.getMesaById(idMesa);
            mesa.setPositionMesa(position);
            Mesa savedMesa = this.saveMesa(mesa);
            logger.info("Position updated for mesa id: {}", idMesa);
            return savedMesa;
        } catch (Exception e) {
            logger.error("Error updating position for mesa {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public Mesa juntarMesas(Integer idMesaUno, Integer idMesaDos) {
        try {
            Mesa mesa = this.getMesaById(idMesaUno);
            Mesa mesa1 = this.getMesaById(idMesaDos);
            Mesa dobleMesa = new Mesa();
            dobleMesa.setPositionMesa(mesa.getPositionMesa());
            dobleMesa.setEstadoMesa(mesa.getEstadoMesa());
            dobleMesa.setNumeroMesa(mesa.getNumeroMesa());
            Mesa mesaSave = this.saveMesa(dobleMesa);
            List<Order> orderList = mesa.getListPedidos();
            orderList.addAll(mesa1.getListPedidos());
            orderList.forEach(order -> {
                order.setMesa(mesaSave);
                this.orderService.saveOrder(order);
            });
            deleteMesaById(idMesaUno);
            deleteMesaById(idMesaDos);
            Mesa result = this.getMesaById(mesaSave.getIdMesa());
            logger.info("Mesas merged: {} and {}", idMesaUno, idMesaDos);
            return result;
        } catch (Exception e) {
            logger.error("Error merging mesas {} and {}: {}", idMesaUno, idMesaDos, e.getMessage());
            throw e;
        }
    }
}
