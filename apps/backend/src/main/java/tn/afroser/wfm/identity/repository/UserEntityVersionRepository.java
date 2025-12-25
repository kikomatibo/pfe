package tn.afroser.wfm.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.afroser.wfm.identity.entity.UserVersionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserEntityVersionRepository extends JpaRepository<UserVersionEntity, Long> {
    List<UserVersionEntity> findByUserId(Long userId);

    Optional<UserVersionEntity> findByVersionId(Long userId);

    Optional<UserVersionEntity> findByUserIdAndSoftDeletedTrue(Long userId);

    Optional<UserVersionEntity> findByUsername(String username);
}
