package com.sqx.app.consultation.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sqx.app.utils.AiServiceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 豆包对话模型实现的 AI 问诊（基于 {@link AiServiceUtil}）。
 * 调用失败或关闭时回退到规则引擎。
 */
@Slf4j
@Primary
@Component
public class DoubaoConsultationAiClient implements ConsultationAiClient {

    private static final double TEMPERATURE = 0.2;
    /** 对话控制短回复，显著降低首包等待 */
    private static final int MAX_TOKENS_ANALYZE = 800;
    private static final int MAX_TOKENS_CHAT = 180;
    private static final int HISTORY_LIMIT = 4;

    private static final String SYSTEM_PROMPT = "你是社区康养平台的AI健康助手。"
            + "只提供初步参考，不替代医生诊断。"
            + "面向中老年，语气简短温和。"
            + "用户只是打招呼时：一两句欢迎，并请对方描述症状，不要长篇自我介绍，不要每次都复述急救说明。"
            + "用户描述症状时：直接给简短建议（可能/疑似表述），控制在100字内。"
            + "仅当症状涉及胸痛、呼吸困难、昏迷、大出血时，才提醒立即就医或拨打120。";

    @Resource
    private AiServiceUtil aiServiceUtil;
    @Resource
    private RuleBasedConsultationAiClient ruleBasedFallback;

    @Override
    public ConsultationAiResult analyze(String description, Map<String, String> configMap) {
        if (!isAiEnabled(configMap)) {
            return ruleBasedFallback.analyze(description, configMap);
        }
        String text = StringUtils.defaultString(description).trim();
        if (StringUtils.isBlank(text)) {
            return ruleBasedFallback.analyze(description, configMap);
        }
        ConsultationAiResult fallback = ruleBasedFallback.analyze(description, configMap);
        try {
            String prompt = buildAnalyzePrompt(text, configMap);
            String raw = aiServiceUtil.chatText(prompt, TEMPERATURE, MAX_TOKENS_ANALYZE);
            ConsultationAiResult parsed = parseAnalyzeResult(raw, configMap);
            if (parsed != null && StringUtils.isNotBlank(parsed.getConclusion())) {
                return enrichWithFallback(parsed, fallback);
            }
            log.warn("豆包问诊分析结果不完整，回退规则引擎. raw={}", truncate(raw, 200));
        } catch (Exception e) {
            log.error("豆包问诊分析失败，回退规则引擎", e);
        }
        return fallback;
    }

    @Override
    public String chat(String message, List<Map<String, Object>> history, Map<String, String> configMap) {
        if (!isAiEnabled(configMap)) {
            return "AI 问诊服务暂未开启，请稍后再试或预约社区医生。";
        }
        String userMsg = StringUtils.defaultString(message).trim();
        if (StringUtils.isBlank(userMsg)) {
            return "请描述您的不适症状，我再为您提供参考建议。";
        }
        // 纯闲聊本地秒回，不走豆包，避免「你好」也等十几秒
        if (ConsultationChatGreeting.isGreeting(userMsg)) {
            String greeting = configMap == null ? null : configMap.get("default_greeting");
            if (StringUtils.isNotBlank(greeting)) {
                return greeting;
            }
            return "您好，请直接描述哪里不舒服（如头痛、发烧、咳嗽），我再给您初步参考。";
        }
        try {
            JSONArray messages = new JSONArray();
            JSONObject system = new JSONObject();
            system.put("role", "system");
            system.put("content", SYSTEM_PROMPT + " 用中文直接回复，不要输出 JSON。");
            messages.add(system);

            if (history != null) {
                int start = Math.max(0, history.size() - HISTORY_LIMIT);
                for (int i = start; i < history.size(); i++) {
                    Map<String, Object> item = history.get(i);
                    if (item == null) {
                        continue;
                    }
                    String role = String.valueOf(item.getOrDefault("role", "user"));
                    String content = String.valueOf(item.getOrDefault("content",
                            item.getOrDefault("message", "")));
                    if (StringUtils.isBlank(content) || "null".equals(content)) {
                        continue;
                    }
                    // 跳过前端写死的开场白，减少无用上下文
                    if (content.contains("我是AI健康助手") || content.contains("请描述您的症状")) {
                        continue;
                    }
                    JSONObject msg = new JSONObject();
                    if ("ai".equalsIgnoreCase(role) || "assistant".equalsIgnoreCase(role)
                            || "bot".equalsIgnoreCase(role)) {
                        msg.put("role", "assistant");
                    } else {
                        msg.put("role", "user");
                    }
                    // 截断过长历史，加快推理
                    if (content.length() > 200) {
                        content = content.substring(0, 200) + "…";
                    }
                    msg.put("content", content);
                    messages.add(msg);
                }
            }

            JSONObject latest = new JSONObject();
            latest.put("role", "user");
            latest.put("content", userMsg);
            messages.add(latest);

            String reply = aiServiceUtil.chatMessages(messages, TEMPERATURE, MAX_TOKENS_CHAT);
            if (StringUtils.isNotBlank(reply)) {
                return reply.trim();
            }
            log.warn("豆包问诊对话返回空内容");
            return "AI 暂时没有生成有效回复，请稍后再试或换一种方式描述症状。";
        } catch (Exception e) {
            log.error("豆包问诊对话失败", e);
            return "AI 服务暂时不可用，请稍后重试。若持续失败，请联系管理员检查豆包配置（doubao_model / doubao_url / huoshan_key）。";
        }
    }

