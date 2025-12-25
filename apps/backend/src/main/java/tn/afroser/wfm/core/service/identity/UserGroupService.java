package tn.afroser.wfm.core.service.identity;

import java.util.List;
import tn.afroser.wfm.core.service.identity.dto.*;
// ########### USER GROUP SERVICES
public interface UserGroupService {
    CreateUserGroupRes create(CreateUserGroupReq req, Long requestingUserId);

    UpdateUserGroupRes update(UpdateUserGroupReq req, Long requestingUserId);

    DeleteUserGroupRes delete(Long groupId, Long requestingUserId);

    RestoreDeletedUserGroupRes restore(Long groupId, Long requestingUserId);

    List<FindUserGroupRes> findAllGroups(Long requestingUserId);

    List<FindUserGroupRes> findAllGroupsIncludingDeleted(Long requestingUserId);

    FindUserGroupRes findGroupById(Long groupId, Long requestingUserId);

    FindUserGroupRes findGroupByIdIncludingDeleted(Long groupId, Long requestingUserId);

    AssignUserToGroupRes assignUser(Long groupId, Long userVersionId, Long requestingUserId);

    AssignUserToGroupRes assignUserToGroups(List<Long> groupId, Long userVersionId, Long requestingUserId);

    RemoveUserFromGroupRes removeUser(Long groupId, Long userId, Long requestingUserId);
}
