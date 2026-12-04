package com.devlabs.servicedesk.identity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
public class UserAccount {

    //the usual pattern is:
    // JPA-required protected no-arg constructor,
    // a deliberate constructor for creating valid instances,
    // getters for reading, and
    // controlled methods for changing state
    // —not necessarily public setters.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    //101

    @Column(name = "username", nullable = false, unique = true)
    private String userName; //it must be unique    //maya101

    //entity and migration (flyway sql) must agree parallel
    @Column(name = "display_name", nullable = false)
    private String displayName;     //Maya

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;    //2948283hhvidjbdbvhb(encrypted encoded password hash)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;      //Employee

    @Column(nullable = false)
    private boolean enabled = true;

    protected UserAccount() {

    }

    public UserAccount(String userName, String displayName, String passwordHash, Role role) {
        this.userName = userName;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
