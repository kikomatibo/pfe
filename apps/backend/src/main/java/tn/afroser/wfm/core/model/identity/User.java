package tn.afroser.wfm.core.model.identity;

import tn.afroser.wfm.core.model.DomainEntity;

import java.util.List;

public interface User extends DomainEntity {

    // ---------- scalar properties ----------
    Long getUserId();

    String getFullName();

    String getProfilePictureUrl();

    String getEmail();

    String getPhoneNumber();

    String getUsername();

    String getEncryptedPassword();

    boolean isEnabled();

    boolean isTempPassword();


    // ---------- relationships ----------
    List<SystemRole> getAssignedSystemRoles();

    <T extends ManagedRole> List<T> getAssignedManagedRoles();

    <T extends UserGroup> List<T> getGroupMemberships();
}
