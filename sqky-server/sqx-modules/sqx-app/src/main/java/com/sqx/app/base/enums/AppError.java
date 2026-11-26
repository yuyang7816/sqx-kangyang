package com.sqx.app.base.enums;

import com.sqx.common.core.enums.IErrorCode;

/**
 * @author chengming
 * @since 2025/5/14
 *
 * app 异常
 */
public enum AppError implements IErrorCode {
    PHONE_NOT_REGISTER(350001, "手机号未注册"),
    ACCOUNT_ABNORMAL(350002, "账户状态异常"),
    PHONE_OR_PASSWORD_ERROR(350003, "手机号或密码错误"),
    VERIFY_CODE_ERROR(350004, "验证码不正确"),
    PHONE_REGISTERED(350005, "手机号已注册"),
    USER_NOT_FOUND(350006, "用户信息不存在"),
    UNSUPPORTED_CODE(350007, "不支持的业务代码"),
    CONFIG_NOT_FOUND(350007, "系统配置不存在"),
    INFO_NOT_FOUND(350008, "信息不存在"),
    SMS_TEMPLATE_NOT_FOUND(350009, "信息不存在"),
    REALNAME_ALREADY_SUBMITTED(350010, "实名认证已提交或已通过"),
    REALNAME_NOT_PENDING(350011, "实名认证非待审核状态"),
    COMMUNITY_NOT_FOUND(350012, "社区不存在"),
    BUILDING_NOT_FOUND(350013, "楼栋不存在"),
    ROOM_NOT_FOUND(350014, "房间不存在"),
    ADDRESS_NOT_FOUND(350015, "收货地址不存在"),
    ADDRESS_LIMIT_EXCEEDED(350016, "收货地址数量已达上限"),
    REALNAME_REQUIRED(350017, "请先完成实名认证"),
    NEIGHBOR_POST_NOT_FOUND(350018, "邻里信息不存在"),
    NEIGHBOR_POST_NOT_APPROVED(350019, "邻里信息未通过审核"),
    REPAIR_ORDER_NOT_FOUND(350020, "报修工单不存在"),
    VOLUNTEER_ACTIVITY_NOT_FOUND(350021, "志愿活动不存在"),
    VOLUNTEER_ALREADY_APPLIED(350022, "您已报名该志愿活动"),
    VOLUNTEER_CHECKIN_INVALID(350023, "核销码无效或已签到"),
    JOB_NOT_FOUND(350024, "岗位不存在"),
    JOB_ALREADY_APPLIED(350025, "您已投递该岗位"),
    JOB_OWN_POST_APPLY(350026, "不能投递自己发布的岗位"),
    JOB_STAFF_APPLY(350027, "员工不可投递岗位"),

    ;

    private final Integer code;
    private final String message;

    AppError(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
