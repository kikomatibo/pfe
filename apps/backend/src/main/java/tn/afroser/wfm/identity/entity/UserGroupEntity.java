package tn.afroser.wfm.identity.entity;

import jakarta.persistence.*;
import tn.afroser.wfm.core.model.Audited;
import tn.afroser.wfm.core.model.SoftDeletable;
import tn.afroser.wfm.core.model.Versioned;
import tn.afroser.wfm.core.model.identity.UserGroup;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_groups")
public class UserGroupEntity implements UserGroup, Versioned, Audited, SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long groupId;
    private boolean softDeleted;
    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "latest_version_id")
    private UserGroupVersionEntity latestVersion;

    @OneToMany(mappedBy = "owner", fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<UserGroupVersionEntity> versions = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity createdBy;
    private Instant updatedAt;
    @ManyToOne(fetch = FetchType.EAGER)
    private UserVersionEntity updatedBy;

    public UserGroupEntity() {
    }

    @Override
    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    @Override
    public boolean isSoftDeleted() {
        return softDeleted;
    }

    public void setSoftDeleted(boolean softDeleted) {
        this.softDeleted = softDeleted;
    }

    @Override
    public UserGroupVersionEntity getLatestVersion() {
        return latestVersion;
    }

    public void setLatestVersion(UserGroupVersionEntity latestVersion) {
        this.latestVersion = latestVersion;
    }

    @Override
    public List<UserGroupVersionEntity> getVersions() {
        return versions;
    }

    public void setVersions(List<UserGroupVersionEntity> versions) {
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
    public List<UserVersionEntity> getMembers() {
        return this.latestVersion.getMembers();
    }
}
