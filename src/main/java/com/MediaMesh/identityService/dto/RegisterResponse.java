package com.MediaMesh.identityService.dto;

import java.util.UUID;

public record RegisterResponse(
        UUID userId,
        String email,
        UUID personalGroupId
) {
}