package tn.afroser.wfm.identity.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.service.identity.UserVersionService;
import tn.afroser.wfm.core.service.identity.dto.*;

import java.util.List;

@Service
@Transactional
public class UserVersionServiceImpl implements UserVersionService {

    @Override
    public FindUserVersionRes findUserVersionByVersionId(Long userVersionId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindUserVersionRes> findUserVersionsByUserId(Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserVersionRes findUserLatestVersionByUserId(Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public List<FindUserVersionRes> findUserVersionsByUsername(String username, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserVersionRes findUserLatestVersionByUsername(String username, Long requestingUserId) {
        return null;
    }

    @Override
    public RollBackToUserVersionRes rollBackToUserVersion(RollBackToUserVersionReq rollBackToUserVersionReq, Long requestingUserId) {
        return null;
    }

    @Override
    public RollBackToUserVersionRes rollBackToUserVersion(Long userVersionId, Long requestingUserId) {
        return null;
    }

    @Override
    public CreateUserVersionRes create(CreateUserVersionReq createUserVersionReq, Long requestingUserId) {
        return null;
    }

    @Override
    public RetireUserVersionRes retire(RetireUserVersionReq retireUserVersionReq, Long requestingUserId) {
        return null;
    }

    @Override
    public UnRetireUserVersionRes unRetire(UnRetireUserVersionReq retireUserVersionReq, Long requestingUserId) {
        return null;
    }
}
