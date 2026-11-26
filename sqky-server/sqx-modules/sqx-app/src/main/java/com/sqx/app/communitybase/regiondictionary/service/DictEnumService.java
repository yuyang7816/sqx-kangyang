package com.sqx.app.communitybase.regiondictionary.service;

import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;

import java.util.List;

/**
 * 平台统一业务字典（sys_dict），各端发布/筛选/展示共用。
 * <p>字典类型用中文名，便于管理端维护；业务表存「字典码」，展示用「字典值」。</p>
 */
public interface DictEnumService {

    /** 报修类型（历史英文 type，兼容已有数据） */
    String TYPE_REPAIR = "repair_type";

    /** 快递公司（历史英文 type） */
    String TYPE_EXPRESS_COMPANY = "express_company";

    /** 社区活动类型 */
    String TYPE_ACTIVITY = "活动类型";

    /** 灵活就业岗位分类 */
    String TYPE_JOB = "岗位分类";

    /** 食堂菜品分类 */
    String TYPE_DISH = "菜品分类";

    /** 食堂餐次 */
    String TYPE_MEAL = "餐次";

    /** 邻里帖分类 */
    String TYPE_NEIGHBOR = "邻里分类";

    /** 健康指标类型（预警规则 / 健康数据） */
    String TYPE_HEALTH_METRIC = "健康指标类型";

    List<DictItemVo> repairTypes();

    List<DictItemVo> expressCompanies();

    List<DictItemVo> activityTypes();

    List<DictItemVo> jobCategories();

    List<DictItemVo> dishCategories();

    List<DictItemVo> mealTypes();

    List<DictItemVo> neighborTypes();

    List<DictItemVo> healthMetricTypes();

    /**
     * 按字典类型拉取选项（未知 type 返回空列表，不自动建种子）
     */
    List<DictItemVo> listByType(String type);

    /**
     * 编码 → 展示名；找不到则回退为原编码
     */
    String labelOf(String type, String code);
}
