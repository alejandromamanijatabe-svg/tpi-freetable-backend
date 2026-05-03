package com.restaurant.restaurantApi.service.impl;

import com.restaurant.restaurantApi.enums.OrderStatus;
import com.restaurant.restaurantApi.model.Mesa;
import com.restaurant.restaurantApi.model.Order;
import com.restaurant.restaurantApi.repo.ITableRepo;
import com.restaurant.restaurantApi.repo.IOrderRepo;
import com.restaurant.restaurantApi.repo.IProductRepo;
import com.restaurant.restaurantApi.service.inter.IOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class OrderServiceImpl implements IOrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final IOrderRepo iOrderRepo;
    private final ITableRepo iTableRepo;
    private final IProductRepo productRepo;

    public OrderServiceImpl(IOrderRepo iOrderRepo, ITableRepo iTableRepo, IProductRepo productRepo) {
        this.iOrderRepo = iOrderRepo;
        this.iTableRepo = iTableRepo;
        this.productRepo = productRepo;
    }

    @Override
    public Order saveOrder(Order order) {
        try {
            Order order1 = this.iOrderRepo.save(order);
            this.updateProductosPedidos(order1);
            logger.info("Order saved with id: {}", order1.getIdOrder());
            return order1;
        } catch (Exception e) {
            logger.error("Error saving order: {}", e.getMessage());
            throw e;
        }
    }

    private void updateProductosPedidos(Order order){
        order.getProducts().forEach(product -> {
            try {
                if(this.iOrderRepo.existProductoPedido(order.getIdOrder(),product.getIdProduct()).equals(1)){
                    this.iOrderRepo.updateProductosPedidos(product.getCantProduct(),product.getIdProduct(),order.getIdOrder());
                } else {
                    this.iOrderRepo.saveProductosPedidos(product.getIdProduct(),order.getIdOrder(),
                            product.getCantProduct());
                }
                product.setCantProduct(1);
            } catch (Exception e) {
                logger.error("Error updating product pedido for order {} product {}: {}", order.getIdOrder(), product.getIdProduct(), e.getMessage());
                throw e;
            }
        });
    }

    @Override
    public List<Order> getAllOrdersPagados(Integer idMesa, String from, String to) {
        try {
            List<Order> orders = this.iOrderRepo.findAllByMesaAndStatusOrder(idMesa, from, to);
            orders.forEach(order -> {
                order.setProducts(this.productRepo.findAllProductsByIdOrder(order.getIdOrder()));
            });
            logger.info("Retrieved {} paid orders for mesa {}", orders.size(), idMesa);
            return orders;
        } catch (Exception e) {
            logger.error("Error retrieving paid orders for mesa {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public void deleteOrder(Integer idOrder) {
        try {
            Order order = this.getOrderById(idOrder);
            if(order != null){
                order.deleteMesa();
                this.iOrderRepo.deleteOrderProductosPedidos(idOrder);
                this.iOrderRepo.delete(order);
                logger.info("Order deleted with id: {}", idOrder);
            }
        } catch (Exception e) {
            logger.error("Error deleting order {}: {}", idOrder, e.getMessage());
            throw e;
        }
    }

    @Override
    public Order getOrderById(Integer idOrder) {
        try {
            return this.iOrderRepo.findById(idOrder).orElse(null);
        } catch (Exception e) {
            logger.error("Error retrieving order with id {}: {}", idOrder, e.getMessage());
            throw e;
        }
    }

    @Override
    public Order getPedidoConfirmadoByIdMesa(Integer idMesa) {
        try {
            Mesa mesa = this.iTableRepo.findById(idMesa).orElseThrow(() -> new RuntimeException("Mesa not found"));
            Order pedidoConfirmado = this.findOrderByMesaAndStatusOrder(mesa, OrderStatus.CONFIRMADO);
            if(pedidoConfirmado != null) {
                pedidoConfirmado.getProducts().forEach(product -> {
                    product.setCantProduct(this.getCantProductByIdMesaAndIdProduct(product.getIdProduct(), pedidoConfirmado.getIdOrder()));
                });
            }
            return pedidoConfirmado;
        } catch (Exception e) {
            logger.error("Error retrieving confirmed order for mesa {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    private Integer getCantProductByIdMesaAndIdProduct(Integer idProduct, Integer idOrder){
        try {
            return this.productRepo.getCantProductByIdMesaAndIdProduct(idProduct, idOrder);
        } catch (Exception e) {
            logger.error("Error getting cant product for product {} order {}: {}", idProduct, idOrder, e.getMessage());
            throw e;
        }
    }

    @Override
    public Boolean existsByMesaAndStatusOrder(Mesa mesa, OrderStatus statusOrder){
        try {
            return this.iOrderRepo.existsByMesaAndStatusOrder(mesa, statusOrder.name());
        } catch (Exception e) {
            logger.error("Error checking existence by mesa and status: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Order updateOrder(Mesa mesa, Order order){
        try {
            Order updateOrder;
            if(this.existsByMesaAndStatusOrder(mesa, OrderStatus.CONFIRMADO)){
                updateOrder = this.findOrderByMesaAndStatusOrder(mesa, OrderStatus.CONFIRMADO);
                updateOrder.setProducts(order.getProducts());
                updateOrder = this.saveOrder(updateOrder);
            } else {
                order.setMesa(mesa);
                updateOrder = this.saveOrder(order);
                mesa.addOrder(updateOrder);
            }
            logger.info("Order updated for mesa {}", mesa.getIdMesa());
            return updateOrder;
        } catch (Exception e) {
            logger.error("Error updating order for mesa {}: {}", mesa.getIdMesa(), e.getMessage());
            throw e;
        }
    }

    @Override
    public Order findOrderByMesaAndStatusOrder(Mesa mesa, OrderStatus statusOrder) {
        try {
            return this.iOrderRepo.findByMesaAndStatusOrder(mesa, statusOrder.name());
        } catch (Exception e) {
            logger.error("Error finding order by mesa and status: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Order pagarPedidoByMesaIdMesa(Integer idMesa) {
        try {
            Mesa mesa = this.iTableRepo.findById(idMesa).orElseThrow(() -> new RuntimeException("Mesa not found"));
            Order order = this.iOrderRepo.findByMesaAndStatusOrder(mesa, OrderStatus.CONFIRMADO.name());
            order.setStatusOrder(OrderStatus.PAGADO);
            Order savedOrder = this.iOrderRepo.save(order);
            logger.info("Order paid for mesa {}", idMesa);
            return savedOrder;
        } catch (Exception e) {
            logger.error("Error paying order for mesa {}: {}", idMesa, e.getMessage());
            throw e;
        }
    }

    @Override
    public void deleteOrders(List<Order> orders){
        orders.forEach(order -> {
            this.deleteOrder(order.getIdOrder());
        });
    }

    @Override
    public void deleteOrder(Order order) {
        try {
            this.iOrderRepo.delete(order);
            logger.info("Order deleted: {}", order.getIdOrder());
        } catch (Exception e) {
            logger.error("Error deleting order {}: {}", order.getIdOrder(), e.getMessage());
            throw e;
        }
    }
}
