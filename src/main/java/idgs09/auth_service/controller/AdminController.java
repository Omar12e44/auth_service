package idgs09.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/admin")
public class AdminController {
    
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok("Lista de todos los usuarios - Solo admin");
    }
    
    @PostMapping("/users")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> createUser() {
        return ResponseEntity.ok("Usuario creado por admin");
    }
    
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        return ResponseEntity.ok("Usuario eliminado por admin con ID: " + id);
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> getSystemStats() {
        return ResponseEntity.ok("Estadísticas del sistema - Solo admin");
    }
    
    @PutMapping("/users/{id}/role")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> changeUserRole(@PathVariable Long id, @RequestParam String role) {
        return ResponseEntity.ok("Rol cambiado para usuario " + id + " a: " + role);
    }
    
    @GetMapping("/check-token")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> checkToken() {
        return ResponseEntity.ok("Hola admin, tu token es válido y tu rol es correcto");
    }
}
