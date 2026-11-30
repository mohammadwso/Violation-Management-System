package com.example.violationmanagementsystem.enums;


import com.example.violationmanagementsystem.security.Roles;

public enum UserRole {
    INSPECTOR(Roles.INSPECTOR), OPERATOR(Roles.OPERATOR), ADMIN(Roles.ADMIN);
    private final String code;
    UserRole(String code) { this.code = code; }
    public String code() { return code; }
}