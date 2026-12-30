package com.MediaMesh.identityService.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "group_memberships")
public class GroupMembership {

    public enum Role {
        OWNER,
        ADMIN,
        MEMBER
    }

    @EmbeddedId
    private GroupMembershipId id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    protected GroupMembership() {
    }

    public GroupMembership(UUID userId, UUID groupId, Role role) {
        this.id = new GroupMembershipId(userId, groupId);
        this.role = role;
        this.joinedAt = Instant.now();
    }

    public GroupMembershipId getId() {
        return id;
    }

    public Role getRole() {
        return role;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }
}