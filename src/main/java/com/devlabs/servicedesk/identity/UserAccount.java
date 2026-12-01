package com.devlabs.servicedesk.identity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    //101

    @Column(name = "username", nullable = false, unique = true)
    private String userName; //it must be unique    //maya101

    @Column(name = "fullname", nullable = false)
    private String displayName;     //Maya

    @Column(name = "password_hash", nullable = true)
    private String passwordHash;    //2948283hhvidjbdbvhb(encrypted encoded password hash)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;      //Employee
}
