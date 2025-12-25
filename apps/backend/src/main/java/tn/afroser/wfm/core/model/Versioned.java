package tn.afroser.wfm.core.model;

import java.util.List;

public interface Versioned {
    Version getLatestVersion();

    List<? extends Version> getVersions();
}
