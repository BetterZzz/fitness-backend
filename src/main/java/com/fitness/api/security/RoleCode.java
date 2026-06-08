package com.fitness.api.security;

public enum RoleCode {
    HQ_ADMIN("hq_admin", "总部管理员"),
    REGIONAL_MANAGER("regional_manager", "区域经理"),
    STORE_MANAGER("store_manager", "店长"),
    FRONT_DESK("front_desk", "前台"),
    SALES_CONSULTANT("sales_consultant", "销售顾问"),
    COACH("coach", "教练"),
    FINANCE("finance", "财务");

    private final String code;
    private final String label;

    RoleCode(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
