package ku.restaurant.service;

import jakarta.persistence.EntityExistsException;
import ku.restaurant.dto.SignupRequest;
import ku.restaurant.entity.User;
import ku.restaurant.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UserService {

    private UserRepository userRepository;
    private PasswordEncoder encoder;

    @Autowired
    public UserService(UserRepository userRepository,
                       PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Homework (Lab 4, optional): throw instead of letting the controller check first
    public void createUser(SignupRequest request) {
        if (userRepository.existsByUsername(request.getUsername()))
            throw new EntityExistsException("Error: Username is already taken!");

        User dao = new User();
        dao.setUsername(request.getUsername());
        dao.setPassword(encoder.encode(request.getPassword()));
        dao.setName(request.getName());
        dao.setRole("ROLE_USER");
        dao.setProvider("LOCAL");
        dao.setCreatedAt(Instant.now());

        userRepository.save(dao);
    }

    // Lab 9: Google OAuth users are identified by their e-mail address
    public User findOrCreateGoogleUser(String email, String name) {
        User user = userRepository.findByUsername(email);
        if (user == null) {
            User dao = new User();
            dao.setUsername(email);
            dao.setName(name);
            // Spring's User class requires a non-empty password; it is never used for Google login
            dao.setPassword(encoder.encode("NO_PASSWORD"));
            dao.setRole("ROLE_USER");
            dao.setProvider("GOOGLE");
            dao.setCreatedAt(Instant.now());
            user = userRepository.save(dao);
        }
        return user;
    }
}
