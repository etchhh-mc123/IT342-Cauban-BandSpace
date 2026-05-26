package edu.cit.cauban.bandspace.features.auth.service;

import edu.cit.cauban.bandspace.features.auth.config.SystemSettingsManager;
import edu.cit.cauban.bandspace.features.auth.dto.RegisterRequest;
import edu.cit.cauban.bandspace.features.auth.model.User;
import edu.cit.cauban.bandspace.features.auth.model.VerificationToken;
import edu.cit.cauban.bandspace.features.auth.repository.UserRepository;
import edu.cit.cauban.bandspace.features.auth.repository.VerificationTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       VerificationTokenRepository tokenRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    // --- NEW: Fetch fresh user data ---
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User registerUser(RegisterRequest request) {
        SystemSettingsManager settings = SystemSettingsManager.getInstance();
        if (request.getBandName() != null && request.getBandName().length() > settings.MAX_BAND_NAME_LENGTH) {
            throw new RuntimeException("Validation Error: Band name exceeds the limit");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setBandName(request.getBandName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setVerified(false); // They must verify their email
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        
        User savedUser = userRepository.save(user);
        
        // Generate and send verification token
        VerificationToken verificationToken = new VerificationToken(savedUser);
        tokenRepository.save(verificationToken);
        emailService.sendVerificationEmail(savedUser.getEmail(), savedUser.getFirstName(), verificationToken.getToken());
        
        return savedUser;
    }

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        // Note: Verification is optional for login. Users are nudged to verify from their Profile page.
        return user;
    }

    public User authenticateWithGoogle(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<String> entity = new HttpEntity<>("parameters", headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    "https://www.googleapis.com/oauth2/v3/userinfo", 
                    HttpMethod.GET, 
                    entity, 
                    Map.class);
            
            Map<String, Object> payload = response.getBody();
            if (payload == null || !payload.containsKey("email")) {
                throw new RuntimeException("Invalid Google token");
            }
            
            String email = (String) payload.get("email");
            String givenName = (String) payload.get("given_name");
            String familyName = (String) payload.get("family_name");
            
            return userRepository.findByEmail(email).orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setFirstName(givenName != null ? givenName : "Musician");
                newUser.setLastName(familyName != null ? familyName : "");
                // Give them a random password since they login with Google
                newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                newUser.setVerified(true); // Google emails are already verified
                return userRepository.save(newUser);
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify Google token: " + e.getMessage());
        }
    }

    public User updateUserProfile(Long id, User updatedData) {
        return userRepository.findById(id).map(user -> {
            if (updatedData.getFirstName() != null) user.setFirstName(updatedData.getFirstName());
            if (updatedData.getLastName() != null) user.setLastName(updatedData.getLastName());
            if (updatedData.getProfilePicture() != null) user.setProfilePicture(updatedData.getProfilePicture());
            if (updatedData.getBandName() != null) user.setBandName(updatedData.getBandName());
            // Allow role promotion (e.g. ROLE_USER → ROLE_ADMIN) during admin registration
            if (updatedData.getRole() != null) user.setRole(updatedData.getRole());
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public String updateProfilePicture(Long id, MultipartFile file) throws IOException {
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String fileName = id + "_" + System.currentTimeMillis() + ".jpg";
        Path filePath = Paths.get(uploadDir + fileName);
        Files.write(filePath, file.getBytes());
        String fileRelativePath = "/uploads/" + fileName;
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setProfilePicture(fileRelativePath);
        userRepository.save(user);
        return fileRelativePath;
    }

    @Transactional
    public void verifyEmailToken(String token) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (verificationToken.getExpiryDate().isBefore(java.time.LocalDateTime.now())) {
            throw new RuntimeException("Verification token has expired");
        }

        User user = verificationToken.getUser();
        user.setVerified(true);
        userRepository.save(user);

        // Delete token after use
        tokenRepository.delete(verificationToken);
    }

    @Transactional
    public void resendVerificationEmail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.isVerified()) {
            throw new RuntimeException("This account is already verified.");
        }
        // Delete any existing token for this user before creating a new one
        tokenRepository.findByUser(user).ifPresent(tokenRepository::delete);

        VerificationToken newToken = new VerificationToken(user);
        tokenRepository.save(newToken);
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), newToken.getToken());
    }
}