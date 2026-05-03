package com.restaurant.restaurantApi.service.impl;

import com.restaurant.restaurantApi.model.User;
import com.restaurant.restaurantApi.model.PrimaryUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service("userDetailsService")
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    private final UsuarioServiceImpl usuarioServiceImpl;

    public UserDetailsServiceImpl(UsuarioServiceImpl usuarioServiceImpl) {
        this.usuarioServiceImpl = usuarioServiceImpl;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
        try {
            User user = usuarioServiceImpl.getByNombreUsuario(nombreUsuario)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + nombreUsuario));
            logger.info("User loaded: {}", nombreUsuario);
            return PrimaryUser.build(user);
        } catch (UsernameNotFoundException e) {
            logger.warn("Username not found: {}", nombreUsuario);
            throw e;
        } catch (Exception e) {
            logger.error("Error loading user by username {}: {}", nombreUsuario, e.getMessage());
            throw new UsernameNotFoundException("Error loading user", e);
        }
    }
}
