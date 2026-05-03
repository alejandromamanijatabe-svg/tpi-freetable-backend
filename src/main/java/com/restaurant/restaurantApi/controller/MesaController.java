package com.restaurant.restaurantApi.controller;

import com.restaurant.restaurantApi.dto.Mensaje;
import com.restaurant.restaurantApi.enums.MesaStatus;
import com.restaurant.restaurantApi.model.*;
import com.restaurant.restaurantApi.service.inter.*;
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
@RequestMapping("mesa")
@Tag(name = "Table Controller", description = "API for table management")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class MesaController {

    private static final Logger logger = LoggerFactory.getLogger(MesaController.class);

    private final IMesaService iMesaService;

    public MesaController(IMesaService iMesaService) {
        this.iMesaService = iMesaService;
    }

    @Operation(description = "Given a table, saves it in the database")
    @PostMapping("saveMesa")
    public ResponseEntity<?> saveMesa(@Valid @RequestBody Mesa mesa, BindingResult bindingResult){
        if(bindingResult.hasErrors()) {
            logger.warn("Invalid fields for saving table");
            return new ResponseEntity<>(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        }
        try {
            Mesa savedMesa = this.iMesaService.saveMesa(mesa);
            logger.info("Table saved with id: {}", savedMesa.getIdMesa());
            return new ResponseEntity<>(savedMesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error saving table: {}", e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error saving table"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(description = "Given a tableId, returns the table with that tableId")
    @GetMapping("getMesaById/{idMesa}")
    public ResponseEntity<?> getMesaById(@PathVariable("idMesa") Integer idMesa){
        try {
            Mesa mesa = this.iMesaService.getMesaById(idMesa);
            return new ResponseEntity<>(mesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving table with id {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Table not found"), HttpStatus.NOT_FOUND);
        }
    }

    @Operation(description = "Returns all current tables in the restaurant")
    @GetMapping("findAllMesas")
    public ResponseEntity<?> findAllMesa(){
        try {
            List<Mesa> mesas = this.iMesaService.findAllMesas();
            return new ResponseEntity<>(mesas, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving all tables: {}", e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error retrieving tables"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(description = "Given a tableId and an order, adds the order to the table with that tableId and returns the table with the order added")
    @PutMapping("addOrderMesa/{idMesa}")
    public ResponseEntity<?> addOrderByIdMesa(@PathVariable("idMesa") Integer idMesa, @Valid @RequestBody Order order, BindingResult bindingResult){
        if(bindingResult.hasErrors()) {
            logger.warn("Invalid fields for adding order to table");
            return new ResponseEntity<>(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        }
        try {
            Mesa mesa = this.iMesaService.addOrderByIdMesa(idMesa, order);
            logger.info("Order added to table id: {}", idMesa);
            return new ResponseEntity<>(mesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error adding order to table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error adding order"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("changeEstadoMensa/{idMesa}/{newEstadoMesa}")
    @Operation(description = "Given a tableId and a newTableStatus, updates the status of this table, and returns the table with the updated status")
    public ResponseEntity<?> changeEstadoMesa(@PathVariable("idMesa") Integer idMesa,
                                              @PathVariable("newEstadoMesa") String newEstadoMesa) {
        try {
            MesaStatus status = MesaStatus.valueOf(newEstadoMesa.toUpperCase());
            Mesa mesa = this.iMesaService.changeEstadoMesa(idMesa, status);
            logger.info("Table status changed for id: {}", idMesa);
            return new ResponseEntity<>(mesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error changing status for table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error changing status"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("deleteMesaById/{idMesa}")
    @Operation(description = "Given a tableId, deletes the table with that tableId")
    public ResponseEntity<?> deleteMesaById(@PathVariable("idMesa") Integer idMesa){
        try {
            this.iMesaService.deleteMesaById(idMesa);
            logger.info("Table deleted with id: {}", idMesa);
            return new ResponseEntity<>("Table with that id has been deleted", HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error deleting table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error deleting table"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("updatePositionMesa/{idMesa}/{newPosition}")
    @Operation(description = "Given a tableId and a newPosition, updates the position of the table with that tableId")
    public ResponseEntity<?> updatePositionMesa(@PathVariable("idMesa") Integer idMesa,
                                                @PathVariable("newPosition") Integer position){
        try {
            Mesa updatedMesa = this.iMesaService.updatePositionMesa(idMesa, position);
            logger.info("Table position updated for id: {}", idMesa);
            return new ResponseEntity<>(updatedMesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error updating position for table {}: {}", idMesa, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error updating position"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("juntarMesas/{idMesaUno}/{idMesaDos}")
    @Operation(description = "Given two tableIds, merges the tables and returns the resulting table")
    public ResponseEntity<?> juntarMesas(@PathVariable("idMesaUno") Integer idMesaUno,
                                         @PathVariable("idMesaDos") Integer idMesaDos){
        try {
            Mesa mesa = this.iMesaService.juntarMesas(idMesaUno, idMesaDos);
            logger.info("Tables merged: {} and {}", idMesaUno, idMesaDos);
            return new ResponseEntity<>(mesa, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error merging tables {} and {}: {}", idMesaUno, idMesaDos, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error merging tables"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
