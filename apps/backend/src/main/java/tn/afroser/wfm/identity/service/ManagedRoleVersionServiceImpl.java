package tn.afroser.wfm.identity.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.service.identity.ManagedRoleVersionService;
import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

@Service
@Transactional
public class ManagedRoleVersionServiceImpl implements ManagedRoleVersionService {

    @Override
    public FindManagedRoleVersionRes findRoleVersionByVersionId(Long versionId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindManagedRoleVersionRes> findRoleVersionsByRoleId(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindManagedRoleVersionRes findRoleLatestVersionByRoleId(Long roleId, Long requestingUserId) {
        return null;
    }

    @Override
    public RollBackToManagedRoleVersionRes rollBackToRoleVersion(RollBackToManagedRoleVersionReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public CreateManagedRoleVersionRes create(CreateManagedRoleVersionReq req, Long requestingUserId) {
        return null;
    }

    @Override
    public RetireManagedRoleVersionRes retire(Long versionId, Long requestingUserId) {
        return null;
    }

    @Override
    public UnRetireManagedRoleVersionRes unretire(Long versionId, Long requestingUserId) {
        return null;
    }
}
