package idgs09.auth_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/alumno")
public class AlumnoController {
    
    @GetMapping("/calificaciones")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> getCalificaciones() {
        return ResponseEntity.ok("Calificaciones del alumno");
    }
    
    @GetMapping("/materias")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> getMateriasInscritas() {
        return ResponseEntity.ok("Materias inscritas del alumno");
    }
    
    @PostMapping("/inscripcion")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> inscribirMateria(@RequestParam Long materiaId) {
        return ResponseEntity.ok("Inscrito a materia con ID: " + materiaId);
    }
    
    @GetMapping("/horario")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> getHorario() {
        return ResponseEntity.ok("Horario de clases del alumno");
    }
    
    @GetMapping("/asistencia")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> getAsistencia() {
        return ResponseEntity.ok("Registro de asistencia del alumno");
    }
    
    @GetMapping("/perfil")
    @PreAuthorize("hasAnyAuthority('admin', 'alumno')")
    public ResponseEntity<?> getPerfil() {
        return ResponseEntity.ok("Perfil del alumno");
    }
    
    @GetMapping("/check-token")
    @PreAuthorize("hasAnyAuthority('alumno')")
    public ResponseEntity<?> checkToken() {
        return ResponseEntity.ok("Hola alumno, tu token es válido y tu rol es correcto");
    }
}
