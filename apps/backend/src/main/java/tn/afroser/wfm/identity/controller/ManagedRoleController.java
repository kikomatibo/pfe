package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.ManagedRoleService;

@RestController
@RequestMapping("/api/roles")
public class ManagedRoleController {

    private final ManagedRoleService managedRoleService;

    @Autowired
    public ManagedRoleController(ManagedRoleService managedRoleService) {
        this.managedRoleService = managedRoleService;
    }

    // TODO: Define endpoints
    // - POST /api/roles - create role
    // - GET /api/roles - list all roles
    // - GET /api/roles/{id} - get role by id
    // - PUT /api/roles/{id} - update role
    // - DELETE /api/roles/{id} - soft delete role
    // - POST /api/roles/{id}/restore - restore deleted role
    // - GET /api/roles/{id}/users - get users with this role
}
