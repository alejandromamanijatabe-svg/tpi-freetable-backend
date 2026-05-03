package com.restaurant.restaurantApi.service.inter;

import com.restaurant.restaurantApi.model.Rol;
import com.restaurant.restaurantApi.enums.RolNombre;
import com.restaurant.restaurantApi.repo.RolRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class RolService {

    private static final Logger logger = LoggerFactory.getLogger(RolService.class);

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    public Optional<Rol> getByRolNombre(RolNombre rolNombre){
        try {
            Optional<Rol> rol = rolRepository.findByRolNombre(rolNombre);
            if (rol.isEmpty()) {
                logger.warn("Rol not found for nombre: {}", rolNombre);
            }
            return rol;
        } catch (Exception e) {
            logger.error("Error finding rol by nombre {}: {}", rolNombre, e.getMessage());
            throw e;
        }
    }

    public Rol save(Rol rol){
        try {
            Rol saved = this.rolRepository.save(rol);
            logger.info("Rol saved with id: {}", saved.getId());
            return saved;
        } catch (Exception e) {
            logger.error("Error saving rol: {}", e.getMessage());
            throw e;
        }
    }
}
