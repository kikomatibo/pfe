package tn.afroser.wfm.core.service.identity;

import java.util.List;
import tn.afroser.wfm.core.service.identity.dto.*;
public interface UserGroupVersionService {
    FindUserGroupVersionRes findGroupVersionByVersionId(Long versionId, Long requestingUserId);

    List<FindUserGroupVersionRes> findGroupVersionsByGroupId(Long groupId, Long requestingUserId);

    FindUserGroupVersionRes findGroupLatestVersionByGroupId(Long groupId, Long requestingUserId);

    RollBackToUserGroupVersionRes rollBackToGroupVersion(RollBackToUserGroupVersionReq req, Long requestingUserId);

    CreateUserGroupVersionRes create(CreateUserGroupVersionReq req, Long requestingUserId);

    RetireUserGroupVersionRes retire(RetireUserGroupVersionReq req, Long requestingUserId);

    UnRetireUserGroupVersionRes unretire(UnRetireUserGroupVersionReq req, Long requestingUserId);
}
