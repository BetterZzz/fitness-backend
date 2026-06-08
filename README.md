# Fitness Backend

健身房预约管理系统后端服务。

## 技术栈

- Java 8
- Spring Boot 2.7.18
- Maven

## 本地开发

```bash
./mvnw spring-boot:run
```

如果本地没有 Maven Wrapper，可先使用系统 Maven：

```bash
mvn spring-boot:run
```

## 初始模块

- `common`：通用响应、异常、基础类型。
- `organization`：品牌、区域、门店、员工、角色权限。
- `member`：会员、潜客、人脸资料。
- `product`：会员卡、次卡、储值卡、私教课包、商城商品。
- `order`：订单、支付、退款。
- `entitlement`：会员卡实例、课包余额、权益流水。
- `booking`：团课预约、私教预约、候补。
- `checkin`：入场签到、课程签到、异常签到。
- `finance`：财务流水、门店日结、报表。

