package com.fitness.api.security;

import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    public boolean hasPermission(StaffAccess staff, PermissionCode permission) {
        if (staff.getStatus() != StaffStatus.ACTIVE) {
            return false;
        }
        return staff.getPermissions().contains(permission);
    }

    public boolean canAccessStore(StaffAccess staff, String storeId) {
        if (staff.getStatus() != StaffStatus.ACTIVE) {
            return false;
        }

        if (staff.getDataScope().getType() == DataScopeType.ALL) {
            return true;
        }

        if (staff.getDataScope().getType() == DataScopeType.STORE) {
            return staff.getDataScope().getStoreIds().contains(storeId);
        }

        return false;
    }
}
