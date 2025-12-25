package tn.afroser.wfm.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.afroser.wfm.identity.entity.UserGroupVersionEntity;

@Repository
public interface UserGroupEntityVersionRepository extends JpaRepository<UserGroupVersionEntity, Long> {

}
