package com.restaurant.restaurantApi.controller;

import com.restaurant.restaurantApi.dto.Mensaje;
import com.restaurant.restaurantApi.dto.JwtDto;
import com.restaurant.restaurantApi.dto.LoginUsuario;
import com.restaurant.restaurantApi.dto.NuevoUsuario;
import com.restaurant.restaurantApi.model.Rol;
import com.restaurant.restaurantApi.model.User;
import com.restaurant.restaurantApi.model.PrimaryUser;
import com.restaurant.restaurantApi.enums.RolNombre;
import com.restaurant.restaurantApi.jwt.JwtProvider;
import com.restaurant.restaurantApi.service.inter.RolService;
import com.restaurant.restaurantApi.service.impl.UsuarioServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UsuarioServiceImpl usuarioServiceImpl;
    private final RolService rolService;
    private final JwtProvider jwtProvider;

    public AuthController(PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                         UsuarioServiceImpl usuarioServiceImpl, RolService rolService, JwtProvider jwtProvider) {
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.usuarioServiceImpl = usuarioServiceImpl;
        this.rolService = rolService;
        this.jwtProvider = jwtProvider;
    }

    @PostMapping("/nuevo")
    public ResponseEntity<?> nuevo(@Valid @RequestBody NuevoUsuario nuevoUsuario, BindingResult bindingResult){
        if(bindingResult.hasErrors())
            return new ResponseEntity(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        if(usuarioServiceImpl.existsByNombreUsuario(nuevoUsuario.getNombreUsuario()))
            return new ResponseEntity(new Mensaje("Username already exists"), HttpStatus.BAD_REQUEST);
        if(usuarioServiceImpl.existsByEmail(nuevoUsuario.getEmail()))
            return new ResponseEntity(new Mensaje("Email already exists"), HttpStatus.BAD_REQUEST);
        User user =
                new User(nuevoUsuario.getNombre(), nuevoUsuario.getNombreUsuario(), nuevoUsuario.getEmail(),
                        passwordEncoder.encode(nuevoUsuario.getPassword()));
        Rol rol = rolService.getByRolNombre(RolNombre.ROLE_USER).orElseThrow(() -> new RuntimeException("Default role not found"));
        user.setRol(rol);
        usuarioServiceImpl.save(user);
        logger.info("User registered: {}", user.getNombreUsuario());
        return new ResponseEntity(new Mensaje("User saved"), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginUsuario loginUsuario, BindingResult bindingResult){
        if(bindingResult.hasErrors())
            return new ResponseEntity(new Mensaje("Invalid fields"), HttpStatus.BAD_REQUEST);
        Authentication authentication =
                authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginUsuario.getNombreUsuario(), loginUsuario.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateToken(authentication);
        PrimaryUser primaryUser = (PrimaryUser) authentication.getPrincipal();
        JwtDto jwtDto = new JwtDto(jwt, primaryUser.getUsername(), primaryUser.getRol().getRolNombre().toString());
        logger.info("User logged in: {}", primaryUser.getUsername());
        return new ResponseEntity(jwtDto, HttpStatus.OK);
    }
}
