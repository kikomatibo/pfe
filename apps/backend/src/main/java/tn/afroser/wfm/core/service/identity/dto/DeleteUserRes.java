package tn.afroser.wfm.core.service.identity.dto;

public record DeleteUserRes(
        Long userId,
        boolean deleted
) {
}
