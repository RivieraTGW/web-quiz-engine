package engine.service.impl;

import java.util.Locale;
import jakarta.transaction.Transactional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import engine.dto.RegisterRequest;
import engine.exception.EmailAlreadyUsedException;
import engine.model.User;
import engine.repository.UserRepository;
import engine.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        String password = request.password();

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        try {
            userRepository.save(new User(email, passwordEncoder.encode(password)));
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException();
        }
    }
}
