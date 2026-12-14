package com.library.member_service.domain;

import com.library.member_service.exception.BusinessRuleException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 20)
    private AccountStatus accountStatus = AccountStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected User() {
    }

    public User(String name, String email, String passwordHash, Role role) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

   
    public static void assertManageableRole(Role role) {
        if (role == Role.ADMIN) {
            throw new BusinessRuleException("Only MEMBER and LIBRARIAN accounts can be managed through this API");
        }
    }

    
    public void assertManageable() {
        if (role == Role.ADMIN) {
            throw new BusinessRuleException("ADMIN accounts cannot be changed or disabled through this API");
        }
    }

    public void updateDetails(String name, String email, Role role) {
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void disable() {
        assertManageable();
        if (accountStatus == AccountStatus.DISABLED) {
            throw new BusinessRuleException("Account " + id + " is already disabled");
        }
        accountStatus = AccountStatus.DISABLED;
    }

    public void enable() {
        assertManageable();
        if (accountStatus == AccountStatus.ACTIVE) {
            throw new BusinessRuleException("Account " + id + " is already active");
        }
        accountStatus = AccountStatus.ACTIVE;
    }

    public boolean isActive() {
        return accountStatus == AccountStatus.ACTIVE;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public AccountStatus getAccountStatus() { return accountStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
