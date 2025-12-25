package tn.afroser.wfm.identity.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.service.identity.UserGroupService;
import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

@Service
@Transactional
public class UserGroupServiceImpl implements UserGroupService {
    @Override
    public CreateUserGroupRes create(CreateUserGroupReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public UpdateUserGroupRes update(UpdateUserGroupReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public DeleteUserGroupRes delete(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public RestoreDeletedUserGroupRes restore(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindUserGroupRes> findAllGroups(Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindUserGroupRes> findAllGroupsIncludingDeleted(Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserGroupRes findGroupById(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserGroupRes findGroupByIdIncludingDeleted(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public AssignUserToGroupRes assignUser(Long groupId, Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public AssignUserToGroupRes assignUserToGroups(List<Long> groupId, Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public RemoveUserFromGroupRes removeUser(Long groupId, Long userId, Long requestingUserId) {
        return null;
    }
}
