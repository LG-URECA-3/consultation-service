package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.IssueCategory;
import team.sangbu3jo.coremodule.consultation.domain.IssueType;

import java.util.Optional;

public interface IssueTypeRepository extends JpaRepository<IssueType, Long> {

    Optional<IssueType> findByCategoryCodeAndIssueTypeName(IssueCategory categoryCode, String issueTypeName);
}
