package tn.afroser.wfm.identity.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import tn.afroser.wfm.core.model.VersionStatus;
import tn.afroser.wfm.core.service.identity.UserGroupService;
import tn.afroser.wfm.core.service.identity.UserService;
import tn.afroser.wfm.core.service.identity.dto.*;
import tn.afroser.wfm.identity.repository.ManagedRoleEntityRepository;
import tn.afroser.wfm.identity.repository.UserEntityRepository;
import tn.afroser.wfm.identity.repository.UserGroupEntityRepository;
import tn.afroser.wfm.identity.entity.ManagedRoleEntity;
import tn.afroser.wfm.identity.entity.ManagedRoleVersionEntity;
import tn.afroser.wfm.identity.entity.UserEntity;
import tn.afroser.wfm.identity.entity.UserVersionEntity;
import tn.afroser.wfm.identity.util.PasswordGenerator;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final UserEntityRepository userEntityRepository;
    private final UserGroupEntityRepository userGroupEntityRepository;
    private final ManagedRoleEntityRepository managedRoleEntityRepository;

    private final UserGroupService userGroupService;
    private PasswordEncoder passwordEncoder;

    @Autowired
    UserServiceImpl(
            UserMapper userMapper,
            UserEntityRepository userEntityRepository,
            UserGroupEntityRepository userGroupEntityRepository,
            ManagedRoleEntityRepository managedRoleEntityRepository,
            UserGroupService userGroupService,
            PasswordEncoder passwordEncoder
    ) {
        this.userMapper = userMapper;
        this.userEntityRepository = userEntityRepository;
        this.userGroupEntityRepository = userGroupEntityRepository;
        this.managedRoleEntityRepository = managedRoleEntityRepository;
        this.userGroupService = userGroupService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public FindUserRes findUserById(Long userId, Long requestingUserId) {
        return userMapper.toFindUserRes(
                userEntityRepository
                        .findByUserId(userId)
                        .orElseThrow(() -> new EntityNotFoundException("User with userId=" + userId + "not found"))
        );
    }

    @Override
    public CreateUserRes create(CreateUserReq createUserRequest, Long requestingUserId) {
        UserEntity creator = userEntityRepository.findByUserId(requestingUserId).orElseThrow(() -> new EntityNotFoundException("Requester User with userId=" + requestingUserId + "not found"));
        List<ManagedRoleVersionEntity> managedRoleEntityLatestVersions = createUserRequest.assignedManagedRoles()
                .stream()
                .map(managedRoleRef -> managedRoleEntityRepository.findById(managedRoleRef.roleId()).orElseThrow(() -> new EntityNotFoundException("ManagedRole with managedRoleId=" + managedRoleRef.roleId() + "not found")))
                .map(ManagedRoleEntity::getLatestVersion)
                .collect(Collectors.toList());
//        List<UserGroupEntity> userGroupEntities = createUserRequest.groupMemberships()
//                .stream()
//                .map(userGroupRef -> userGroupEntityRepository.findById(userGroupRef.groupId()).orElseThrow(()-> new EntityNotFoundException("UserGroup with groupId="+userGroupRef.groupId()+ "not found")))
//
//                .collect(Collectors.toList());

        UserEntity user = userMapper.toEntity(createUserRequest);
        String generatedPassword = PasswordGenerator.generate();
        user.getLatestVersion().setTempPassword(true);
        user.getLatestVersion().setEncryptedPassword(passwordEncoder.encode(generatedPassword));
        user.setCreatedBy(creator.getLatestVersion());
        user.getLatestVersion().setAssignedManagedRoles(managedRoleEntityLatestVersions);
        UserEntity savedUser = userEntityRepository.save(user);

        userGroupService.assignUserToGroups(
                createUserRequest.groupMemberships().stream().map(userGroupRef -> userGroupRef.groupId()).collect(Collectors.toList()),
                savedUser.getUserId(),
                requestingUserId
        );
        return userMapper.toCreateUserRes(savedUser);
    }

    @Override
    public UpdateUserRes update(UpdateUserReq updateUserRequest, Long requestingUserId) {
        UserEntity requester = userEntityRepository.findByUserId(requestingUserId).orElseThrow(() -> new EntityNotFoundException("Requesting User with userId=" + requestingUserId + " not found"));

        if (!requester.isEnabled()) throw new RuntimeException("User is not enabled or soft deleted");
        if (!requester.isSoftDeleted()) throw new RuntimeException("User is soft deleted");


        UserEntity userEntity = userEntityRepository.findByUserId(updateUserRequest.userId()).orElseThrow(() -> new EntityNotFoundException("User with userId=" + updateUserRequest.userId() + " not found"));
        UserVersionEntity currentVersion = userEntity.getLatestVersion();
        userEntity = userMapper.toEntity(updateUserRequest, userEntity);
        UserVersionEntity newDraftUserVersion = userEntity.getLatestVersion();
        // SETTING RELATIONSHIPS
        newDraftUserVersion.setAssignedManagedRoles(currentVersion.getAssignedManagedRoles());
        currentVersion.getAssignedManagedRoles().stream().map(role -> role.getAssignedTo().add(newDraftUserVersion)).collect(Collectors.toList());

        // User Entity Update Metadata
        userEntity.setUpdatedBy(requester.getLatestVersion());
        userEntity.setUpdatedAt(Instant.now());

        newDraftUserVersion.setCreatedAt(Instant.now());
        newDraftUserVersion.setCreatedBy(requester.getLatestVersion());
        userEntity = userEntityRepository.save(userEntity); // DO THIS ALSO CONTAINS THE LatestVersion with an assign id ?
        userGroupService.assignUserToGroups(
                currentVersion
                        .getGroupMemberships()
                        .stream().map(group -> group.getGroupId())
                        .collect(Collectors.toList()),
                userEntity.getUserId(),
                requestingUserId
        );
        return userMapper.toUpdateUserRes(userEntity);
    }

    @Override
    public DeleteUserRes delete(Long userId, Long requestingUserId) {
        UserEntity requestingUser = userEntityRepository
                .findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Requesting User with userId" + userId + " not found"));
        UserEntity userEntity = userEntityRepository
                .findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with userId" + userId + " not found"));
        if (userEntity.isSoftDeleted()) throw new IllegalArgumentException("User already deleted");
        userEntity.setSoftDeleted(true);
        userEntity.setUpdatedAt(Instant.now());
        userEntity.setUpdatedBy(requestingUser.getLatestVersion());
        return userMapper.toDeleteUserRes(userEntity);
    }

    @Override
    public RestoreDeletedUserRes restore(Long userId, Long requestingUserId) {
        UserEntity requestingUser = userEntityRepository
                .findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Requesting User with userId" + userId + " not found"));
        UserEntity userEntity = userEntityRepository
                .findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with userId" + userId + " not found"));
        if (userEntity.isSoftDeleted()) throw new IllegalArgumentException("User is not deleted");
        userEntity.setSoftDeleted(false);
        userEntity.setUpdatedAt(Instant.now());
        userEntity.setUpdatedBy(requestingUser.getLatestVersion());
        return userMapper.toRestoreDeletedUserRes(userEntity);
    }

    @Override
    public List<FindUserRes> findAllUsers(Long requestingUserId) {
        return userEntityRepository.findAll()
                .stream()
                .map(userEntity -> userMapper.toFindUserRes(userEntity))
                .collect(Collectors.toList());
    }

    @Override
    public List<FindUserRes> findAllUserWithoutDeleted(Long requestingUserId) {
        return userEntityRepository.findAllBySoftDeletedFalse()
                .stream()
                .map(userEntity -> userMapper.toFindUserRes(userEntity))
                .collect(Collectors.toList());
    }

    @Override
    public FindUserRes findUserByIdIncludingDeleted(Long userId, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserRes findUserByUsername(String username, Long requestingUserId) {
        return null;
    }

    @Override
    public FindUserRes findUserByUsernameIncludingDeleted(String username, Long requestingUserId) {
        return null;
    }

    @Override
    @Transactional
    public AssignManagedRoleToUserRes assignManagedRoleToUser(Long userId, Long roleId, Long requestingUserId) {
        // 1. Validate requester
        UserEntity requester = userEntityRepository
                .findById(requestingUserId)
                .orElseThrow(() -> new EntityNotFoundException("Requester not found"));

        if (!requester.isEnabled() || requester.isSoftDeleted()) {
            throw new IllegalStateException("Requester cannot perform this action");
        }

        // 2. Load user
        UserEntity user = userEntityRepository
                .findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.isSoftDeleted()) {
            throw new IllegalStateException("Cannot assign role to deleted user");
        }

        // 3. Load role
        ManagedRoleEntity role = managedRoleEntityRepository
                .findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));

        if (role.isSoftDeleted()) {
            throw new IllegalStateException("Cannot assign deleted role");
        }

        // 4. Get latest versions
        UserVersionEntity currentUserVersion = user.getLatestVersion();
        ManagedRoleVersionEntity latestRoleVersion = role.getLatestVersion();

        // 5. Check if role already assigned
        boolean alreadyAssigned = currentUserVersion.getAssignedManagedRoles()
                .stream()
                .anyMatch(r -> r.getRoleId().equals(roleId));

        if (alreadyAssigned) {
            throw new IllegalArgumentException("Role already assigned to user");
        }

        // 6. Create new user version with the role
        UserVersionEntity newUserVersion = currentUserVersion.copy();

        // 7. ✅ SYNCHRONIZE BOTH SIDES for in-memory consistency
        // Add role to user (owning side)
        newUserVersion.getAssignedManagedRoles().add(latestRoleVersion);

        // Add user to role (inverse side) - for in-memory navigation
        latestRoleVersion.getAssignedTo().add(newUserVersion);

        // 8. Version metadata
        newUserVersion.setVersionNumber(currentUserVersion.getVersionNumber() + 1);
        newUserVersion.setVersionStatus(VersionStatus.LATEST);
        newUserVersion.setPreviousVersion(currentUserVersion);
        newUserVersion.setCreatedAt(Instant.now());
        newUserVersion.setCreatedBy(requester.getLatestVersion());
        newUserVersion.setOwner(user);

        currentUserVersion.setVersionStatus(VersionStatus.DEPRECATED);
        currentUserVersion.setNextVersion(newUserVersion);
        currentUserVersion.setUpdatedAt(Instant.now());
        currentUserVersion.setUpdatedBy(requester.getLatestVersion());

        // 9. Update aggregate root
        user.getVersions().add(newUserVersion);
        user.setLatestVersion(newUserVersion);
        user.setUpdatedAt(Instant.now());
        user.setUpdatedBy(requester.getLatestVersion());

        // 10. ✅ Save ONLY the user (role sync is in-memory only)
        // JPA will persist the join table entry because User is the owning side
        userEntityRepository.save(user);

        // Role entity itself is NOT saved, NOT modified in DB
        // But latestRoleVersion.getAssignedTo() is consistent in memory

        return new AssignManagedRoleToUserRes(
                user.getUserId(),
                newUserVersion.getVersionId(),
                newUserVersion.getVersionNumber(),
                roleId,
                latestRoleVersion.getVersionId()
        );
    }

    @Override
    @Transactional
    public RemoveManagedRoleFromUserRes removeManagedRoleFromUser(Long userId, Long roleId, Long requestingUserId) {
        // 1. Validate requester
        UserEntity requester = userEntityRepository
                .findById(requestingUserId)
                .orElseThrow(() -> new EntityNotFoundException("Requester not found"));

        if (!requester.isEnabled() || requester.isSoftDeleted()) {
            throw new IllegalStateException("Requester cannot perform this action");
        }

        // 2. Load user
        UserEntity user = userEntityRepository
                .findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.isSoftDeleted()) {
            throw new IllegalStateException("Cannot remove role from deleted user");
        }

        // 3. Verify role exists
        ManagedRoleEntity role = managedRoleEntityRepository
                .findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));

        // 4. Get current version
        UserVersionEntity currentUserVersion = user.getLatestVersion();
        ManagedRoleVersionEntity latestRoleVersion = role.getLatestVersion();

        // 5. Find the role version to remove
        ManagedRoleVersionEntity roleVersionToRemove = currentUserVersion.getAssignedManagedRoles()
                .stream()
                .filter(r -> r.getRoleId().equals(roleId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Role not assigned to user"));

        // 6. Create new user version without the role
        UserVersionEntity newUserVersion = currentUserVersion.copy();

        // 7. ✅ SYNCHRONIZE BOTH SIDES for in-memory consistency
        // Remove role from user (owning side)
        newUserVersion.setAssignedManagedRoles(
                newUserVersion.getAssignedManagedRoles()
                        .stream()
                        .filter(r -> !r.getRoleId().equals(roleId))
                        .collect(Collectors.toList())
        );

        // Remove old user version from role (inverse side)
        roleVersionToRemove.getAssignedTo().remove(currentUserVersion);

        // 8. Version metadata
        newUserVersion.setVersionNumber(currentUserVersion.getVersionNumber() + 1);
        newUserVersion.setVersionStatus(VersionStatus.LATEST);
        newUserVersion.setPreviousVersion(currentUserVersion);
        newUserVersion.setCreatedAt(Instant.now());
        newUserVersion.setCreatedBy(requester.getLatestVersion());
        newUserVersion.setOwner(user);

        currentUserVersion.setVersionStatus(VersionStatus.DEPRECATED);
        currentUserVersion.setNextVersion(newUserVersion);
        currentUserVersion.setUpdatedAt(Instant.now());
        currentUserVersion.setUpdatedBy(requester.getLatestVersion());

        // 9. Update aggregate root
        user.getVersions().add(newUserVersion);
        user.setLatestVersion(newUserVersion);
        user.setUpdatedAt(Instant.now());
        user.setUpdatedBy(requester.getLatestVersion());

        // 10. ✅ Save ONLY the user
        userEntityRepository.save(user);

        return new RemoveManagedRoleFromUserRes(
                user.getUserId(),
                newUserVersion.getVersionId(),
                newUserVersion.getVersionNumber(),
                roleId
        );
    }

    @Override
    public boolean isUsernameAvailable(String username, Long requestingUserId) {
        return false;
    }

    @Override
    public boolean isEmailAvailable(String email, Long requestingUserId) {
        return false;
    }

    @Override
    public boolean isPhoneNumberAvailable(String phoneNumber, Long requestingUserId) {
        return false;
    }

    @Override
    public ChangeUserPasswordRes changeUserPassword(ChangeUserPasswordReq changeUserPasswordReq, Long requestingUserId) {
        return null;
    }

    @Override
    public ChangeUserPictureProfileRes changeUserPictureProfile(ChangeUserPictureProfileReq changeUserPictureProfileReq, Long requestingUserId) {
        return null;
    }

    @Component
    public class UserMapper {

        public FindUserRes toFindUserRes(UserEntity userEntity) {
            return new FindUserRes(
                    userEntity.getUserId(),
                    userEntity.isSoftDeleted(),
                    userEntity.isEnabled(),
                    userEntity.isTempPassword(),
                    userEntity.getFullName(),
                    userEntity.getProfilePictureUrl(),
                    userEntity.getEmail(),
                    userEntity.getPhoneNumber(),
                    userEntity.getUsername(),
                    userEntity.getAssignedSystemRoles(),
                    userEntity.getAssignedManagedRoles().stream().map(role -> new ManagedRoleRef(role.getRoleId(), role.getVersionId(), role.getName())).collect(Collectors.toList()),
                    userEntity.getGroupMemberships().stream().map(group -> new UserGroupRef(group.getGroupId(), group.getVersionId(), group.getName())).collect(Collectors.toList()),
                    userEntity.getCreatedAt(),
                    new UserRef(userEntity.getCreatedBy().getUserId(), userEntity.getCreatedBy().getVersionId(), userEntity.getCreatedBy().getUsername()),
                    userEntity.getUpdatedAt(),
                    new UserRef(userEntity.getUpdatedAt().getUserId(), userEntity.getUpdatedAt().getVersionId(), userEntity.getUpdatedAt().getUsername()),
                    userEntity.getLatestVersion().getVersionId(),
                    userEntity.getLatestVersion().getVersionNumber(),
                    userEntity.getLatestVersion().getCreatedAt(),
                    new UserRef(userEntity.getLatestVersion().getCreatedBy().getUserId(), userEntity.getLatestVersion().getCreatedBy().getVersionId(), userEntity.getLatestVersion().getCreatedBy().getUsername()),
                    userEntity.getLatestVersion().getUpdatedAt(),
                    new UserRef(userEntity.getLatestVersion().getUpdatedAt().getUserId(), userEntity.getLatestVersion().getUpdatedAt().getVersionId(), userEntity.getLatestVersion().getUpdatedAt().getUsername()),
                    userEntity.getVersions().stream().map(version -> version.getVersionId()).collect(Collectors.toList())
            );
        }

        public UserEntity toEntity(CreateUserReq createUserReq) {
            UserEntity userEntity = new UserEntity();
            userEntity.setSoftDeleted(false);
            userEntity.setCreatedAt(Instant.now());
            userEntity.setUpdatedAt(Instant.now());


            UserVersionEntity firstVersion = new UserVersionEntity();
            userEntity.getVersions().add(firstVersion);
            userEntity.setLatestVersion(firstVersion);

            firstVersion.setOwner(userEntity);
            firstVersion.setFullName(createUserReq.fullName());
            firstVersion.setProfilePictureUrl(createUserReq.profilePictureUrl());
            firstVersion.setEmail(createUserReq.email());
            firstVersion.setUsername(createUserReq.username());
            firstVersion.setPhoneNumber(createUserReq.phoneNumber());
            firstVersion.setAssignedSystemRoles(createUserReq.assignedSystemRoles());
            firstVersion.setEnabled(false);
            firstVersion.setTempPassword(true);
            firstVersion.setCreatedAt(Instant.now());
            firstVersion.setUpdatedAt(Instant.now());
            firstVersion.setVersionNumber(1L);
            firstVersion.setVersionStatus(VersionStatus.LATEST);
            firstVersion.setNextVersion(null);
            firstVersion.setPreviousVersion(null);
            firstVersion.setRollbackVersion(false);
            firstVersion.setRollbackTargetVersion(null);
            return userEntity;
        }

        public CreateUserRes toCreateUserRes(UserEntity savedUser) {
            return new CreateUserRes(
                    savedUser.getUserId(),
                    savedUser.getLatestVersion().getVersionId(),
                    savedUser.getLatestVersion().getVersionNumber()
            );
        }

        public UserEntity toEntity(UpdateUserReq updateUserRequest, UserEntity userEntity) {

            UserVersionEntity current = userEntity.getLatestVersion();
            UserVersionEntity copy = current.copy();

            // -------- ownership --------
            copy.setOwner(userEntity);
            // -------- apply updates (example – adapt to your DTO) --------
            if (updateUserRequest.fullName() != null) {
                copy.setFullName(updateUserRequest.fullName());
            }
            if (updateUserRequest.profilePictureUrl() != null) {
                copy.setProfilePictureUrl(updateUserRequest.profilePictureUrl());
            }
            if (updateUserRequest.email() != null) {
                copy.setEmail(updateUserRequest.email());
            }
            if (updateUserRequest.phoneNumber() != null) {
                copy.setPhoneNumber(updateUserRequest.phoneNumber());
            }
            if (updateUserRequest.assignedSystemRoles() != null) {
                copy.setAssignedSystemRoles(updateUserRequest.assignedSystemRoles());
            }

            // username → immutable or special flow
            // password → ChangeUserPassword -> We Dont Do it for now
            // groups → UserGroupService
            // managed roles → assign/remove endpoints

            // -------- versioning --------
            copy.setVersionNumber(current.getVersionNumber() + 1);
            copy.setVersionStatus(VersionStatus.LATEST);
            copy.setPreviousVersion(current);
            copy.setRollbackVersion(false);
            copy.setRollbackTargetVersion(null);

            current.setNextVersion(copy);
            current.setVersionStatus(VersionStatus.DEPRECATED);
            current.setUpdatedAt(Instant.now());
            // -------- attach to aggregate --------
            userEntity.getVersions().add(copy);
            userEntity.setLatestVersion(copy);
            userEntity.setUpdatedAt(Instant.now());
            return userEntity;
        }

        public UpdateUserRes toUpdateUserRes(UserEntity updatedEntity) {
            UserVersionEntity latestVersion = updatedEntity.getLatestVersion();
            return new UpdateUserRes(
                    updatedEntity.getUserId(),
                    latestVersion.getVersionId(),
                    latestVersion.getVersionNumber()
            );
        }

        public DeleteUserRes toDeleteUserRes(UserEntity deletedUserEntity) {
            return new DeleteUserRes(
                    deletedUserEntity.getUserId(),
                    deletedUserEntity.isSoftDeleted()
            );
        }

        public RestoreDeletedUserRes toRestoreDeletedUserRes(UserEntity userEntity) {
            return new RestoreDeletedUserRes(
                    userEntity.getUserId(),
                    !userEntity.isSoftDeleted()
            );
        }
    }
}
