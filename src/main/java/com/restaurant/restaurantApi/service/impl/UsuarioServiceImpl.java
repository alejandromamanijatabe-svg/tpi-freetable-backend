package com.restaurant.restaurantApi.service.impl;

import com.restaurant.restaurantApi.model.SettingUser;
import com.restaurant.restaurantApi.model.User;
import com.restaurant.restaurantApi.repo.UserRepository;
import com.restaurant.restaurantApi.service.inter.ISettingUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioServiceImpl.class);

    private final UserRepository userRepository;
    private final ISettingUserService iSettingUserService;

    public UsuarioServiceImpl(UserRepository userRepository, ISettingUserService iSettingUserService) {
        this.userRepository = userRepository;
        this.iSettingUserService = iSettingUserService;
    }

    public Optional<User> getByNombreUsuario(String nombreUsuario){
        try {
            return userRepository.findByNombreUsuario(nombreUsuario);
        } catch (Exception e) {
            logger.error("Error finding user by nombreUsuario {}: {}", nombreUsuario, e.getMessage());
            throw e;
        }
    }

    public boolean existsByNombreUsuario(String nombreUsuario){
        try {
            return userRepository.existsByNombreUsuario(nombreUsuario);
        } catch (Exception e) {
            logger.error("Error checking existence by nombreUsuario {}: {}", nombreUsuario, e.getMessage());
            throw e;
        }
    }

    public boolean existsByEmail(String email){
        try {
            return userRepository.existsByEmail(email);
        } catch (Exception e) {
            logger.error("Error checking existence by email {}: {}", email, e.getMessage());
            throw e;
        }
    }

    public User save(User user){
        try {
            User user1 = userRepository.save(user);
            SettingUser settingUser = new SettingUser();
            settingUser.setNombreUsuario(user.getNombreUsuario());
            settingUser.setCantMesas(10);
            this.iSettingUserService.saveSettingUser(settingUser);
            logger.info("User saved with id: {}", user1.getId());
            return user1;
        } catch (Exception e) {
            logger.error("Error saving user: {}", e.getMessage());
            throw e;
        }
    }
}
