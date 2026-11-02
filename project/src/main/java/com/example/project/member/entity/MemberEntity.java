package com.example.project.member.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "member")
public class MemberEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String username;
    @Column(nullable = false, length = 256)
    private String passwordHash;
    @Column(nullable = false, length = 50)
    private String name;
    @Column(nullable = false, length = 254)
    private String email;
    protected MemberEntity() {}
    public MemberEntity(String username, String passwordHash, String name, String email) {
        this.username = username;
        this.passwordHash = passwordHash;
        update(name, email);
    }
    public void update(String name, String email) { this.name = name; this.email = email; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
