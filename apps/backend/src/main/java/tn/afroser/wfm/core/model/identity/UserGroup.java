package tn.afroser.wfm.core.model.identity;

import tn.afroser.wfm.core.model.DomainEntity;

import java.util.List;

public interface UserGroup extends DomainEntity {
    Long getGroupId();

    String getName();

    String getDescription();

    <T extends User> List<T> getMembers();
}
