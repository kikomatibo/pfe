package tn.afroser.wfm.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.afroser.wfm.identity.entity.UserEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserEntityRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUserId(Long userId);

    Optional<UserEntity> findByUserIdAndSoftDeletedTrue(Long userId);

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByUsernameAndSoftDeletedTrue(String username);

    List<UserEntity> findAllBySoftDeletedFalse();
}
