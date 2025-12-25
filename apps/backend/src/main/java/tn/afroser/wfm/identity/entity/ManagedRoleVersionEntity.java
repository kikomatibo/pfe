package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.VersionStatus;
import tn.afroser.wfm.core.model.identity.ManagedRoleVersion;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "managed_role_versions")
public class ManagedRoleVersionEntity implements ManagedRoleVersion, Audited, tn.afroser.wfm.core.model.Version {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long versionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id")
    private ManagedRoleEntity owner;
    private String name, description;
    @ManyToMany(mappedBy = "assignedManagedRoles", fetch = FetchType.EAGER)
    private List<UserVersionEntity> assignedTo = new ArrayList<>();
    private Long versionNumber;
    private VersionStatus versionStatus;
    @OneToOne
    @JoinColumn(name = "next_version_id")
    private ManagedRoleVersionEntity nextVersion;
    @OneToOne
    @JoinColumn(name = "previous_version_id")
    private ManagedRoleVersionEntity previousVersion;
    private boolean rollBackVersion;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rollback_target_version_id")
    private ManagedRoleVersionEntity rollbackTargetVersion;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public ManagedRoleVersionEntity() {
    }

    @Override
    public Long getVersionId() {
        return versionId;
    }

    public void setVersionId(Long versionId) {
        this.versionId = versionId;
    }

    @Override
    public ManagedRoleEntity getOwner() {
        return owner;
    }

    public void setOwner(ManagedRoleEntity owner) {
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

    public List<UserVersionEntity> getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(List<UserVersionEntity> assignedTo) {
        this.assignedTo = assignedTo;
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
    public ManagedRoleVersionEntity getNextVersion() {
        return nextVersion;
    }

    public void setNextVersion(ManagedRoleVersionEntity nextVersion) {
        this.nextVersion = nextVersion;
    }

    @Override
    public ManagedRoleVersionEntity getPreviousVersion() {
        return previousVersion;
    }

    public void setPreviousVersion(ManagedRoleVersionEntity previousVersion) {
        this.previousVersion = previousVersion;
    }

    public boolean isRollBackVersion() {
        return rollBackVersion;
    }

    public void setRollBackVersion(boolean rollBackVersion) {
        this.rollBackVersion = rollBackVersion;
    }

    @Override
    public ManagedRoleVersionEntity getRollbackTargetVersion() {
        return rollbackTargetVersion;
    }

    @Override
    public tn.afroser.wfm.core.model.Version copy() {
        return null;
    }


    public void setRollbackTargetVersion(ManagedRoleVersionEntity rollbackTargetVersion) {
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
    public boolean isRollbackVersion() {
        return rollBackVersion;
    }

    @Override
    public Long getRoleId() {
        return owner.getRoleId();
    }

}
