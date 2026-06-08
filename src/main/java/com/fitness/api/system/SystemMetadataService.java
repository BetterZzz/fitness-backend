package com.fitness.api.system;

import com.fitness.api.security.PermissionCode;
import com.fitness.api.security.RoleCode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SystemMetadataService {

    public SystemMetadata getMetadata() {
        return new SystemMetadata(getModules(), getRoleLabels(), getPermissionCodes());
    }

    private List<String> getModules() {
        return Arrays.asList(
                "工作台",
                "门店管理",
                "员工权限",
                "会员管理",
                "潜客管理",
                "卡项管理",
                "合同管理",
                "人脸审核",
                "团课管理",
                "私教管理",
                "签到管理",
                "商城管理",
                "订单财务",
                "报表中心",
                "系统设置"
        );
    }

    private List<String> getRoleLabels() {
        List<String> roles = new ArrayList<String>();
        for (RoleCode role : RoleCode.values()) {
            roles.add(role.getLabel());
        }
        return roles;
    }

    private List<String> getPermissionCodes() {
        List<String> permissions = new ArrayList<String>();
        for (PermissionCode permission : PermissionCode.values()) {
            permissions.add(permission.getCode());
        }
        return permissions;
    }
}
