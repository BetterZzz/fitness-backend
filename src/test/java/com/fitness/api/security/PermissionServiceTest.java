package com.fitness.api.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class PermissionServiceTest {

    private final PermissionService permissionService = new PermissionService();

    @Test
    void allowsActiveStaffWithAssignedPermission() {
        StaffAccess staff = new StaffAccess(
                "staff_1",
                StaffStatus.ACTIVE,
                Arrays.asList(PermissionCode.MEMBER_READ),
                DataScope.store(Arrays.asList("store_1"))
        );

        assertThat(permissionService.hasPermission(staff, PermissionCode.MEMBER_READ)).isTrue();
    }

    @Test
    void deniesLockedStaffEvenWhenPermissionIsAssigned() {
        StaffAccess staff = new StaffAccess(
                "staff_1",
                StaffStatus.LOCKED,
                Arrays.asList(PermissionCode.MEMBER_READ),
                DataScope.store(Arrays.asList("store_1"))
        );

        assertThat(permissionService.hasPermission(staff, PermissionCode.MEMBER_READ)).isFalse();
    }

    @Test
    void deniesStoreAccessOutsideAssignedScope() {
        StaffAccess staff = new StaffAccess(
                "staff_1",
                StaffStatus.ACTIVE,
                Collections.singletonList(PermissionCode.MEMBER_READ),
                DataScope.store(Collections.singletonList("store_1"))
        );

        assertThat(permissionService.canAccessStore(staff, "store_2")).isFalse();
    }

    @Test
    void allowsAllStoreScopeToAccessAnyStore() {
        StaffAccess staff = new StaffAccess(
                "staff_1",
                StaffStatus.ACTIVE,
                Collections.singletonList(PermissionCode.MEMBER_READ),
                DataScope.all()
        );

        assertThat(permissionService.canAccessStore(staff, "store_99")).isTrue();
    }
}
