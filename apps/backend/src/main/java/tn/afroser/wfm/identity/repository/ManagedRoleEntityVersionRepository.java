package tn.afroser.wfm.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.afroser.wfm.identity.entity.ManagedRoleVersionEntity;

@Repository
public interface ManagedRoleEntityVersionRepository extends JpaRepository<ManagedRoleVersionEntity, Long> {

}
