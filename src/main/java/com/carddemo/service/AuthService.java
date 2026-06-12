package com.carddemo.service;

import com.carddemo.model.dto.LoginRequest;
import com.carddemo.model.dto.LoginResponse;
import com.carddemo.model.entity.User;
import com.carddemo.repository.UserRepository;
import com.carddemo.security.JwtTokenProvider;
import org.springframework.stereotype.Service;

/**
 * Replaces COSGN00C.CBL — Sign-on screen logic.
 *
 * <p>Original COBOL flow:
 * <ol>
 *   <li>RECEIVE MAP COSGN0A — get userId and password from terminal</li>
 *   <li>Validate non-empty (USERIDI/PASSWDI != SPACES/LOW-VALUES)</li>
 *   <li>UPPER-CASE both fields</li>
 *   <li>READ USRSEC DATASET by userId (RIDFLD = WS-USER-ID)</li>
 *   <li>Compare SEC-USR-PWD with entered password</li>
 *   <li>On match: populate COMMAREA, XCTL to COADM01C (admin) or COMEN01C (user)</li>
 *   <li>On RESP=13 (not found): "User not found" message</li>
 *   <li>On wrong password: "Wrong Password" message</li>
 * </ol>
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        String userId = request.userId().toUpperCase().trim();
        String password = request.password().toUpperCase().trim();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found. Try again ..."));

        if (!user.getPassword().trim().equalsIgnoreCase(password)) {
            throw new IllegalArgumentException("Wrong Password. Try again ...");
        }

        String token = jwtTokenProvider.generateToken(userId, user.getUserType());
        String userTypeDisplay = "A".equals(user.getUserType()) ? "ADMIN" : "USER";

        return new LoginResponse(
                token,
                user.getUserId().trim(),
                userTypeDisplay,
                user.getFirstName().trim(),
                user.getLastName().trim()
        );
    }
}
