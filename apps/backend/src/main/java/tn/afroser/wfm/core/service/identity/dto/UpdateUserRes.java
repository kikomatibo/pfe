package tn.afroser.wfm.core.service.identity.dto;

public record UpdateUserRes(
        Long userId,
        Long userVersionId,
        Long versionNumber
) {
}
