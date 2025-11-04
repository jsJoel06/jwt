package com.express.jwt.entity.request;

import lombok.Data;

@Data
public class LoginRequest {

    private String username;
    private String password;

}
