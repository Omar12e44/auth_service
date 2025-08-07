package idgs09.auth_service.controller;

import idgs09.auth_service.Dto.JwtResponse;
import idgs09.auth_service.Dto.LoginRequest;
import idgs09.auth_service.Dto.SignupRequest;
import idgs09.auth_service.Model.User;
import idgs09.auth_service.Service.AuthService;
import idgs09.auth_service.Service.UserService;
import idgs09.auth_service.Util.JwtUtils;
import idgs09.auth_service.Service.TokenBlacklistService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

     @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserService userService;

    @Autowired
    AuthService authService;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    TokenBlacklistService tokenBlacklistService;

@PostMapping("/login")
public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
    try {
        System.out.println("🚀 Intentando login para: " + loginRequest.getUsername());
        
        // Autenticación
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        System.out.println("✅ Autenticación exitosa");
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Obtener datos del usuario
        User user = authService.findByUsername(loginRequest.getUsername());
        String role = user.getRole().getName();
        
        // Generar JWT con rol
        String jwt = jwtUtils.generateJwtToken(loginRequest.getUsername(), user.getRole().getName());
        System.out.println("🎟️ JWT generado: " + jwt.substring(0, 20) + "...");

        JwtResponse response = new JwtResponse(jwt, 
                                             user.getId(),
                                             user.getUsername(), 
                                             user.getEmail(),
                                             user.getNombre(),
                                             user.getApellido(),
                                             role);

                                             System.out.println("🎉 Login completado exitosamente");
        return ResponseEntity.ok(response);
        
    } catch (BadCredentialsException e) {
        System.out.println("❌ Credenciales incorrectas para: " + loginRequest.getUsername());
        Map<String, String> error = new HashMap<>();
        error.put("error", "Credenciales inválidas");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        
    } catch (Exception e) {
        System.out.println("❌ Error en login: " + e.getMessage());
        e.printStackTrace();
        Map<String, String> error = new HashMap<>();
        error.put("error", "Error interno del servidor");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        Map<String, String> response = new HashMap<>();
        
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            response.put("error", "El nombre de usuario ya está en uso");
            return ResponseEntity.badRequest().body(response);
        }

        if (userService.existsByEmail(signUpRequest.getEmail())) {
            response.put("error", "El email ya está en uso");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            User user = userService.createUser(signUpRequest);
            response.put("message", "Usuario registrado exitosamente");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("❌ Error al registrar usuario: " + e.getMessage());
            response.put("error", "Error al registrar usuario");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                
                if (jwtUtils.validateJwtToken(jwtToken)) {
                    String username = jwtUtils.getUserNameFromJwtToken(jwtToken);
                    User user = authService.findByUsername(username);
                    
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("id", user.getId());
                    userInfo.put("username", user.getUsername());
                    userInfo.put("email", user.getEmail());
                    userInfo.put("nombre", user.getNombre());
                    userInfo.put("apellido", user.getApellido());
                    userInfo.put("activo", user.isActivo());
                    userInfo.put("role", user.getRole().getName());
                    
                    return ResponseEntity.ok(userInfo);
                }
            }
            
            Map<String, String> error = new HashMap<>();
            error.put("error", "Token inválido");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Token inválido o expirado");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<?> getUserInfo(@PathVariable String username) {
        try {
            User user = authService.findByUsername(username);
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("nombre", user.getNombre());
            userInfo.put("apellido", user.getApellido());
            userInfo.put("telefono", user.getTelefono());
            userInfo.put("activo", user.isActivo());
            userInfo.put("fechaCreacion", user.getFechaCreacion());
            userInfo.put("role", user.getRole().getName());
            
            return ResponseEntity.ok(userInfo);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Usuario no encontrado");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }


    @PostMapping("/logout")
public ResponseEntity<?> logoutUser(@RequestBody Map<String, String> request, 
                                   @RequestHeader(value = "Authorization", required = false) String token) {
    try {
        String username = request.get("username");
        
        if (username == null || username.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Username es requerido");
            return ResponseEntity.badRequest().body(error);
        }
        
        // Verificar que el usuario existe
        User user = authService.findByUsername(username);
        
        // Si hay token, verificar que coincida con el usuario y agregarlo a blacklist
        if (token != null && token.startsWith("Bearer ")) {
            String jwtToken = token.substring(7);
            
            if (jwtUtils.validateJwtToken(jwtToken)) {
                String tokenUsername = jwtUtils.getUserNameFromJwtToken(jwtToken);
                
                if (!tokenUsername.equals(username)) {
                    Map<String, String> error = new HashMap<>();
                    error.put("error", "Token no corresponde al usuario especificado");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
                }
                
                tokenBlacklistService.blacklistToken(jwtToken);
            }
        }
        
        // Limpiar contexto de seguridad
        SecurityContextHolder.clearContext();
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Sesión cerrada exitosamente");
        response.put("username", username);
        response.put("userId", user.getId());
        response.put("email", user.getEmail());
        response.put("sessionDestroyed", true);
        response.put("tokenRevoked", token != null && token.startsWith("Bearer "));
        response.put("timestamp", System.currentTimeMillis());
        
        System.out.println("🚪 Sesión destruida para usuario: " + username + " (ID: " + user.getId() + ")");
        
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.out.println("❌ Error en logout: " + e.getMessage());
        Map<String, String> error = new HashMap<>();
        error.put("error", "Error cerrando sesión: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

    @GetMapping("/verify")
    public ResponseEntity<?> verifyService() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "auth-service");
        response.put("status", "running");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test")
    public ResponseEntity<?> test() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Auth service funcionando correctamente");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/blacklist/status")
    public ResponseEntity<?> getBlacklistStatus() {
    Map<String, Object> response = new HashMap<>();
    response.put("blacklistedTokens", tokenBlacklistService.getBlacklistSize());
    response.put("message", "Estado de la blacklist");
    return ResponseEntity.ok(response);
}
}
