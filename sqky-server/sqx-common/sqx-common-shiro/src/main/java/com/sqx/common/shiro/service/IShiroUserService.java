package com.sqx.common.shiro.service;

import com.sqx.common.shiro.model.AuthUser;

import java.util.List;

/**
 * @author chengming
 * @since 2025/12/19
 */
public interface IShiroUserService {

    /**
     * 获取权限用户信息
     * @param userId 用户ID
     */
    AuthUser loadByUserId(Long userId);

    /**
     * 加载用户权限标识（超级管理员返回全部菜单 perms）
     */
    List<String> loadPermissions(Long userId);
}
