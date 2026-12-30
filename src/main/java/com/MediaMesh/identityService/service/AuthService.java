package com.MediaMesh.identityService.service;

import com.MediaMesh.identityService.dto.*;
import com.MediaMesh.identityService.entity.*;
import com.MediaMesh.identityService.repository.*;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final MediaGroupRepository mediaGroupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            MediaGroupRepository mediaGroupRepository,
            GroupMembershipRepository membershipRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.mediaGroupRepository = mediaGroupRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds 72 UTF-8 bytes"
            );
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password())
        );

        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof
                    org.hibernate.exception.ConstraintViolationException violation
                    && "users_email_key".equals(violation.getConstraintName())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email is already registered"
                );
            }

            throw ex;
        }

        MediaGroup personalGroup = new MediaGroup(
                "Personal",
                MediaGroup.GroupType.PERSONAL,
                user.getId()
        );

        personalGroup = mediaGroupRepository.saveAndFlush(personalGroup);

        GroupMembership membership = new GroupMembership(
                user.getId(),
                personalGroup.getId(),
                GroupMembership.Role.OWNER
        );

        membershipRepository.saveAndFlush(membership);

        return new RegisterResponse(
                user.getId(),
                user.getEmail(),
                personalGroup.getId()
        );
    }
}