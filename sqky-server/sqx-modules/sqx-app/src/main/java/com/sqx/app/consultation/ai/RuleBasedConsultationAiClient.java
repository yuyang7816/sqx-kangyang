package com.sqx.app.consultation.ai;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 规则引擎占位实现（关键词匹配 + 固定模板，后续可替换为真实 AI）
 */
@Component
public class RuleBasedConsultationAiClient implements ConsultationAiClient {

    @Override
    public ConsultationAiResult analyze(String description, Map<String, String> configMap) {
        String text = StringUtils.defaultString(description).trim();
        int baseReliability = parseInt(configMap.get("reliability_base"), 85);
        String highKeywords = configMap.getOrDefault("risk_high_keywords", "胸痛,呼吸困难,昏迷,大出血");

        ConsultationAiResult result = new ConsultationAiResult();
        result.setReliability(baseReliability);
        result.setRiskLevel("low");
        result.setDrugCodes(new ArrayList<String>());

        if (containsAny(text, highKeywords.split(","))) {
            result.setRiskLevel("high");
            result.setReliability(Math.min(baseReliability, 60));
            result.setConclusion("检测到高风险症状信号，建议立即就医");
            result.setAnalysis("<p>您描述的症状可能涉及<strong>紧急情况</strong>，AI 无法替代专业医疗判断。</p>"
                    + "<p>请尽快前往社区医院或拨打急救电话，并告知医护人员您的具体症状。</p>");
            result.setAdvice("请勿自行用药，保持休息并尽快就医。");
            return result;
        }

        if (containsAny(text, "头痛", "发烧", "发热", "咳嗽", "感冒", "流涕")) {
            result.setRiskLevel("medium");
            result.setReliability(Math.max(baseReliability - 5, 70));
            result.setConclusion("疑似上呼吸道感染或普通感冒");
            result.setAnalysis("<p>根据您描述的症状，可能与<strong>上呼吸道感染</strong>相关。</p>"
                    + "<p>常见表现包括头痛、发热、咳嗽等，多数可在休息和对症处理后缓解。</p>"
                    + "<p>如症状持续超过 3 天或加重，请及时复诊。</p>");
            result.setAdvice("建议多休息、多饮水，注意保暖；监测体温变化，避免劳累。");
            result.setDrugCodes(Arrays.asList("DR001", "DR002", "DR003"));
            return result;
        }

        if (containsAny(text, "血压", "头晕", "胸闷", "心悸")) {
            result.setRiskLevel("medium");
            result.setReliability(Math.max(baseReliability - 3, 75));
            result.setConclusion("需关注心血管相关症状");
            result.setAnalysis("<p>您提到的症状可能与<strong>血压波动或心血管负荷</strong>有关。</p>"
                    + "<p>建议定时监测血压，低盐饮食，避免剧烈活动。</p>");
            result.setAdvice("记录血压变化，必要时前往社区医院复查；遵医嘱用药，不可自行停药。");
            result.setDrugCodes(Arrays.asList("DR004"));
            return result;
        }

        if (containsAny(text, "腹痛", "腹泻", "恶心", "呕吐")) {
            result.setRiskLevel("medium");
            result.setConclusion("疑似消化系统不适");
            result.setAnalysis("<p>您的症状可能与<strong>消化系统</strong>有关，请注意饮食清淡。</p>"
                    + "<p>如伴有高热、血便或持续剧痛，请立即就医。</p>");
            result.setAdvice("少量多餐，避免生冷油腻；补充电解质，观察 24 小时变化。");
            return result;
        }

        if (containsAny(text, "失眠", "乏力", "疲劳", "睡不着")) {
            result.setRiskLevel("low");
            result.setReliability(Math.max(baseReliability - 2, 75));
            result.setConclusion("疑似睡眠或疲劳相关不适");
            result.setAnalysis("<p>您提到的症状可能与<strong>睡眠不足、精神压力或疲劳累积</strong>有关。</p>"
                    + "<p>多数情况下通过规律作息、适度活动可逐渐改善。</p>");
            result.setAdvice("尽量固定入睡时间，睡前少用手机；白天适量活动，避免过度饮用浓茶咖啡。");
            return result;
        }

        result.setConclusion("暂未发现明显异常，建议观察并定期体检");
        result.setAnalysis("<p>根据您描述的症状，AI 系统已完成初步分析。</p>"
                + "<p>目前未匹配到典型高风险模式，建议保持规律作息，持续观察症状变化。</p>");
        result.setAdvice("如症状加重或出现新的不适，可使用在线预约功能咨询社区医生。");
        return result;
    }

    @Override
    public String chat(String message, List<Map<String, Object>> history, Map<String, String> configMap) {
        if (!"true".equalsIgnoreCase(configMap.getOrDefault("ai_enabled", "true"))) {
            return "AI 问诊服务暂未开启，请稍后再试或预约社区医生。";
        }
        ConsultationAiResult result = analyze(message, configMap);
        StringBuilder sb = new StringBuilder();
        sb.append(result.getConclusion()).append("\n\n");
        if (StringUtils.isNotBlank(result.getAdvice())) {
            sb.append(result.getAdvice());
        }
        if ("high".equals(result.getRiskLevel())) {
            sb.append("\n\n如感到明显不适，请尽快就医。");
        } else {
            sb.append("\n\n如需进一步咨询，可预约社区签约医生。");
        }
        return sb.toString().trim();
    }

    private boolean containsAny(String text, String... keywords) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        for (String kw : keywords) {
            if (StringUtils.isNotBlank(kw) && text.contains(kw.trim())) {
                return true;
            }
        }
        return false;
    }

    private int parseInt(String val, int defaultVal) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
