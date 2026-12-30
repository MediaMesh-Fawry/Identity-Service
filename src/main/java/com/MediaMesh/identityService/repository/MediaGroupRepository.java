package com.MediaMesh.identityService.repository;

import com.MediaMesh.identityService.entity.MediaGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface MediaGroupRepository
        extends JpaRepository<MediaGroup, UUID> {
}