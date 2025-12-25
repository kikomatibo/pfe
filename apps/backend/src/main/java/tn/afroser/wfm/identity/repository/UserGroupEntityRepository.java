package tn.afroser.wfm.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.afroser.wfm.identity.entity.UserGroupEntity;

@Repository
public interface UserGroupEntityRepository extends JpaRepository<UserGroupEntity, Long> {

}
