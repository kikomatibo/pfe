package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.UserVersionService;

@RestController
@RequestMapping("/api/users/versions")
public class UserVersionController {

    private final UserVersionService userVersionService;

    @Autowired
    public UserVersionController(UserVersionService userVersionService) {
        this.userVersionService = userVersionService;
    }

    // TODO: Define endpoints
    // - GET /api/users/versions/{versionId} - get specific version
    // - GET /api/users/{userId}/versions - list all versions for user
    // - GET /api/users/{userId}/versions/latest - get latest version
    // - POST /api/users/versions/{versionId}/rollback - rollback to version
    // - POST /api/users/versions/{versionId}/retire - retire version
    // - POST /api/users/versions/{versionId}/unretire - unretire version
}
