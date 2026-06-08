package com.fitness.api.security;

public enum PermissionCode {
    DASHBOARD_READ("dashboard.read", "查看工作台"),
    STORE_MANAGE("store.manage", "管理门店"),
    STAFF_MANAGE("staff.manage", "管理员工权限"),
    MEMBER_READ("member.read", "查看会员"),
    MEMBER_MANAGE("member.manage", "管理会员"),
    LEAD_MANAGE("lead.manage", "管理潜客"),
    PRODUCT_MANAGE("product.manage", "管理卡项商品"),
    CONTRACT_MANAGE("contract.manage", "管理合同"),
    FACE_REVIEW("face.review", "审核人脸"),
    COURSE_MANAGE("course.manage", "管理课程"),
    BOOKING_MANAGE("booking.manage", "管理预约"),
    CHECKIN_MANAGE("checkin.manage", "管理签到"),
    SHOP_MANAGE("shop.manage", "管理商城"),
    ORDER_READ("order.read", "查看订单"),
    REFUND_MANAGE("refund.manage", "处理退款"),
    FINANCE_READ("finance.read", "查看财务"),
    REPORT_READ("report.read", "查看报表"),
    SYSTEM_MANAGE("system.manage", "管理系统设置");

    private final String code;
    private final String label;

    PermissionCode(String code, String label) {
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
