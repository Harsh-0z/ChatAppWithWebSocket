package com.harsh.chatappwithwebsocket.dto;


import lombok.Data;

@Data
public class LoginRequest {
    private String phone;
    private String name;
}
