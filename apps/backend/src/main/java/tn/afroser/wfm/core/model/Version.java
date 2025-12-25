package tn.afroser.wfm.core.model;

public interface Version {
    Long getVersionId();

    Versioned getOwner();

    Long getVersionNumber();

    VersionStatus getVersionStatus();

    Version getNextVersion();

    Version getPreviousVersion();

    boolean isRollbackVersion();

    Version getRollbackTargetVersion();

    <T extends Version> T copy();
}
