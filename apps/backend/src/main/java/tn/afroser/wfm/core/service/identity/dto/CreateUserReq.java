package tn.afroser.wfm.core.service.identity.dto;

import tn.afroser.wfm.core.model.identity.SystemRole;

import java.util.List;

public record CreateUserReq(
        String fullName,
        String profilePictureUrl,
        String email,
        String username,
        String phoneNumber,
        List<SystemRole> assignedSystemRoles,
        List<ManagedRoleRef> assignedManagedRoles,
        List<UserGroupRef> groupMemberships
) {
}
