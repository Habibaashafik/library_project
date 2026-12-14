package com.library.member_service.service;

import com.library.member_service.domain.Role;
import com.library.member_service.domain.User;
import com.library.member_service.dto.CreateUserRequest;
import com.library.member_service.dto.UpdateUserRequest;
import com.library.member_service.dto.UserResponse;
import com.library.member_service.exception.BusinessRuleException;
import com.library.member_service.exception.NotFoundException;
import com.library.member_service.repository.UserRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UserResponse getMyProfile(Long userId) {
        return UserResponse.from(find(userId));
    }

  
    public List<UserResponse> listUsers(Role role) {
        List<User> result = role == null ? users.findAllByOrderByIdAsc() : users.findByRoleOrderByIdAsc(role);
        return result.stream().map(UserResponse::from).toList();
    }

    public UserResponse getUserById(Long id) {
        return UserResponse.from(find(id));
    }

   
    @Transactional
    public UserResponse createUser(CreateUserRequest req) {
        User.assertManageableRole(req.role());
        String email = User.normalizeEmail(req.email());
        if (users.existsByEmail(email)) {
            throw new BusinessRuleException("Email " + email + " is already registered");
        }
        User user = new User(req.name().trim(), email, encoder.encode(req.password()), req.role());
        return UserResponse.from(users.save(user));
    }

    
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest req) {
        User user = find(id);
        user.assertManageable();
        User.assertManageableRole(req.role());
        String email = User.normalizeEmail(req.email());
        if (users.existsByEmailAndIdNot(email, id)) {
            throw new BusinessRuleException("Email " + email + " is already registered");
        }
        user.updateDetails(req.name().trim(), email, req.role());
        if (req.password() != null && !req.password().isBlank()) {
            user.changePasswordHash(encoder.encode(req.password()));
        }
        return UserResponse.from(user);
    }

   
    @Transactional
    public UserResponse disableUser(Long id) {
        User user = find(id);
        user.disable();
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse enableUser(Long id) {
        User user = find(id);
        user.enable();
        return UserResponse.from(user);
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }
}
