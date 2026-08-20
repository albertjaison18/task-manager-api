package com.example.taskmanager.auth;

import com.example.taskmanager.user.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder passwords; private final JwtService jwt;
    public AuthController(UserRepository users,PasswordEncoder passwords,JwtService jwt){this.users=users;this.passwords=passwords;this.jwt=jwt;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest r){
        String email=r.email().trim().toLowerCase(); if(users.existsByEmailIgnoreCase(email)) throw new IllegalArgumentException("Email is already registered");
        users.save(new User(r.name().trim(),email,passwords.encode(r.password()))); return response(email);
    }
    @PostMapping("/login")
    public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest r){
        User u=users.findByEmailIgnoreCase(r.email()).orElseThrow(()->new BadCredentialsException("Invalid credentials"));
        if(!passwords.matches(r.password(),u.getPasswordHash())) throw new BadCredentialsException("Invalid credentials"); return response(u.getEmail());
    }
    private AuthDtos.AuthResponse response(String email){return new AuthDtos.AuthResponse(jwt.issue(email),"Bearer",jwt.ttl());}
}
