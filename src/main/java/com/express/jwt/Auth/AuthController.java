package com.express.jwt.auth;

import com.express.jwt.entity.ERole;
import com.express.jwt.entity.RoleEntity;
import com.express.jwt.entity.UserEntity;
import com.express.jwt.entity.request.LoginRequest;
import com.express.jwt.entity.request.RegisterRequest;
import com.express.jwt.jwt.JwtResponse;
import com.express.jwt.jwt.JwtUtils;
import com.express.jwt.repository.RoleRepository;
import com.express.jwt.repository.UserRepository;
import com.express.jwt.service.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/hello")
    public ResponseEntity<List<UserEntity>> hello() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/login")
    public JwtResponse authenticateUser(@RequestBody LoginRequest loginRequest) {

        // Autenticación usando Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // Guardar la autenticación en el contexto
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Obtener detalles del usuario autenticado
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        // Generar token JWT
        String jwt = jwtUtils.generateJwtToken(userDetails);

        // Obtener roles del usuario
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .toList();

        return new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), Set.copyOf(roles));
    }

    @PostMapping("/register")
    public String registerUser(@RequestBody RegisterRequest signUpRequest) {

        // 1. Validar si el username ya existe
        if(userRepository.existsByUsername(signUpRequest.getUsername())) {
            return "Error: El usuario ya existe!";
        }

        // 2. Crear un nuevo usuario
        UserEntity user = new UserEntity();
        user.setUsername(signUpRequest.getUsername());

        // ⚠️ Encriptar la contraseña
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));

        // 3. Asignar roles
        Set<RoleEntity> roles = new HashSet<>();

        if(signUpRequest.getRoles() == null || signUpRequest.getRoles().isEmpty()) {
            // Por defecto asigna rol USER
            RoleEntity userRole = roleRepository.findByName(ERole.USER);
            roles.add(userRole);
        } else {
            signUpRequest.getRoles().forEach(role -> {
                if(role.equalsIgnoreCase("ADMIN")) {
                    RoleEntity adminRole = roleRepository.findByName(ERole.ADMIN);
                    roles.add(adminRole);
                } else {
                    RoleEntity userRole = roleRepository.findByName(ERole.USER);
                    roles.add(userRole);
                }
            });
        }

        user.setRoles(roles);

        // 4. Guardar en la base de datos
        userRepository.save(user);

        return "Usuario registrado correctamente!";
    }

}
