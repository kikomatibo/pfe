package tn.afroser.wfm.core.service.identity;

import java.util.List;
import tn.afroser.wfm.core.service.identity.dto.*;
public interface ManagedRoleVersionService {
    FindManagedRoleVersionRes findRoleVersionByVersionId(Long versionId, Long requestingUserId);

    List<FindManagedRoleVersionRes> findRoleVersionsByRoleId(Long roleId, Long requestingUserId);

    FindManagedRoleVersionRes findRoleLatestVersionByRoleId(Long roleId, Long requestingUserId);

    RollBackToManagedRoleVersionRes rollBackToRoleVersion(RollBackToManagedRoleVersionReq req, Long requestingUserId);

    CreateManagedRoleVersionRes create(CreateManagedRoleVersionReq req, Long requestingUserId);

    RetireManagedRoleVersionRes retire(Long versionId, Long requestingUserId);

    UnRetireManagedRoleVersionRes unretire(Long versionId, Long requestingUserId);
}
