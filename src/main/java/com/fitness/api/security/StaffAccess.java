package com.fitness.api.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StaffAccess {

    private final String staffId;
    private final StaffStatus status;
    private final List<PermissionCode> permissions;
    private final DataScope dataScope;

    public StaffAccess(String staffId, StaffStatus status, List<PermissionCode> permissions, DataScope dataScope) {
        this.staffId = staffId;
        this.status = status;
        this.permissions = Collections.unmodifiableList(new ArrayList<PermissionCode>(permissions));
        this.dataScope = dataScope;
    }

    public String getStaffId() {
        return staffId;
    }

    public StaffStatus getStatus() {
        return status;
    }

    public List<PermissionCode> getPermissions() {
        return permissions;
    }

    public DataScope getDataScope() {
        return dataScope;
    }
}
