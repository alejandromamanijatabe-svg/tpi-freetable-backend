package com.restaurant.restaurantApi.controller;

import com.restaurant.restaurantApi.dto.Mensaje;
import com.restaurant.restaurantApi.model.SettingUser;
import com.restaurant.restaurantApi.service.inter.ISettingUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("setting")
@Tag(name = "Setting User Controller", description = "API for user settings management")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class SettingUserController {

    private static final Logger logger = LoggerFactory.getLogger(SettingUserController.class);

    private final ISettingUserService iSettingUserService;

    public SettingUserController(ISettingUserService iSettingUserService) {
        this.iSettingUserService = iSettingUserService;
    }

    @Operation(description = "Given a username, returns the settings for that user")
    @GetMapping("getSettingByUsername/{username}")
    public ResponseEntity<?> getSettingByUsername(@PathVariable String username){
        try {
            SettingUser settingUser = this.iSettingUserService.findByUsername(username);
            return new ResponseEntity<>(settingUser, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving settings for username {}: {}", username, e.getMessage());
            return new ResponseEntity<>(new Mensaje("Settings not found"), HttpStatus.NOT_FOUND);
        }
    }

    @Operation(description = "Saves the user settings")
    @PostMapping("saveSettingUser")
    public ResponseEntity<?> saveSettingUser(@Valid @RequestBody SettingUser settingUser, BindingResult bindingResult){
        if(bindingResult.hasErrors()) {
            logger.warn("Invalid fields for saving user settings");
            return new ResponseEntity<>(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        }
        try {
            SettingUser savedSetting = this.iSettingUserService.saveSettingUser(settingUser);
            logger.info("User settings saved for username: {}", settingUser.getNombreUsuario());
            return new ResponseEntity<>(savedSetting, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error saving user settings: {}", e.getMessage());
            return new ResponseEntity<>(new Mensaje("Error saving settings"), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
