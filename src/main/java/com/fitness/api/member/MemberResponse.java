package com.fitness.api.member;

public class MemberResponse {

    private final Long id;
    private final Long storeId;
    private final String storeName;
    private final String name;
    private final String phone;
    private final String gender;
    private final String birthday;
    private final String source;
    private final String tags;
    private final String status;
    private final String updatedAt;

    public MemberResponse(Member member, String storeName) {
        this.id = member.getId();
        this.storeId = member.getStoreId();
        this.storeName = storeName;
        this.name = member.getName();
        this.phone = member.getPhone();
        this.gender = member.getGender();
        this.birthday = member.getBirthday() == null ? null : member.getBirthday().toString();
        this.source = member.getSource();
        this.tags = member.getTags();
        this.status = member.getStatus();
        this.updatedAt = member.getUpdatedAt() == null ? null : member.getUpdatedAt().toString();
    }

    public Long getId() {
        return id;
    }

    public Long getStoreId() {
        return storeId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getGender() {
        return gender;
    }

    public String getBirthday() {
        return birthday;
    }

    public String getSource() {
        return source;
    }

    public String getTags() {
        return tags;
    }

    public String getStatus() {
        return status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
