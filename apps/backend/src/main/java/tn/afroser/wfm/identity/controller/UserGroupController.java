package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.UserGroupService;

@RestController
@RequestMapping("/api/groups")
public class UserGroupController {

    private final UserGroupService userGroupService;

    @Autowired
    public UserGroupController(UserGroupService userGroupService) {
        this.userGroupService = userGroupService;
    }

    // TODO: Define endpoints
    // - POST /api/groups - create group
    // - GET /api/groups - list all groups
    // - GET /api/groups/{id} - get group by id
    // - PUT /api/groups/{id} - update group
    // - DELETE /api/groups/{id} - soft delete group
    // - POST /api/groups/{id}/restore - restore deleted group
    // - POST /api/groups/{id}/members/{userId} - assign user to group
    // - DELETE /api/groups/{id}/members/{userId} - remove user from group
    // - POST /api/groups/{id}/members/batch - assign multiple users to group
}
