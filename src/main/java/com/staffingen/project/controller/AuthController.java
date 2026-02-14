package com.staffingen.project.controller;

import com.staffingen.project.model.RefreshToken;
import com.staffingen.project.model.User;
import com.staffingen.project.repository.UserRepository;
import com.staffingen.project.repository.PasswordResetOtpRepository;
import com.staffingen.project.model.PasswordResetOtp;
import com.staffingen.project.service.RefreshTokenService;
import com.staffingen.project.service.EmailService;
import com.staffingen.project.util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    // Token validation endpoint — requires valid JWT (not in permitAll paths)
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken() {
        // If this endpoint is reached, the JWT filter has already validated the token
        return ResponseEntity.ok(Map.of("valid", true));
    }

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Email is already in use!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(user.getRole() != null ? user.getRole() : "candidate");
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("username");
        String password = credentials.get("password");

        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
            );
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid email or password"));
        }

        User user = userRepository.findByEmail(email).get();
        String role = user.getRole();
        String token = jwtUtils.generateToken(email, role);

        // Generate refresh token
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(email);

        return ResponseEntity.ok(Map.of(
            "token", token,
            "refreshToken", refreshToken.getToken(),
            "role", role
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> body) {
        String requestRefreshToken = body.get("refreshToken");

        Optional<RefreshToken> tokenOpt = refreshTokenService.findByToken(requestRefreshToken);

        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("message", "Refresh token not found"));
        }

        RefreshToken refreshToken = tokenOpt.get();

        if (refreshTokenService.isTokenExpired(refreshToken)) {
            refreshTokenService.deleteByUserEmail(refreshToken.getUserEmail());
            return ResponseEntity.status(401).body(Map.of("message", "Refresh token expired. Please login again."));
        }

        // Generate new JWT
        User user = userRepository.findByEmail(refreshToken.getUserEmail()).get();
        String newToken = jwtUtils.generateToken(user.getEmail(), user.getRole());

        // Rotate refresh token
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getEmail());

        return ResponseEntity.ok(Map.of(
            "token", newToken,
            "refreshToken", newRefreshToken.getToken(),
            "role", user.getRole()
        ));
    }

    // ==================== FORGOT PASSWORD FLOW ====================

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "No account found with this email"));
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));

        // Save OTP to database
        PasswordResetOtp otpEntity = new PasswordResetOtp();
        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(10));
        otpEntity.setUsed(false);
        otpRepository.save(otpEntity);

        // Send OTP email
        emailService.sendOtpEmail(email, otp);

        return ResponseEntity.ok(Map.of("message", "OTP sent to your email"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String otp = body.get("otp");

        Optional<PasswordResetOtp> otpOpt = otpRepository.findByEmailAndOtpAndUsedFalse(email, otp);

        if (otpOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid OTP"));
        }

        PasswordResetOtp otpEntity = otpOpt.get();

        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(Map.of("message", "OTP has expired. Please request a new one."));
        }

        return ResponseEntity.ok(Map.of("message", "OTP verified successfully", "verified", true));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String otp = body.get("otp");
        String newPassword = body.get("newPassword");

        Optional<PasswordResetOtp> otpOpt = otpRepository.findByEmailAndOtpAndUsedFalse(email, otp);

        if (otpOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or already used OTP"));
        }

        PasswordResetOtp otpEntity = otpOpt.get();

        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body(Map.of("message", "OTP has expired"));
        }

        // Mark OTP as used
        otpEntity.setUsed(true);
        otpRepository.save(otpEntity);

        // Update password (BCrypt encoded)
        User user = userRepository.findByEmail(email).get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Password reset successfully! You can now login."));
    }
}