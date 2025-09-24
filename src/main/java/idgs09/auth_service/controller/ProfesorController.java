package idgs09.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/profesor")
public class ProfesorController {
    
    @GetMapping("/materias")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> getMaterias() {
        return ResponseEntity.ok("Lista de materias - Admin y Profesor");
    }
    
    @PostMapping("/calificaciones")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> asignarCalificacion(@RequestParam Long alumnoId, @RequestParam Double calificacion) {
        return ResponseEntity.ok("Calificación " + calificacion + " asignada al alumno " + alumnoId);
    }
    
    @GetMapping("/alumnos")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> getAlumnos() {
        return ResponseEntity.ok("Lista de alumnos - Admin y Profesor");
    }
    
    @GetMapping("/mis-materias")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> getMisMaterias() {
        return ResponseEntity.ok("Materias asignadas al profesor");
    }
    
    @PostMapping("/asistencia")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> registrarAsistencia(@RequestParam Long alumnoId, @RequestParam boolean presente) {
        return ResponseEntity.ok("Asistencia registrada para alumno " + alumnoId + ": " + (presente ? "Presente" : "Ausente"));
    }
    
    @GetMapping("/check-token")
    @PreAuthorize("hasAnyAuthority('admin', 'profesor')")
    public ResponseEntity<?> checkToken() {
        return ResponseEntity.ok("Hola profesor, tu token es válido y tu rol es correcto");
    }
}
