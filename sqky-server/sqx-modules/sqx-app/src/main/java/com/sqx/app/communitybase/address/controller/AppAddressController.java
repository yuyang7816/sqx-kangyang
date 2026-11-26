package com.sqx.app.communitybase.address.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.communitybase.address.domain.bo.AddressEditBo;
import com.sqx.app.communitybase.address.domain.bo.AddressSaveBo;
import com.sqx.app.communitybase.address.domain.vo.AddressVo;
import com.sqx.app.communitybase.address.service.AddressService;
import com.sqx.app.facade.domain.vo.AppPageVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "用户端-收货地址", description = "用户端-收货地址")
@RestController
@RequestMapping("/app/address")
public class AppAddressController {

    @Resource
    private AddressService addressService;

    @Login
    @Operation(summary = "默认收货地址")
    @GetMapping("default")
    public Result<AddressVo> getDefault(@RequestAttribute Long userId) {
        return Result.success(addressService.getDefault(userId));
    }

    @Login
    @Operation(summary = "收货地址列表")
    @GetMapping("list")
    public Result<AppPageVo<AddressVo>> list(@RequestAttribute Long userId,
                                             @RequestParam(defaultValue = "1") Integer page,
                                             @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(addressService.listByUserPage(userId, page, limit));
    }

    @Login
    @Operation(summary = "新增收货地址")
    @PostMapping("add")
    public Result<Void> add(@RequestAttribute Long userId, @RequestBody @Validated AddressSaveBo bo) {
        addressService.add(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "编辑收货地址")
    @PostMapping("edit")
    public Result<Void> edit(@RequestAttribute Long userId, @RequestBody @Validated AddressEditBo bo) {
        addressService.edit(userId, bo);
        return Result.success();
    }

    @Login
    @Operation(summary = "设为默认收货地址")
    @PostMapping("set-default")
    public Result<Void> setDefault(@RequestAttribute Long userId, @RequestBody Map<String, Long> body) {
        addressService.setDefault(userId, body.get("id"));
        return Result.success();
    }

    @Login
    @Operation(summary = "删除收货地址")
    @PostMapping("delete")
    public Result<Void> delete(@RequestAttribute Long userId, @RequestBody Map<String, Long> body) {
        addressService.delete(userId, body.get("id"));
        return Result.success();
    }
}
