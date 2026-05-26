package edu.cit.cauban.bandspace.features.auth.repository;

import edu.cit.cauban.bandspace.features.auth.model.User;
import edu.cit.cauban.bandspace.features.auth.model.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);
    Optional<VerificationToken> findByUser(User user);
}
