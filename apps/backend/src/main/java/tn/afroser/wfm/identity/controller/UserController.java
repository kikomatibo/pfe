package tn.afroser.wfm.identity.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.afroser.wfm.core.service.identity.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // TODO: Define endpoints
    // - POST /api/users - create user
    // - GET /api/users - list all users
    // - GET /api/users/{id} - get user by id
    // - PUT /api/users/{id} - update user
    // - DELETE /api/users/{id} - soft delete user
    // - POST /api/users/{id}/restore - restore deleted user
    // - POST /api/users/{id}/roles/{roleId} - assign role
    // - DELETE /api/users/{id}/roles/{roleId} - remove role
    // - POST /api/users/{id}/password - change password
    // - POST /api/users/{id}/profile-picture - change profile picture
}
