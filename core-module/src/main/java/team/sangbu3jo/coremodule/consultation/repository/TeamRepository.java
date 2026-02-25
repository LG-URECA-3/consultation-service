package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.Team;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    Optional<Team> findByTeamName(String teamName);
}
