package com.example.jwtauthproject;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity                 // ← Tell Spring: "This is a database table"
@Table(name = "users")  // ← Database table name is "users"
@Data                   // ← Lombok: Generate getters, setters, toString
@NoArgsConstructor      // ← Lombok: Generate constructor with no parameters
@AllArgsConstructor     // ← Lombok: Generate constructor with all parameters
public class User {
    @Id                 // ← This is the PRIMARY KEY
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // ↑ Auto-increment ID (1, 2, 3, 4...)
    private Long id;

    @Column(unique = true, nullable = false)
    // ↑ Database rules: Must be unique, cannot be null
    private String username;

    @Column(nullable = false)
    // ↑ Database rule: Cannot be null
    private String password;

    @Column(unique = true, nullable = false)
    // ↑ Database rules: Must be unique, cannot be null
    private String email;

    @Column(nullable = false)
    private String role;  // e.g., "ROLE_USER", "ROLE_ADMIN"

    @Column(nullable = false)
    private Boolean active = true;  // User is active by default, Default value is true
}

/*
 * What This Does:

   When you create this class, Spring automatically creates a "users" table in database
   Each field becomes a column in the table
   When you create a User object, you can save it to database
 */