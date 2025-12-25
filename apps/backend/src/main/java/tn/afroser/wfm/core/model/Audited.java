package tn.afroser.wfm.core.model;

import tn.afroser.wfm.core.model.identity.User;

import java.time.Instant;

// ##### CORE DOMAIN
// ##### CORE.MODELS
public interface Audited {
    User getCreatedBy();

    Instant getCreatedAt();

    User getUpdatedBy();

    Instant getUpdatedAt();
}
