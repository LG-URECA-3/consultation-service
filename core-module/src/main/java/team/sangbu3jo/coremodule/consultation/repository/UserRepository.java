package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Auth
    Optional<User> findByEmailAndIsActiveTrue(String email);
}
