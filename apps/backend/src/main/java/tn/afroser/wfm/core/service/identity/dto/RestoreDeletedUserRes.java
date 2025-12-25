package tn.afroser.wfm.core.service.identity.dto;

public record RestoreDeletedUserRes(
        Long userId,
        boolean restored
) {
}
