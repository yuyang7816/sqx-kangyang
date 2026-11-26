package com.sqx.app.consultation.ai;

import java.util.List;
import java.util.Map;

/**
 * AI 问诊客户端（默认豆包对话模型，失败回退规则引擎）
 */
public interface ConsultationAiClient {

    /**
     * 根据症状描述进行 AI 分析
     *
     * @param description 症状描述
     * @param configMap   AI 参数配置
     */
    ConsultationAiResult analyze(String description, Map<String, String> configMap);

    /**
     * 多轮对话占位回复
     *
     * @param message   用户消息
     * @param history   最近对话历史
     * @param configMap AI 参数配置
     */
    String chat(String message, List<Map<String, Object>> history, Map<String, String> configMap);
}
