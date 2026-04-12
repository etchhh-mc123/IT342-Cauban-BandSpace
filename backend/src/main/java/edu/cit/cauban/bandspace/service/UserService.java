package edu.cit.cauban.bandspace.service;

import edu.cit.cauban.bandspace.dto.RegisterRequest;
import edu.cit.cauban.bandspace.model.User;
import edu.cit.cauban.bandspace.repository.UserRepository;
import edu.cit.cauban.bandspace.config.SystemSettingsManager; // Added for Singleton Pattern
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegisterRequest request) {
        // --- DESIGN PATTERN APPLICATION ---
        // Accessing the Singleton instance para global sys rules
        SystemSettingsManager settings = SystemSettingsManager.getInstance();

        // Validate band name length using the Singleton's configuration
        if (request.getBandName() != null &&
                request.getBandName().length() > settings.MAX_BAND_NAME_LENGTH) {
            throw new RuntimeException("Validation Error: Band name exceeds the limit of "
                    + settings.MAX_BAND_NAME_LENGTH + " characters.");
        }
        // ----------------------------------

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setBandName(request.getBandName());
        user.setEmail(request.getEmail());

        // SDD Specification: Hash password before saving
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

    /**
     * NEW: Updates the user's artist profile details.
     * This fixes the error where 'updateUserProfile' could not be resolved in the controller.
     */
    public User updateUserProfile(Long id, User updatedData) {
        return userRepository.findById(id).map(user -> {
            user.setFirstName(updatedData.getFirstName());
            user.setLastName(updatedData.getLastName());
            user.setProfilePicture(updatedData.getProfilePicture());

            // Allow updating the band name as well, keeping the Singleton validation if needed
            if (updatedData.getBandName() != null) {
                SystemSettingsManager settings = SystemSettingsManager.getInstance();
                if (updatedData.getBandName().length() <= settings.MAX_BAND_NAME_LENGTH) {
                    user.setBandName(updatedData.getBandName());
                }
            }

            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}