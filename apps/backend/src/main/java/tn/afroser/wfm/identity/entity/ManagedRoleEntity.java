package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.SoftDeletable;
import tn.afroser.wfm.core.model.Versioned;
import tn.afroser.wfm.core.model.identity.ManagedRole;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "managed_roles")
public class ManagedRoleEntity implements ManagedRole, Versioned, Audited, SoftDeletable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;
    private boolean softDeleted;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "latest_version_id")
    private ManagedRoleVersionEntity latestVersion;
    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ManagedRoleVersionEntity> versions = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity createdBy;
    @Column(nullable = false, updatable = false)
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public ManagedRoleEntity() {
    }

    @Override
    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    @Override
    public boolean isSoftDeleted() {
        return softDeleted;
    }

    public void setSoftDeleted(boolean softDeleted) {
        this.softDeleted = softDeleted;
    }

    @Override
    public ManagedRoleVersionEntity getLatestVersion() {
        return latestVersion;
    }

    public void setLatestVersion(ManagedRoleVersionEntity latestVersion) {
        this.latestVersion = latestVersion;
    }

    @Override
    public List<ManagedRoleVersionEntity> getVersions() {
        return versions;
    }

    public void setVersions(List<ManagedRoleVersionEntity> versions) {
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
    public String getName() {
        return this.latestVersion.getName();
    }

    @Override
    public String getDescription() {
        return this.latestVersion.getDescription();
    }

    @Override
    public List<UserVersionEntity> getAssignedTo() {
        return this.latestVersion.getAssignedTo();
    }
}
