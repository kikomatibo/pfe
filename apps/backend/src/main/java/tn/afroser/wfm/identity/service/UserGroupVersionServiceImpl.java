package tn.afroser.wfm.identity.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.service.identity.UserGroupVersionService;
import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

@Service
@Transactional
public class UserGroupVersionServiceImpl implements UserGroupVersionService {

    @Override
    public FindUserGroupVersionRes findGroupVersionByVersionId(Long versionId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindUserGroupVersionRes> findGroupVersionsByGroupId(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserGroupVersionRes findGroupLatestVersionByGroupId(Long groupId, Long requestingUserId) {
        return null;
    }

    @Override
    public RollBackToUserGroupVersionRes rollBackToGroupVersion(RollBackToUserGroupVersionReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public CreateUserGroupVersionRes create(CreateUserGroupVersionReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public RetireUserGroupVersionRes retire(RetireUserGroupVersionReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public UnRetireUserGroupVersionRes unretire(UnRetireUserGroupVersionReq req, Long requestingUserId) {
        return null;
    }
}
