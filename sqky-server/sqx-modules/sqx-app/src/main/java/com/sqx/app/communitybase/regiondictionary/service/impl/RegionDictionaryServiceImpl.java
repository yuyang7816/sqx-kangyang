package com.sqx.app.communitybase.regiondictionary.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.communitybase.regiondictionary.db.service.IRegionDictService;
import com.sqx.app.communitybase.regiondictionary.domain.entity.RegionDict;
import com.sqx.app.communitybase.regiondictionary.domain.vo.RegionNodeVo;
import com.sqx.app.communitybase.regiondictionary.service.RegionDictionaryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 省市区树：优先 region_dict 表，classpath JSON 仅作兜底
 */
@Service
public class RegionDictionaryServiceImpl implements RegionDictionaryService {

    private static final String REGION_JSON = "dictionary/region-tree.json";

    @Resource
    private IRegionDictService iRegionDictService;

    private volatile List<RegionNodeVo> cachedTree = Collections.emptyList();

    @PostConstruct
    public void init() {
        cachedTree = loadTree();
    }

    @Override
    public List<RegionNodeVo> tree() {
        if (cachedTree == null || cachedTree.isEmpty()) {
            cachedTree = loadTree();
        }
        return cachedTree;
    }

    /** 数据变更后刷新缓存 */
    public void refreshCache() {
        cachedTree = loadTree();
    }

    private List<RegionNodeVo> loadTree() {
        List<RegionNodeVo> fromTable = buildTreeFromTable();
        if (!fromTable.isEmpty()) {
            return fromTable;
        }
        return loadFromJson();
    }

    private List<RegionNodeVo> buildTreeFromTable() {
        if (iRegionDictService == null) {
            return Collections.emptyList();
        }
        List<RegionDict> rows = iRegionDictService.list(new QueryWrapper<RegionDict>().lambda()
                .eq(RegionDict::getStatus, 1)
                .orderByAsc(RegionDict::getSortOrder)
                .orderByAsc(RegionDict::getId));
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, RegionNodeVo> nodeMap = new LinkedHashMap<>();
        for (RegionDict row : rows) {
            RegionNodeVo node = new RegionNodeVo();
            node.setCode(row.getRegionCode());
            node.setLabel(row.getRegionName());
            nodeMap.put(row.getRegionCode(), node);
        }
        List<RegionNodeVo> roots = new ArrayList<>();
        for (RegionDict row : rows) {
            RegionNodeVo node = nodeMap.get(row.getRegionCode());
            String parentCode = StringUtils.trimToEmpty(row.getParentCode());
            if (StringUtils.isBlank(parentCode) || !nodeMap.containsKey(parentCode)) {
                roots.add(node);
            } else {
                nodeMap.get(parentCode).getChildren().add(node);
            }
        }
        return roots;
    }

    private List<RegionNodeVo> loadFromJson() {
        try {
            ClassPathResource resource = new ClassPathResource(REGION_JSON);
            if (!resource.exists()) {
                return Collections.emptyList();
            }
            String json;
            try (InputStream in = resource.getInputStream();
                 Scanner scanner = new Scanner(in, StandardCharsets.UTF_8.name())) {
                scanner.useDelimiter("\\A");
                json = scanner.hasNext() ? scanner.next() : "";
            }
            if (StringUtils.isBlank(json)) {
                return Collections.emptyList();
            }
            List<RegionNodeVo> nodes = JSON.parseObject(json, new TypeReference<List<RegionNodeVo>>() {
            });
            return nodes == null ? Collections.emptyList() : nodes;
        } catch (Exception ignored) {
            return Collections.emptyList();
        }
    }
}
