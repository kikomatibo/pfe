package tn.afroser.wfm.core.service.identity;

import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

public interface UserVersionService {

    FindUserVersionRes findUserVersionByVersionId(Long userVersionId, Long requestingUserId);

    List<FindUserVersionRes> findUserVersionsByUserId(Long userId, Long requestingUserId);

    FindUserVersionRes findUserLatestVersionByUserId(Long userId, Long requestingUserId);

    List<FindUserVersionRes> findUserVersionsByUsername(String username, Long requestingUserId);

    FindUserVersionRes findUserLatestVersionByUsername(String username, Long requestingUserId);

    RollBackToUserVersionRes rollBackToUserVersion(RollBackToUserVersionReq rollBackToUserVersionReq, Long requestingUserId);

    RollBackToUserVersionRes rollBackToUserVersion(Long userVersionId, Long requestingUserId);

    CreateUserVersionRes create(CreateUserVersionReq createUserVersionReq, Long requestingUserId);

    RetireUserVersionRes retire(RetireUserVersionReq retireUserVersionReq, Long requestingUserId);

    UnRetireUserVersionRes unRetire(UnRetireUserVersionReq retireUserVersionReq, Long requestingUserId);
}
