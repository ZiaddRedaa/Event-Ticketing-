package com.auth.auth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "`user`")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        length = 100,
        columnDefinition = "nvarchar(100)"
    )
    private String name;

    @Column(
        nullable = false,
        unique = true,
        length = 254
    )
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(
        name = "password",
        nullable = false,
        length = 255
    )
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "token_version")
    private Long tokenVersion;

    public long getTokenVersion() {
        return tokenVersion == null ? 0L : tokenVersion;
    }

    public void invalidateTokens() {
        tokenVersion = getTokenVersion() + 1;
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public long getId(){
        return this.id ; 
    }
    public void setId (long id){
        this.id = id ; 
    }

    public String getName(){
        return this.name ; 
    }
     public void setName (String name){
        this.name = name ; 
    }

    public String getPhone(){
        return this.phone; 
    }
    public void setPhone (String phone){
        this.phone = phone; 
    }

    public String getEmail(){
        return this.email ; 
    }
    public void setEmail (String email) {
        this.email = email ; 
    }
    
    
     public String getPassword(){
        return this.password ; 
    }
    public void setPassword (String password) {
        this.password = password ; 
    } 

     public Role getRole(){
        return this.role ; 
    }
    public void setRole (Role role) {
        this.role = role ; 
    }

    public Status getStatus(){
        return this.status ; 
    }
    public void setStatus (Status status) {
        this.status = status ; 
    }

    public LocalDateTime getApprovedAt (){
        return this.approvedAt ;
    }
    public void setApprovedAt(LocalDateTime approvedAt){
        this.approvedAt = approvedAt ; 
    }

    public Long getApprovedBy() {
        return approvedBy;
    }
    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

}   
