package com.chenchen.banjiguanli.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具类：统一加载配置、统一获取连接。
 * 支持通过系统属性（-Ddb.url / -Ddb.username / -Ddb.password）覆盖默认配置，
 * 便于部署时把数据库口令等敏感信息外置。
 */
public final class DBUtil {

    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            props.load(in);
            // 配置优先级：系统属性(-D) > 环境变量(容器部署) > db.properties 默认值
            url = System.getProperty("db.url", firstNonEmpty(System.getenv("DB_URL"), props.getProperty("jdbc.url")));
            username = System.getProperty("db.username", firstNonEmpty(System.getenv("DB_USERNAME"), props.getProperty("jdbc.username")));
            password = System.getProperty("db.password", firstNonEmpty(System.getenv("DB_PASSWORD"), props.getProperty("jdbc.password")));
            Class.forName(props.getProperty("jdbc.driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库配置加载失败：" + e.getMessage());
        }
    }

    private DBUtil() {
    }

    private static String firstNonEmpty(String a, String b) {
        return (a != null && !a.trim().isEmpty()) ? a : b;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
