package com.example.Digital_Library.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@Entity
@Data // Lombok: Generates getters, setters, toString, etc.
public class User implements UserDetails, Serializable {
    private final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;

    // Authorities stored as a comma-delimited string (e.g., "READ,WRITE,ADMIN")
    private String authorities;


    // UserDetails Interface Implementations
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // CRITICAL: Ensure the string from the DB is wrapped in a SimpleGrantedAuthority
        // and returned as a Collection.
        if (this.authorities == null || this.authorities.isEmpty()) {
            return List.of(); // Return empty list if no authority is set
        }

        // This is the correct way to present a single authority string:
        return List.of(new SimpleGrantedAuthority(this.authorities));
    }

    // A User can be a Student. MappedBy points to the 'user' field in the Student class.
    // The Student table holds the foreign key (user_id).
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private Student student;

    // A User can be an Admin. MappedBy points to the 'user' field in the Admin class.
    // The Admin table holds the foreign key (user_id).
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private Admin admin;


    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    // For simplicity, we return true for all other account status checks
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
