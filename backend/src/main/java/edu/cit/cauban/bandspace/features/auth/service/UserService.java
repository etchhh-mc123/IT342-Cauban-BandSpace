package edu.cit.cauban.bandspace.features.auth.service;

import edu.cit.cauban.bandspace.features.auth.config.SystemSettingsManager;
import edu.cit.cauban.bandspace.features.auth.dto.RegisterRequest;
import edu.cit.cauban.bandspace.features.auth.model.User;
import edu.cit.cauban.bandspace.features.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
        return userRepository.save(user);
    }

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        return user;
    }

    public User updateUserProfile(Long id, User updatedData) {
        return userRepository.findById(id).map(user -> {
            user.setFirstName(updatedData.getFirstName());
            user.setLastName(updatedData.getLastName());
            user.setProfilePicture(updatedData.getProfilePicture());
            if (updatedData.getBandName() != null) {
                user.setBandName(updatedData.getBandName());
            }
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
}