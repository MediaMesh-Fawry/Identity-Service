package com.MediaMesh.identityService.repository;

import com.MediaMesh.identityService.entity.GroupMembership;
import com.MediaMesh.identityService.entity.GroupMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupMembershipRepository
        extends JpaRepository<GroupMembership, GroupMembershipId> {
}