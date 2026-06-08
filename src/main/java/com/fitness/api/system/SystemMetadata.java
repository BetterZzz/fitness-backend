package com.fitness.api.system;

import java.util.List;

public class SystemMetadata {

    private final List<String> modules;
    private final List<String> roles;
    private final List<String> permissions;

    public SystemMetadata(List<String> modules, List<String> roles, List<String> permissions) {
        this.modules = modules;
        this.roles = roles;
        this.permissions = permissions;
    }

    public List<String> getModules() {
        return modules;
    }

    public List<String> getRoles() {
        return roles;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}
