package tn.afroser.wfm.identity.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.service.identity.ManagedRoleService;
import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

@Service
@Transactional
public class ManagedRoleServiceImpl implements ManagedRoleService {

    @Override
    public CreateManagedRoleRes create(CreateManagedRoleReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public UpdateManagedRoleRes update(UpdateManagedRoleReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public DeleteManagedRoleRes delete(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public RestoreDeletedManagedRoleRes restore(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindManagedRoleRes> findAllRoles(Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindManagedRoleRes> findAllRolesIncludingDeleted(Long requestingUserId) {
        return null;
    }

    @Override
    public FindManagedRoleRes findRoleById(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindManagedRoleRes findRoleByIdIncludingDeleted(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public AssignRoleToUserRes assignToUser(Long roleId, Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public RemoveRoleFromUserRes removeFromUser(Long roleId, Long userId, Long requestingUserId) {
        return null;
    }
}
