package com.jota.studies.Comanda_API.entity.enumerated;

public enum UserRole {

    CLIENTE("cliente"),
    ADMIN("admin"),
    FUNCIONARIO("funcionario");

    private String role;

    UserRole(String role){
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
