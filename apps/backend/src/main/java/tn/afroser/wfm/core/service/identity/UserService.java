package tn.afroser.wfm.core.service.identity;

import java.util.List;
import tn.afroser.wfm.core.service.identity.dto.*;
public interface UserService {
    CreateUserRes create(CreateUserReq createUserRequest, Long requestingUserId);

    UpdateUserRes update(UpdateUserReq updateUserRequest, Long requestingUserId);

    DeleteUserRes delete(Long userId, Long requestingUserId);

    RestoreDeletedUserRes restore(Long userId, Long requestingUserId);

    List<FindUserRes> findAllUsers(Long requestingUserId);

    List<FindUserRes> findAllUserWithoutDeleted(Long requestingUserId);

    FindUserRes findUserById(Long userId, Long requestingUserId);

    FindUserRes findUserByIdIncludingDeleted(Long userId, Long requestingUserId);

    FindUserRes findUserByUsername(String username, Long requestingUserId);

    FindUserRes findUserByUsernameIncludingDeleted(String username, Long requestingUserId);

    AssignManagedRoleToUserRes assignManagedRoleToUser(Long userId, Long roleId, Long requestingUserId);

    RemoveManagedRoleFromUserRes removeManagedRoleFromUser(Long userId, Long roleId, Long requestingUserId);

    boolean isUsernameAvailable(String username, Long requestingUserId);

    boolean isEmailAvailable(String email, Long requestingUserId);

    boolean isPhoneNumberAvailable(String phoneNumber, Long requestingUserId);

    ChangeUserPasswordRes changeUserPassword(ChangeUserPasswordReq changeUserPasswordReq, Long requestingUserId);

    ChangeUserPictureProfileRes changeUserPictureProfile(ChangeUserPictureProfileReq changeUserPictureProfileReq, Long requestingUserId);
}
