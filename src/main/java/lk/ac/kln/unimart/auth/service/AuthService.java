package lk.ac.kln.unimart.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.ac.kln.unimart.auth.dto.AuthResponse;
import lk.ac.kln.unimart.auth.dto.LoginRequest;
import lk.ac.kln.unimart.auth.dto.RegisterRequest;
import lk.ac.kln.unimart.common.exception.BadRequestException;
import lk.ac.kln.unimart.common.exception.ConflictException;
import lk.ac.kln.unimart.security.JwtTokenProvider;
import lk.ac.kln.unimart.user.model.Role;
import lk.ac.kln.unimart.user.model.User;
import lk.ac.kln.unimart.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.universityEmail().trim().toLowerCase();
        if (!email.endsWith("@stu.kln.ac.lk") && !email.endsWith("@kln.ac.lk")) {
            throw new BadRequestException("Must use a valid university email address");
        }

        if (users.existsByUniversityEmail(email)) {
            throw new ConflictException("User with this university email already exists");
        }

        User user = new User();
        user.setUniversityEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.STUDENT);
        user.setEmailVerified(true);
        users.save(user);

        String token = tokenProvider.generateToken(email);
        return new AuthResponse(token);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = users.findByUniversityEmail(email)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(email);
        return new AuthResponse(token);
    }
}
