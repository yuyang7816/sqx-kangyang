package com.sqx.common.shiro.service.impl;


import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.common.shiro.constant.ShiroConstant;
import com.sqx.common.shiro.model.AuthSysMenu;
import com.sqx.common.shiro.service.IShiroUserService;
import com.sqx.common.shiro.service.ShiroService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author chengming
 * @since 2024/7/11
 */
@Service
public class ShiroServiceImpl implements ShiroService {

    @Resource
    private IShiroUserService iShiroUserService;

    @Override
    public Set<String> getUserPermissions(long userId) {
        List<String> permsList = new ArrayList<>();
        // 优先走用户服务（超管返回全部 perms）；Redis 仅作登录态兼容兜底
        List<String> loaded = iShiroUserService.loadPermissions(userId);
        if (loaded != null && !loaded.isEmpty()) {
            permsList.addAll(loaded);
        } else {
            String cacheKey = String.format(ShiroConstant.AUTH_USER_MENU, userId);
            String menuListJson = RedisUtil.getCacheObject(cacheKey);
            if (StringUtils.isNotBlank(menuListJson)) {
                List<AuthSysMenu> menuList = JSONObject.parseObject(menuListJson, new TypeReference<List<AuthSysMenu>>() {});
                if (menuList != null) {
                    for (AuthSysMenu menu : menuList) {
                        if (StringUtils.isNotBlank(menu.getPerms())) {
                            permsList.add(menu.getPerms());
                        }
                    }
                }
            }
        }
        Set<String> permsSet = new HashSet<>();
        for (String perms : permsList) {
            if (StringUtils.isBlank(perms)) {
                continue;
            }
            permsSet.addAll(Arrays.asList(perms.trim().split(",")));
        }
        return permsSet;
    }
}
