package com.sqx.common.shiro.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * jwt工具类
 *
 */
@ConfigurationProperties(prefix = "sqx.jwt")
@Component
public class JwtUtil {
    private Logger logger = LoggerFactory.getLogger(getClass());


    /** App 用户端 token（subject = user.user_id） */
    public static final String TOKEN_TYPE_APP = "app";
    /** Admin 管理端 token（subject = sys_user.user_id） */
    public static final String TOKEN_TYPE_ADMIN = "admin";
    /** JWT claim：区分 App/Admin，防止 token 跨栈混用 */
    public static final String CLAIM_KEY_TOKEN_TYPE = "tokenType";

    // 创建时间
    private static final String CLAIM_KEY_CREATED = "created";

    private String secret;
    private long expire;
    private String header;

    /**
     * 生成 App 用户端 JWT（subject = user.user_id）
     */
    public String generateAppToken(long userId) {
        return generateToken(userId, TOKEN_TYPE_APP);
    }

    /**
     * 生成 Admin 管理端 JWT（subject = sys_user.user_id）
     */
    public String generateAdminToken(long sysUserId) {
        return generateToken(sysUserId, TOKEN_TYPE_ADMIN);
    }

    /**
     * @deprecated 请使用 {@link #generateAppToken(long)} 或 {@link #generateAdminToken(long)}
     */
    @Deprecated
    public String generateToken(long userId) {
        return generateAppToken(userId);
    }

    private String generateToken(long userId, String tokenType) {
        Date nowDate = new Date();
        Date expireDate = new Date(nowDate.getTime() + expire * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_KEY_CREATED, new Date());
        claims.put(CLAIM_KEY_TOKEN_TYPE, tokenType);

        return Jwts.builder()
                .addClaims(claims)
                .setSubject(String.valueOf(userId))
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * 读取 token 类型（app / admin），无 claim 时返回 null（兼容旧 token）
     */
    public String getTokenType(String token) {
        Claims claims = getClaimByToken(token);
        if (claims == null) {
            return null;
        }
        Object type = claims.get(CLAIM_KEY_TOKEN_TYPE);
        return type == null ? null : type.toString();
    }

    public boolean isAppToken(String token) {
        String type = getTokenType(token);
        return type == null || TOKEN_TYPE_APP.equals(type);
    }

    public boolean isAdminToken(String token) {
        return TOKEN_TYPE_ADMIN.equals(getTokenType(token));
    }

    public Claims getClaimByToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        }catch (Exception e){
            logger.debug("validate is token error ", e);
            return null;
        }
    }

    /**
     * token是否过期
     * @return  true：过期
     */
    public boolean isTokenExpired(Date expiration) {
        return expiration.before(new Date());
    }

    /**
     * 验证token是否还有效
     *
     * @param token       客户端传入的token
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimByToken(token);
            return !isTokenExpired(claims.getExpiration());
        } catch (Exception e) {
            return false;
        }
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpire() {
        return expire;
    }

    public void setExpire(long expire) {
        this.expire = expire;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }
}
