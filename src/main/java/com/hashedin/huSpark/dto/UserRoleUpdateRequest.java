package com.hashedin.huSpark.dto;

import com.hashedin.huSpark.model.Role;

public class UserRoleUpdateRequest {
    private Role role;

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
