package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.ManagedRoleVersionService;

@RestController
@RequestMapping("/api/roles/versions")
public class ManagedRoleVersionController {

    private final ManagedRoleVersionService managedRoleVersionService;

    @Autowired
    public ManagedRoleVersionController(ManagedRoleVersionService managedRoleVersionService) {
        this.managedRoleVersionService = managedRoleVersionService;
    }

    // TODO: Define endpoints
    // - GET /api/roles/versions/{versionId} - get specific version
    // - GET /api/roles/{roleId}/versions - list all versions for role
    // - GET /api/roles/{roleId}/versions/latest - get latest version
    // - POST /api/roles/versions/{versionId}/rollback - rollback to version
    // - POST /api/roles/versions/{versionId}/retire - retire version
    // - POST /api/roles/versions/{versionId}/unretire - unretire version
}
