package com.restaurant.restaurantApi.service.impl;

import com.restaurant.restaurantApi.model.SettingUser;
import com.restaurant.restaurantApi.repo.ISettingUserRepo;
import com.restaurant.restaurantApi.service.inter.ISettingUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SettingUserServiceImpl implements ISettingUserService {

    private static final Logger logger = LoggerFactory.getLogger(SettingUserServiceImpl.class);

    private final ISettingUserRepo settingUserRepo;

    public SettingUserServiceImpl(ISettingUserRepo settingUserRepo) {
        this.settingUserRepo = settingUserRepo;
    }

    @Override
    public SettingUser saveSettingUser(SettingUser settingUser) {
        try {
            SettingUser saved = settingUserRepo.save(settingUser);
            logger.info("SettingUser saved for username: {}", settingUser.getNombreUsuario());
            return saved;
        } catch (Exception e) {
            logger.error("Error saving SettingUser: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public SettingUser findByUsername(String username) {
        try {
            SettingUser settingUser = settingUserRepo.findByNombreUsuario(username);
            if (settingUser == null) {
                logger.warn("SettingUser not found for username: {}", username);
            }
            return settingUser;
        } catch (Exception e) {
            logger.error("Error finding SettingUser by username {}: {}", username, e.getMessage());
            throw e;
        }
    }
}
