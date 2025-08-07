package idgs09.auth_service.Service;

import idgs09.auth_service.Dto.SignupRequest;
import idgs09.auth_service.Model.Role;
import idgs09.auth_service.Model.User;
import idgs09.auth_service.Repository.RoleRepository;
import idgs09.auth_service.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;


@Service
public class UserService {
     @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepository roleRepository;
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameAndActivoTrue(username);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public User createUser(SignupRequest signUpRequest) {
        User user = new User(
            signUpRequest.getUsername(),
            signUpRequest.getEmail(),
            passwordEncoder.encode(signUpRequest.getPassword())
        );
        
        user.setNombre(signUpRequest.getNombre());
        user.setApellido(signUpRequest.getApellido());
        user.setTelefono(signUpRequest.getTelefono());
        
        // Buscar el Role por ID y asignarlo
        if (signUpRequest.getRuleId() != null) {
            Optional<Role> role = roleRepository.findById(signUpRequest.getRuleId());
            if (role.isPresent()) {
                user.setRole(role.get());
            }
        }
        
        return userRepository.save(user);
    }
    
    public User saveUser(User user) {
        return userRepository.save(user);
    }
    
}

