package com.sqx.app.consultation.ai;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 问诊闲聊招呼语识别（本地秒回 / 不写入历史）
 */
public final class ConsultationChatGreeting {

    private ConsultationChatGreeting() {
    }

    /** 核心招呼词（归一化后匹配） */
    private static final Set<String> GREETING_WORDS = new HashSet<>(Arrays.asList(
            "你好", "您好", "您好呀", "你好呀",
            "嗨", "嘿", "哈喽", "哈啰", "嘿喽",
            "hello", "hi", "hey", "hola",
            "在吗", "在么", "在嘛", "在不在", "有人吗", "有人么", "在不",
            "早上好", "早安", "早啊", "早呀", "早",
            "中午好", "午安",
            "下午好", "晚上好", "晚安",
            "喂", "诶", "欸",
            "大家好", "各位好",
            "你好啊", "你好哦", "你好呢", "你好嘛", "你好哈", "你好哟",
            "您好啊", "您好哦", "您好呢", "您好嘛", "您好哈"
    ));

    /** 可重复拼接的招呼词根 + 可选语气助词 */
    private static final Pattern GREETING_PATTERN = Pattern.compile(
            "^(?:"
                    + "你好|您好|嗨|嘿|哈喽|哈啰|嘿喽|"
                    + "hello|hi|hey|"
                    + "在吗|在么|在嘛|在不在|有人吗|有人么|在不|"
                    + "早上好|早安|早啊|早呀|早|"
                    + "中午好|午安|下午好|晚上好|晚安|"
                    + "喂|诶|欸|大家好|各位好"
                    + ")+(?:啊|呀|哦|噢|呢|吧|嘛|哈|么|哟|唉|哩|啦|咯|哒|吖)*$",
            Pattern.CASE_INSENSITIVE
    );

    public static boolean isGreeting(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        String normalized = normalize(text);
        if (normalized.isEmpty() || normalized.length() > 20) {
            return false;
        }
        if (GREETING_WORDS.contains(normalized)) {
            return true;
        }
        return GREETING_PATTERN.matcher(normalized).matches();
    }

    private static String normalize(String text) {
        String t = text.trim().toLowerCase(Locale.ROOT);
        // 空白与常见标点
        t = t.replaceAll("[\\s　]+", "");
        t = t.replaceAll("[，。！？!?~～、；;：:\\.\\.\\…·•\"'“”‘’（）()【】\\[\\]{}<>《》]+", "");
        // 表情符号等非中英文数字（保留中文、英文、常见招呼用字）
        t = t.replaceAll("[^0-9a-zA-Z\\u4e00-\\u9fa5]", "");
        return t;
    }
}
