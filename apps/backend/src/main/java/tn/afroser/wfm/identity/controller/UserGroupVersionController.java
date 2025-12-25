package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.UserGroupVersionService;

@RestController
@RequestMapping("/api/groups/versions")
public class UserGroupVersionController {

    private final UserGroupVersionService userGroupVersionService;

    @Autowired
    public UserGroupVersionController(UserGroupVersionService userGroupVersionService) {
        this.userGroupVersionService = userGroupVersionService;
    }

    // TODO: Define endpoints
    // - GET /api/groups/versions/{versionId} - get specific version
    // - GET /api/groups/{groupId}/versions - list all versions for group
    // - GET /api/groups/{groupId}/versions/latest - get latest version
    // - POST /api/groups/versions/{versionId}/rollback - rollback to version
    // - POST /api/groups/versions/{versionId}/retire - retire version
    // - POST /api/groups/versions/{versionId}/unretire - unretire version
}
