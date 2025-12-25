package tn.afroser.wfm.core.service.identity.dto;

import tn.afroser.wfm.core.model.identity.SystemRole;

import java.time.Instant;
import java.util.List;

public record FindUserRes(
        Long userId,
        boolean softDeleted,
        boolean enabled,
        boolean tempPassword,
        String fullName,
        String profilePictureUrl,
        String email,
        String phoneNumber,
        String username,
        List<SystemRole> assignedSystemRoles,
        List<ManagedRoleRef> managedRoleRefs,
        List<UserGroupRef> userGroupRefs,

        // USER AUDIT DATA
        Instant createdAt,
        UserRef createdBy,
        Instant updatedAt,
        UserRef updatedBy,

        // USER VERSION AND USER VERSION AUDIT DATA
        Long versionId,
        Long versionNumber,
        Instant versionCreatedAt,
        UserRef versionCreatedBy,
        Instant versionUpdatedAt,
        UserRef versionUpdatedBy,
        List<Long> versionIds

) {
}
