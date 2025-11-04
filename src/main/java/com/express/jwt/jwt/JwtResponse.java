package com.express.jwt.jwt;

import lombok.Data;

import java.util.Set;

@Data
public class JwtResponse {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private Set<String> roles;

    public JwtResponse(String token, Long id, String username, Set<String> roles) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.roles = roles;
    }

}
