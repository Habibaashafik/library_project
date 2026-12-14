package com.library.member_service.repository;

import com.library.member_service.domain.Role;
import com.library.member_service.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    List<User> findAllByOrderByIdAsc();
    List<User> findByRoleOrderByIdAsc(Role role);
}
