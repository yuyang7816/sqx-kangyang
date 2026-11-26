package com.sqx.app.communitybase.regiondictionary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.communitybase.regiondictionary.domain.vo.DictItemVo;
import com.sqx.app.communitybase.regiondictionary.service.DictEnumService;
import com.sqx.system.db.entity.SysDictEntity;
import com.sqx.system.db.service.ISysDictService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DictEnumServiceImpl implements DictEnumService {

    private static final List<DictItemVo> DEFAULT_REPAIR_TYPES = Arrays.asList(
            item("water_electric", "水电"),
            item("door_window", "门窗"),
            item("elevator", "电梯"),
            item("facility", "设施故障"),
            item("sanitation", "环境卫生"),
            item("noise", "噪音投诉"),
            item("other", "其他")
    );

    private static final List<DictItemVo> DEFAULT_EXPRESS_COMPANIES = Arrays.asList(
            item("sf", "顺丰速运"),
            item("yt", "圆通速递"),
            item("zt", "中通快递"),
            item("yd", "韵达快递"),
            item("st", "申通快递"),
            item("ems", "EMS"),
            item("jd", "京东物流"),
            item("other", "其他")
    );

    /** 活动类型：码与历史自由文本一致（文化/健康…） */
    private static final List<DictItemVo> DEFAULT_ACTIVITY_TYPES = Arrays.asList(
            item("文化", "文化"),
            item("健康", "健康"),
            item("志愿", "志愿"),
            item("健身", "健身"),
            item("其他", "其他")
    );

    private static final List<DictItemVo> DEFAULT_JOB_CATEGORIES = Arrays.asList(
            item("家政", "家政"),
            item("安保", "安保"),
            item("保洁", "保洁"),
            item("护理", "护理"),
            item("后勤", "后勤"),
            item("社区岗位", "社区岗位")
    );

    private static final List<DictItemVo> DEFAULT_DISH_CATEGORIES = Arrays.asList(
            item("hot", "热菜"),
            item("cold", "凉菜"),
            item("staple", "主食"),
            item("soup", "汤品")
    );

    private static final List<DictItemVo> DEFAULT_MEAL_TYPES = Arrays.asList(
            item("breakfast", "早餐"),
            item("lunch", "午餐"),
            item("dinner", "晚餐")
    );

    private static final List<DictItemVo> DEFAULT_NEIGHBOR_TYPES = Arrays.asList(
            item("secondhand", "闲置"),
            item("help", "求助"),
            item("rent", "分享")
    );

    private static final List<DictItemVo> DEFAULT_HEALTH_METRICS = Arrays.asList(
            item("blood_pressure", "血压"),
            item("heart_rate", "心率"),
            item("blood_sugar", "血糖"),
            item("sleep", "睡眠")
    );

    private static final Map<String, List<DictItemVo>> DEFAULTS = new HashMap<>();

    static {
        DEFAULTS.put(TYPE_REPAIR, DEFAULT_REPAIR_TYPES);
        DEFAULTS.put(TYPE_EXPRESS_COMPANY, DEFAULT_EXPRESS_COMPANIES);
        DEFAULTS.put(TYPE_ACTIVITY, DEFAULT_ACTIVITY_TYPES);
        DEFAULTS.put(TYPE_JOB, DEFAULT_JOB_CATEGORIES);
        DEFAULTS.put(TYPE_DISH, DEFAULT_DISH_CATEGORIES);
        DEFAULTS.put(TYPE_MEAL, DEFAULT_MEAL_TYPES);
        DEFAULTS.put(TYPE_NEIGHBOR, DEFAULT_NEIGHBOR_TYPES);
        DEFAULTS.put(TYPE_HEALTH_METRIC, DEFAULT_HEALTH_METRICS);
    }

    @Resource
    private ISysDictService iSysDictService;

    @Override
    public List<DictItemVo> repairTypes() {
        return listByTypeWithSeed(TYPE_REPAIR);
    }

    @Override
    public List<DictItemVo> expressCompanies() {
        return listByTypeWithSeed(TYPE_EXPRESS_COMPANY);
    }

    @Override
    public List<DictItemVo> activityTypes() {
        return listByTypeWithSeed(TYPE_ACTIVITY);
    }

    @Override
    public List<DictItemVo> jobCategories() {
        return listByTypeWithSeed(TYPE_JOB);
    }

    @Override
    public List<DictItemVo> dishCategories() {
        return listByTypeWithSeed(TYPE_DISH);
    }

    @Override
    public List<DictItemVo> mealTypes() {
        return listByTypeWithSeed(TYPE_MEAL);
    }

    @Override
    public List<DictItemVo> neighborTypes() {
        return listByTypeWithSeed(TYPE_NEIGHBOR);
    }

    @Override
    public List<DictItemVo> healthMetricTypes() {
        return listByTypeWithSeed(TYPE_HEALTH_METRIC);
    }

    @Override
    public List<DictItemVo> listByType(String type) {
        if (StringUtils.isBlank(type)) {
            return Collections.emptyList();
        }
        if (DEFAULTS.containsKey(type)) {
            return listByTypeWithSeed(type);
        }
        return mapRows(queryByType(type.trim()));
    }

    @Override
    public String labelOf(String type, String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        String raw = code.trim();
        for (DictItemVo item : listByType(type)) {
            if (raw.equals(item.getCode()) || raw.equals(item.getLabel())) {
                return item.getLabel();
            }
        }
        return raw;
    }

    private List<DictItemVo> listByTypeWithSeed(String type) {
        List<DictItemVo> defaults = DEFAULTS.getOrDefault(type, Collections.emptyList());
        List<SysDictEntity> rows = queryByType(type);
        if (rows.isEmpty() && !defaults.isEmpty()) {
            seedDefaults(type, defaults);
            rows = queryByType(type);
        }
        if (rows.isEmpty()) {
            return defaults;
        }
        return mapRows(rows);
    }

    private List<DictItemVo> mapRows(List<SysDictEntity> rows) {
        return rows.stream()
                .map(row -> new DictItemVo(row.getCode(), row.getValue()))
                .collect(Collectors.toList());
    }

    private List<SysDictEntity> queryByType(String type) {
        return iSysDictService.list(new QueryWrapper<SysDictEntity>().lambda()
                .eq(SysDictEntity::getType, type)
                .orderByAsc(SysDictEntity::getOrderNum)
                .orderByAsc(SysDictEntity::getId));
    }

    @Transactional(rollbackFor = Exception.class)
    protected void seedDefaults(String type, List<DictItemVo> defaults) {
        long exists = iSysDictService.count(new QueryWrapper<SysDictEntity>().lambda()
                .eq(SysDictEntity::getType, type));
        if (exists > 0) {
            return;
        }
        List<SysDictEntity> entities = new ArrayList<>();
        int order = 1;
        for (DictItemVo item : defaults) {
            SysDictEntity entity = new SysDictEntity();
            entity.setType(type);
            entity.setCode(item.getCode());
            entity.setValue(item.getLabel());
            entity.setName(item.getLabel());
            entity.setOrderNum(order++);
            entity.setDelFlag(0);
            entities.add(entity);
        }
        iSysDictService.saveBatch(entities);
    }

    private static DictItemVo item(String code, String label) {
        return new DictItemVo(code, StringUtils.defaultString(label));
    }
}
