package com.airBnbApp.airBnbApp.entity;

import java.util.Set;

import com.airBnbApp.airBnbApp.entity.enums.Role;

import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Getter 
@Setter 
@Table (name = "app_user")
public class User {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (unique = true,nullable = false)
    private String email;

    private String password;

    private String name;

    @ElementCollection (fetch = FetchType.EAGER)
    @Enumerated (EnumType.STRING)
    private Set<Role> roles;

    @OneToMany(mappedBy = "user")
    private Set<Guest> guests;
    
}