    private String buildAnalyzePrompt(String description, Map<String, String> configMap) {
        String highKeywords = configMap.getOrDefault("risk_high_keywords", "胸痛,呼吸困难,昏迷,大出血");
        int baseReliability = parseInt(configMap.get("reliability_base"), 85);
        return SYSTEM_PROMPT + "\n\n"
                + "请根据用户症状描述做初步分析。若有多个症状，需综合判断并体现在结论与分析中。\n"
                + "必须只输出一个完整 JSON 对象（不要 markdown 代码块），且以下字段全部必填、不可为空：\n"
                + "{\n"
                + "  \"conclusion\": \"一句话结论（必填）\",\n"
                + "  \"reliability\": 0到100的整数,\n"
                + "  \"analysis\": \"症状分析，2-3句，可用简单 HTML 段落（必填）\",\n"
                + "  \"riskLevel\": \"low 或 medium 或 high（必填）\",\n"
                + "  \"advice\": \"健康建议，具体可执行（必填）\",\n"
                + "  \"drugCodes\": [\"可选，药品编码如 DR001，不确定则空数组\"]\n"
                + "}\n"
                + "风险提示关键词（命中应提高 riskLevel）：" + highKeywords + "\n"
                + "可靠性参考基准约 " + baseReliability + "，危急情况应降低。\n"
                + "用户症状描述：\n" + description;
    }

    private ConsultationAiResult parseAnalyzeResult(String raw, Map<String, String> configMap) {
        JSONObject json = extractJsonObject(raw);
        if (json == null) {
            return null;
        }
        ConsultationAiResult result = new ConsultationAiResult();
        result.setConclusion(StringUtils.trimToEmpty(json.getString("conclusion")));
        result.setAnalysis(StringUtils.trimToEmpty(json.getString("analysis")));
        result.setAdvice(StringUtils.trimToEmpty(json.getString("advice")));
        String risk = StringUtils.defaultIfBlank(json.getString("riskLevel"), "").toLowerCase();
        if (!"low".equals(risk) && !"medium".equals(risk) && !"high".equals(risk)) {
            risk = "";
        }
        result.setRiskLevel(risk);

        Integer reliability = json.getInteger("reliability");
        if (reliability == null) {
            reliability = parseInt(configMap.get("reliability_base"), 85);
        }
        result.setReliability(Math.max(0, Math.min(100, reliability)));

        List<String> drugCodes = new ArrayList<>();
        JSONArray arr = json.getJSONArray("drugCodes");
        if (arr != null) {
            for (int i = 0; i < arr.size(); i++) {
                String code = arr.getString(i);
                if (StringUtils.isNotBlank(code)) {
                    drugCodes.add(code.trim());
                }
            }
        }
        result.setDrugCodes(drugCodes.isEmpty() ? Collections.emptyList() : drugCodes);
        return result;
    }

    /** AI 结果缺字段时用规则结果补齐，保证结果页风险/分析/建议齐全 */
    private ConsultationAiResult enrichWithFallback(ConsultationAiResult ai, ConsultationAiResult fallback) {
        if (StringUtils.isBlank(ai.getAnalysis())) {
            ai.setAnalysis(StringUtils.defaultIfBlank(fallback.getAnalysis(),
                    "<p>已根据您的症状完成初步分析，请结合健康建议观察变化。</p>"));
        }
        if (StringUtils.isBlank(ai.getAdvice())) {
            ai.setAdvice(StringUtils.defaultIfBlank(fallback.getAdvice(),
                    "保持规律作息，如症状加重请及时就医或预约社区医生。"));
        }
        if (StringUtils.isBlank(ai.getRiskLevel())) {
            ai.setRiskLevel(StringUtils.defaultIfBlank(fallback.getRiskLevel(), "low"));
        }
        if (ai.getReliability() == null) {
            ai.setReliability(fallback.getReliability() != null ? fallback.getReliability() : 80);
        }
        if (ai.getDrugCodes() == null || ai.getDrugCodes().isEmpty()) {
            if (fallback.getDrugCodes() != null && !fallback.getDrugCodes().isEmpty()) {
                ai.setDrugCodes(fallback.getDrugCodes());
            }
        }
        return ai;
    }

    private JSONObject extractJsonObject(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        String text = raw.trim();
        if (text.startsWith("```")) {
            text = text.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "").trim();
        }
        try {
            return JSON.parseObject(text);
        } catch (Exception ignored) {
            // fall through: extract first {...}
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            try {
                return JSON.parseObject(text.substring(start, end + 1));
            } catch (Exception e) {
                log.warn("解析豆包问诊 JSON 失败: {}", truncate(text, 200));
            }
        }
        return null;
    }

    private boolean isAiEnabled(Map<String, String> configMap) {
        if (configMap == null) {
            return true;
        }
        return "true".equalsIgnoreCase(configMap.getOrDefault("ai_enabled", "true"));
    }

    private int parseInt(String val, int defaultVal) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
