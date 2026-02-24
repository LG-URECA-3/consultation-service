package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
}
