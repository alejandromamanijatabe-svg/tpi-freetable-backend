package com.restaurant.restaurantApi.controller;

import com.restaurant.restaurantApi.dto.Mensaje;
import com.restaurant.restaurantApi.model.Product;
import com.restaurant.restaurantApi.service.inter.IProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("product")
@Tag(name = "Product Controller", description = "API for product management")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final IProductService iProductService;

    public ProductController(IProductService iProductService) {
        this.iProductService = iProductService;
    }

    @Operation(description = "Returns all products that contain at least that letter or word in their name")
    @GetMapping("getFilterProductByName/{name}")
    public ResponseEntity<?> filterProductByName(@PathVariable("name") String name){
        try {
            List<Product> products = this.iProductService.filterProductByName(name);
            logger.info("Filtered products by name: {}", name);
            return new ResponseEntity<>(products, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error filtering products by name {}: {}", name, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error retrieving products"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
