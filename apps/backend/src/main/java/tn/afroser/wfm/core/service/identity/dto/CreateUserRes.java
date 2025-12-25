package tn.afroser.wfm.core.service.identity.dto;

public record CreateUserRes(
        Long userId,
        Long userVersionId,
        Long versionNumber
) {
}
