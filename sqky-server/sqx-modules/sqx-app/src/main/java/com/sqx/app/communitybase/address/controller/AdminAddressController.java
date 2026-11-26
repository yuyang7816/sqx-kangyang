package com.sqx.app.communitybase.address.controller;

import com.sqx.app.communitybase.address.domain.vo.AddressVo;
import com.sqx.app.communitybase.address.service.AddressService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "管理端-收货地址", description = "管理端按用户查询收货地址（只读）")
@RestController
@RequestMapping("/admin/address")
public class AdminAddressController {

    @Resource
    private AddressService addressService;

    @Operation(summary = "按用户分页查询收货地址")
    @PostMapping("page")
    public Result<AppPageVo<AddressVo>> page(@RequestBody Map<String, Object> body) {
        Long userId = requireUserId(body.get("userId"));
        Integer page = toInt(body.get("page"), 1);
        Integer limit = toInt(body.get("limit"), 10);
        return Result.success(addressService.listByUserPage(userId, page, limit));
    }

    private static Long requireUserId(Object raw) {
        if (raw == null || String.valueOf(raw).trim().isEmpty()) {
            throw new BizException("用户id不能为空");
        }
        return Long.valueOf(String.valueOf(raw));
    }

    private static Integer toInt(Object raw, int defaultVal) {
        if (raw == null || String.valueOf(raw).trim().isEmpty()) {
            return defaultVal;
        }
        return Integer.valueOf(String.valueOf(raw));
    }
}
