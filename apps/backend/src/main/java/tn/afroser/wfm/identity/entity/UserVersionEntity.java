package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.VersionStatus;
import tn.afroser.wfm.core.model.identity.SystemRole;
import tn.afroser.wfm.core.model.identity.UserVersion;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_versions")
public class UserVersionEntity implements UserVersion, Audited, tn.afroser.wfm.core.model.Version {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long versionId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private UserEntity owner;
    private String fullName;
    private String profilePictureUrl;
    private String email;
    private String encryptedPassword;
    @Column(unique = true)
    private String username;

    @Column(unique = true)
    private String phoneNumber;
    private boolean tempPassword;
    private boolean enabled;
    @ElementCollection(targetClass= SystemRole.class, fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_version_system_roles",
            joinColumns = @JoinColumn(name = "user_version_id")
    )
    @Enumerated(EnumType.STRING)
    private List<SystemRole> assignedSystemRoles = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_version_managed_role",
            joinColumns = @JoinColumn(name = "user_version_id"),
            inverseJoinColumns = @JoinColumn(name = "managed_role_version_id")
    )
    private List<ManagedRoleVersionEntity> assignedManagedRoles = new ArrayList<>();
    @ManyToMany(mappedBy = "members", fetch = FetchType.EAGER)
    private List<UserGroupVersionEntity> groupMemberships = new ArrayList<>();


    private Long versionNumber;
    @Enumerated(EnumType.STRING)
    private VersionStatus versionStatus;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "next_version_id")
    private UserVersionEntity nextVersion;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "previous_version_id")
    private UserVersionEntity previousVersion;
    private boolean rollbackVersion = false;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rollback_target_version_id")
    private UserVersionEntity rollbackTargetVersion;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public UserVersionEntity() {
    }

    @Override
    public Long getVersionId() {
        return versionId;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    @Override
    public UserEntity getOwner() {
        return owner;
    }

    public void setOwner(UserEntity owner) {
        this.owner = owner;
    }

    @Override
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    @Override
    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    @Override
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getEncryptedPassword() {
        return encryptedPassword;
    }

    public void setEncryptedPassword(String encryptedPassword) {
        this.encryptedPassword = encryptedPassword;
    }

    @Override
    public List<SystemRole> getAssignedSystemRoles() {
        return assignedSystemRoles;
    }

    public void setAssignedSystemRoles(List<SystemRole> assignedSystemRoles) {
        this.assignedSystemRoles = assignedSystemRoles;
    }

    public List<ManagedRoleVersionEntity> getAssignedManagedRoles() {
        return assignedManagedRoles;
    }

    public void setAssignedManagedRoles(List<ManagedRoleVersionEntity> assignedManagedRoles) {
        this.assignedManagedRoles = assignedManagedRoles;
    }

    public List<UserGroupVersionEntity> getGroupMemberships() {
        return groupMemberships;
    }

    public void setGroupMemberships(List<UserGroupVersionEntity> groupMemberships) {
        this.groupMemberships = groupMemberships;
    }

    @Override
    public Long getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Long versionNumber) {
        this.versionNumber = versionNumber;
    }

    @Override
    public VersionStatus getVersionStatus() {
        return versionStatus;
    }

    public void setVersionStatus(VersionStatus versionStatus) {
        this.versionStatus = versionStatus;
    }

    @Override
    public UserVersionEntity getNextVersion() {
        return nextVersion;
    }

    public void setNextVersion(UserVersionEntity nextVersion) {
        this.nextVersion = nextVersion;
    }

    @Override
    public UserVersionEntity getPreviousVersion() {
        return previousVersion;
    }

    public void setPreviousVersion(UserVersionEntity previousVersion) {
        this.previousVersion = previousVersion;
    }

    @Override
    public boolean isRollbackVersion() {
        return rollbackVersion;
    }

    public void setRollbackVersion(boolean rollbackVersion) {
        this.rollbackVersion = rollbackVersion;
    }

    @Override
    public UserVersionEntity getRollbackTargetVersion() {
        return rollbackTargetVersion;
    }


    @Override
    public UserVersionEntity copy() {
        UserVersionEntity copy = new UserVersionEntity();
        // -------- business fields --------
        copy.setFullName(this.fullName);
        copy.setProfilePictureUrl(this.profilePictureUrl);
        copy.setEmail(this.email);
        copy.setUsername(this.username);
        copy.setPhoneNumber(this.phoneNumber);
        copy.setEncryptedPassword(this.encryptedPassword);
        copy.setEnabled(this.enabled);
        copy.setTempPassword(this.tempPassword);

        // -------- collections (defensive copy) --------
        copy.setAssignedSystemRoles(
                this.assignedSystemRoles == null
                        ? new ArrayList<>()
                        : new ArrayList<>(this.assignedSystemRoles)
        );

        copy.setAssignedManagedRoles(
                this.assignedManagedRoles == null
                        ? new ArrayList<>()
                        : new ArrayList<>(this.assignedManagedRoles)
        );

        // IMPORTANT:
        // group memberships are managed by UserGroupService (versioned owner)
//            copy.setGroupMemberships(
//                    this.groupMemberships == null
//                            ? new ArrayList<>()
//                            : new ArrayList<>(this.groupMemberships)
//            );

        // -------- versioning metadata (reset) --------
        copy.setVersionNumber(null);                // set by service
        copy.setVersionStatus(VersionStatus.DEPRECATED);                // set by service
        copy.setNextVersion(null);
        copy.setPreviousVersion(null);
        copy.setRollbackVersion(false);
        copy.setRollbackTargetVersion(null);

        // -------- audit (set by service) --------
        copy.setCreatedAt(Instant.now());
        copy.setCreatedBy(null);
        copy.setUpdatedAt(null);
        copy.setUpdatedBy(null);

        // -------- owner (set by service) --------
        copy.setOwner(this.owner);
        return copy;
    }


    public void setRollbackTargetVersion(UserVersionEntity rollbackTargetVersion) {
        this.rollbackTargetVersion = rollbackTargetVersion;
    }

    @Override
    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public UserVersionEntity getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserVersionEntity createdBy) {
        this.createdBy = createdBy;
    }

    @Override
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UserVersionEntity getUpdatedAt() {
        return updatedBy;
    }

    public void setUpdatedBy(UserVersionEntity updatedBy) {
        this.updatedBy = updatedBy;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }


    @Override
    public boolean isTempPassword() {
        return tempPassword;
    }

    public void setTempPassword(boolean tempPassword) {
        this.tempPassword = tempPassword;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public Long getUserId() {
        return owner.getUserId();
    }

}
