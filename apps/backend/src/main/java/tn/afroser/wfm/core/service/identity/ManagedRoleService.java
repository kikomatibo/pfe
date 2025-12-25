package tn.afroser.wfm.core.service.identity;

import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

// ########### MANAGED ROLE SERVICES
public interface ManagedRoleService {
    CreateManagedRoleRes create(CreateManagedRoleReq req, Long requestingUserId);

    UpdateManagedRoleRes update(UpdateManagedRoleReq req, Long requestingUserId);

    DeleteManagedRoleRes delete(Long roleId, Long requestingUserId);

    RestoreDeletedManagedRoleRes restore(Long roleId, Long requestingUserId);

    List<FindManagedRoleRes> findAllRoles(Long requestingUserId);

    List<FindManagedRoleRes> findAllRolesIncludingDeleted(Long requestingUserId);

    FindManagedRoleRes findRoleById(Long roleId, Long requestingUserId);

    FindManagedRoleRes findRoleByIdIncludingDeleted(Long roleId, Long requestingUserId);

    AssignRoleToUserRes assignToUser(Long roleId, Long userId, Long requestingUserId);

    RemoveRoleFromUserRes removeFromUser(Long roleId, Long userId, Long requestingUserId);
}
