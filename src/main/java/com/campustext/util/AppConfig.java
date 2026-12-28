package com.campustext.util;

import java.io.InputStream;
import java.util.Properties;

/** 配置读取：环境变量 > JVM 参数 > 配置文件 db.properties > 代码默认值。 */
public final class AppConfig {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                FILE.load(in);
            }
        } catch (Exception e) {
            throw new ExceptionInInitializerError("读取 db.properties 失败：" + e.getMessage());
        }
    }

    private AppConfig() {
    }

    public static String get(String key, String def) {
        String envKey = key.toUpperCase().replace('.', '_');
        String env = System.getenv(envKey);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        String sys = System.getProperty(key);
        if (sys != null && !sys.isEmpty()) {
            return sys;
        }
        return FILE.getProperty(key, def);
    }
}
