package com.restaurant.restaurantApi.service.impl;

import com.restaurant.restaurantApi.model.Product;
import com.restaurant.restaurantApi.repo.IProductRepo;
import com.restaurant.restaurantApi.service.inter.IProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductServiceImpl implements IProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final IProductRepo iProductRepo;

    public ProductServiceImpl(IProductRepo iProductRepo) {
        this.iProductRepo = iProductRepo;
    }

    @Override
    public List<Product> filterProductByName(String name) {
        try {
            List<Product> products = this.iProductRepo.findAllProducts(name);
            logger.info("Filtered products by name: {}, found {}", name, products.size());
            return products;
        } catch (Exception e) {
            logger.error("Error filtering products by name {}: {}", name, e.getMessage());
            throw e;
        }
    }
}
