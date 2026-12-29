package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.auth.UserResponse;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    public UserService(UserRepository userRepository, SecurityUtils securityUtils) {
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        return UserResponse.from(securityUtils.getCurrentUser());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(Role role) {
        var users = (role != null)
                ? userRepository.findByRoleOrderByFullNameAsc(role)
                : userRepository.findAllByOrderByFullNameAsc();
        return users.stream().map(UserResponse::from).toList();
    }
}
