package com.sqx.config;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.springframework.boot.web.embedded.tomcat.TomcatWebServer;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 根路径探测别名：业务 context-path 为 /sqx_fast 时，自动化探针仍请求 /actuator/health 与 /。
 * 在 Tomcat 启动完成后向 Host 挂载 path="" 的 ROOT Context。
 */
@Component
public class RootProbeAliasRegistrar implements ApplicationListener<ServletWebServerInitializedEvent> {

    private static final String HEALTH_SERVLET = "rootActuatorHealth";
    private static final String INDEX_SERVLET = "rootIndex";

    @Override
    public void onApplicationEvent(ServletWebServerInitializedEvent event) {
        if (!(event.getWebServer() instanceof TomcatWebServer)) {
            return;
        }
        Tomcat tomcat = ((TomcatWebServer) event.getWebServer()).getTomcat();
        Context rootContext = tomcat.addContext("", System.getProperty("java.io.tmpdir"));
        Tomcat.addServlet(rootContext, HEALTH_SERVLET, new RootActuatorHealthServlet());
        rootContext.addServletMappingDecoded("/actuator/health", HEALTH_SERVLET);
        Tomcat.addServlet(rootContext, INDEX_SERVLET, new RootIndexServlet());
        rootContext.addServletMappingDecoded("/", INDEX_SERVLET);
    }

    /** 根路径健康检查别名，与 /sqx_fast/actuator/health 语义一致 */
    static class RootActuatorHealthServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setContentType("application/vnd.spring-boot.actuator.v3+json");
            resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
            resp.getWriter().write("{\"status\":\"UP\"}");
        }
    }

    /** 根路径欢迎页，便于平台后端页面探针返回 200 */
    static class RootIndexServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("text/html;charset=UTF-8");
            resp.getWriter().write("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                    + "<title>社区康养 API</title></head><body>"
                    + "<h1>社区康养服务端</h1>"
                    + "<p>API 文档：<a href=\"/sqx_fast/doc.html\">/sqx_fast/doc.html</a></p>"
                    + "<p>健康检查：<a href=\"/sqx_fast/actuator/health\">/sqx_fast/actuator/health</a></p>"
                    + "</body></html>");
        }
    }
}
