package com.geqian.dbsnap.actuator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

/**
 * @author Administrator
 */
@Component
@ConditionalOnProperty(prefix = "spring.application.start.open-browser", name = "enable", havingValue = "true")
public class OpenBrowserActuator implements ApplicationListener<WebServerInitializedEvent> {

    private final Logger log = LoggerFactory.getLogger(OpenBrowserActuator.class);

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Value("${spring.application.start.open-browser.access-url:}")
    private String accessUrl;

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        // 使用本机地址，避免局域网 IP 不可达或经过系统代理
        String url = accessUrl.isEmpty()
                ? "http://127.0.0.1:" + event.getWebServer().getPort() + contextPath
                : accessUrl;
        // 在 Spring Boot 应用启动后自动打开浏览器访问 url
        openBrowser(url);
    }

    /**
     * 项目启动自动打开浏览器访问 url
     *
     * @param url
     */
    private void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                // 如果支持Desktop类，则使用它来打开URL
                Desktop.getDesktop().browse(new URI(url));
            } else {
                // 非Windows环境的处理
                String os = System.getProperty("os.name").toLowerCase();
                Runtime runtime = Runtime.getRuntime();
                if (os.contains("win")) {
                    // Windows环境
                    runtime.exec("cmd /c start " + url);
                } else if (os.contains("mac")) {
                    // Mac环境
                    runtime.exec("open " + url);
                } else if (os.contains("nix") || os.contains("nux")) {
                    // Unix/Linux环境
                    runtime.exec("xdg-open " + url);
                } else {
                    // 其他情况，输出无法打开浏览器的信息
                    log.error("无法打开浏览器，请手动访问:{} ", url);
                }
            }
        } catch (IOException | URISyntaxException e) {
            // 其他情况，输出无法打开浏览器的信息
            log.error("项目启动打开浏览器发生异常", e);
        }
    }

}
