package com.sqx.app.base.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.bo.AppUpdateProfileBO;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.RealnameAuditBO;
import com.sqx.app.base.user.domain.bo.RealnameSubmitBO;
import com.sqx.app.base.user.domain.bo.BindCommunityBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.bo.UpsertStaffBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.common.core.domain.Result;

import java.util.List;

/**
 * @author chengming
 * @since 2025/4/24
 */
public interface UserService {
    Result<UserVo> info(Long userId);

    Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO);

    Page<UserEntity> list(ListUserBO listUserBO);

    void update(UpdateUserBO updateUserBO);

    /** 用户端修改个人资料（强制使用登录 userId） */
    void updateProfile(Long userId, AppUpdateProfileBO bo);

    void delete(DeleteUserBO deleteUserBO);

    void submitRealname(Long userId, RealnameSubmitBO realnameSubmitBO);

    void auditRealname(RealnameAuditBO realnameAuditBO);

    void bindCommunity(Long userId, BindCommunityBO bindCommunityBO);

    /** 上门员账号列表（派单）；可按社区过滤 */
    List<UserEntity> listStaff(Long communityId);

    /** 管理端：按手机号 + 社区添加/升级为员工 */
    UserEntity upsertStaff(UpsertStaffBO bo);
}
