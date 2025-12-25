package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.Version;
import tn.afroser.wfm.core.model.VersionStatus;
import tn.afroser.wfm.core.model.identity.UserGroupVersion;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_group_versions")
public class UserGroupVersionEntity implements UserGroupVersion, Audited, tn.afroser.wfm.core.model.Version {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long versionId;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_group_id")
    private UserGroupEntity owner;
    private String name;
    private String description;
    @ManyToMany
    @JoinTable(
            name = "user_group_version_user_version",
            joinColumns = @JoinColumn(name = "user_group_version_id"),
            inverseJoinColumns = @JoinColumn(name = "user_version_id")
    )
    private List<UserVersionEntity> members = new ArrayList<>();
    private Long versionNumber;
    @Enumerated(EnumType.STRING)
    private VersionStatus versionStatus;
    @OneToOne
    @JoinColumn(name = "next_version_id")
    private UserGroupVersionEntity nextVersion;
    @OneToOne
    @JoinColumn(name = "previous_version_id")
    private UserGroupVersionEntity previousVersion;
    private boolean rollbackVersion;
    @ManyToOne
    @JoinColumn(name = "rollback_target_version_id")
    private UserGroupVersionEntity rollbackTargetVersion;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public UserGroupVersionEntity() {
    }

    @Override
    public Long getVersionId() {
        return versionId;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }


    @Override
    public UserGroupEntity getOwner() {
        return owner;
    }

    public void setOwner(UserGroupEntity owner) {
        this.owner = owner;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<UserVersionEntity> getMembers() {
        return members;
    }

    public void setMembers(List<UserVersionEntity> members) {
        this.members = members;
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
    public UserGroupVersionEntity getNextVersion() {
        return nextVersion;
    }

    public void setNextVersion(UserGroupVersionEntity nextVersion) {
        this.nextVersion = nextVersion;
    }

    @Override
    public UserGroupVersionEntity getPreviousVersion() {
        return previousVersion;
    }

    public void setPreviousVersion(UserGroupVersionEntity previousVersion) {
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
    public UserGroupVersionEntity getRollbackTargetVersion() {
        return rollbackTargetVersion;
    }

    @Override
    public Version copy() {
        return null;
    }

    public void setRollbackTargetVersion(UserGroupVersionEntity rollbackTargetVersion) {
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
    public Long getGroupId() {
        return this.owner.getGroupId();
    }


}
