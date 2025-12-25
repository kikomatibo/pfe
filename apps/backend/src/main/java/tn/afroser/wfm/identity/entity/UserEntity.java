package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.SoftDeletable;
import tn.afroser.wfm.core.model.Versioned;
import tn.afroser.wfm.core.model.identity.SystemRole;
import tn.afroser.wfm.core.model.identity.User;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// ########### IDENTITY MODULE
@Entity
@Table(name = "users")
public class UserEntity implements User, Versioned, Audited, SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    private boolean softDeleted = false;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "latest_version_id")
    private UserVersionEntity latestVersion;
    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<UserVersionEntity> versions = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public UserEntity() {
    }

    @Override
    public Long getUserId() {
        return userId;
    }


    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean isEnabled() {
        return latestVersion.isEnabled();
    }

    @Override
    public boolean isTempPassword() {
        return latestVersion.isTempPassword();
    }


    @Override
    public boolean isSoftDeleted() {
        return softDeleted;
    }

    public void setSoftDeleted(boolean softDeleted) {
        this.softDeleted = softDeleted;
    }

    @Override
    public UserVersionEntity getLatestVersion() {
        return latestVersion;
    }

    public void setLatestVersion(UserVersionEntity latestVersion) {
        this.latestVersion = latestVersion;
    }

    @Override
    public List<UserVersionEntity> getVersions() {
        return versions;
    }

    public void setVersions(List<UserVersionEntity> versions) {
        this.versions = versions;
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
    public String getFullName() {
        return this.latestVersion.getFullName();
    }

    @Override
    public String getProfilePictureUrl() {
        return this.latestVersion.getProfilePictureUrl();
    }

    @Override
    public String getEmail() {
        return this.latestVersion.getEmail();
    }

    @Override
    public String getPhoneNumber() {
        return this.latestVersion.getPhoneNumber();
    }

    @Override
    public String getUsername() {
        return this.latestVersion.getUsername();
    }

    @Override
    public String getEncryptedPassword() {
        return this.latestVersion.getEncryptedPassword();
    }

    @Override
    public List<SystemRole> getAssignedSystemRoles() {
        return this.latestVersion.getAssignedSystemRoles();
    }

    @Override
    public List<ManagedRoleVersionEntity> getAssignedManagedRoles() {
        return this.latestVersion.getAssignedManagedRoles();
    }

    @Override
    public List<UserGroupVersionEntity> getGroupMemberships() {
        return this.latestVersion.getGroupMemberships();
    }

}
