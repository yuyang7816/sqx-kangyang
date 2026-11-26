package com.sqx.app.base.user.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;


/**
 * 用户
 *
 */
@Data
@Schema(description = "用户")
@TableName("tb_user")
public class UserEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @Schema(description = "用户id")
    @TableId(type = IdType.AUTO)
    private Long userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    @TableField("user_name")
    private String userName;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 头像
     */
    @Schema(description = "头像")
    private String avatar;

    /**
     * 性别 1男 2女
     */
    @Schema(description = "性别 1男 2女")
    private Integer sex;

    /**
     * 年龄
     */
    @Schema(description = "年龄")
    private Integer age;

    /**
     * 微信小程序openid
     */
    @Schema(description = "用户端小程序openId")
    @TableField("open_id")
    private String openId;

    /**
     * 微信app openid
     */
    @Schema(description = "用户端公众号openId")
    @TableField("mp_open_id")
    private String mpOpenId;

    /**
     * 密码
     */
    @Schema(description = "密码")
    private String password;

    /**
     * 苹果id
     */
    @Schema(description = "苹果id")
    @TableField("apple_id")
    private String appleId;

    /**
     * 手机类型 1安卓 2ios
     */
    @Schema(description = "手机类型 1安卓 2ios")
    @TableField("sys_phone")
    private Integer sysPhone;

    /**
     * 状态 1正常 2禁用
     */
    @Schema(description = "状态 1正常 2禁用")
    private Integer status;

    /**
     * 来源 app 小程序 公众号
     */
    @Schema(description = "来源 app 小程序 公众号")
    private String platform;

    @Schema(description = "app推送id")
    private String clientid;

    @Schema(description = "用户类型 1普通用户 2vip用户")
    private Integer userType;

    @Schema(description = "是否医生：0否 1是")
    @TableField("is_doctor")
    private Integer isDoctor;

    @Schema(description = "是否上门员：0否 1是")
    @TableField("is_service_staff")
    private Integer isServiceStaff;

    @Schema(description = "是否是会员(0不是 1是)")
    private Integer isVip;

    /**
     * 邀请码
     */
    @Schema(description = "邀请码")
    @TableField("invitation_code")
    private String invitationCode;

    @Schema(description = "邀请人邀请码")
    @TableField("inviter_code")
    private String inviterCode;

    /**
     * 上级的上级邀请码
     */
    @Schema(description = "上级的上级邀请码")
    @TableField("superior_invitation_code")
    private String superiorInvitationCode;

    /**
     * 佣金比例
     */
    @Schema(description = "佣金比例")
    private BigDecimal rate;

    /**
     * 直属佣金
     */
    @Schema(description = "直属佣金")
    private BigDecimal zhiRate;

    /**
     * 非直属佣金
     */
    @Schema(description = "非直属佣金")
    private BigDecimal feiRate;

    /**
     * 分销收益（累计入账减去已提现）
     */
    @Schema(description = "分销收益")
    @TableField("invite_money")
    private BigDecimal inviteMoney;

    /** 所属社区ID（居民生活/浏览社区，可切换） */
    @Schema(description = "所属社区ID（居民生活/浏览社区）")
    @TableField("community_id")
    private Long communityId;

    /** 员工工作社区ID（履约归属，仅管理端设置） */
    @Schema(description = "员工工作社区ID")
    @TableField("staff_community_id")
    private Long staffCommunityId;

    /** 所属楼栋ID */
    @Schema(description = "所属楼栋ID")
    @TableField("building_id")
    private Long buildingId;

    /** 所属房间ID */
    @Schema(description = "所属房间ID")
    @TableField("room_id")
    private Long roomId;

    /** 真实姓名 */
    @Schema(description = "真实姓名")
    @TableField("real_name")
    private String realName;

    /** 身份证号 */
    @Schema(description = "身份证号")
    @TableField("id_card")
    private String idCard;

    /** 身份证正面照 */
    @Schema(description = "身份证正面照")
    @TableField("id_card_front")
    private String idCardFront;

    /** 身份证背面照 */
    @Schema(description = "身份证背面照")
    @TableField("id_card_back")
    private String idCardBack;

    /** 实名状态：0未认证 1待审核 2已通过 3已驳回 */
    @Schema(description = "实名状态：0未认证 1待审核 2已通过 3已驳回")
    @TableField("realname_status")
    private Integer realnameStatus;

    /** 实名驳回原因 */
    @Schema(description = "实名驳回原因")
    @TableField("realname_reject_reason")
    private String realnameRejectReason;

    /** 成长值 */
    @Schema(description = "成长值")
    @TableField("growth_value")
    private Integer growthValue;

    /** 会员等级 */
    @Schema(description = "会员等级")
    @TableField("member_level")
    private Integer memberLevel;

    /** 可用积分 */
    @Schema(description = "可用积分")
    private Integer points;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
