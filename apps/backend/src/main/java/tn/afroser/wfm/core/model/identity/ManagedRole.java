package tn.afroser.wfm.core.model.identity;

import tn.afroser.wfm.core.model.DomainEntity;

import java.util.List;

public interface ManagedRole extends DomainEntity {
    Long getRoleId();

    String getName();

    String getDescription();

    <T extends User> List<T> getAssignedTo();
}
