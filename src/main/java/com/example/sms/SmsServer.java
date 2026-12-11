package com.example.sms;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class SmsServer {

    private static final int PORT = 8080;
    private static final String CONTEXT_PATH = "/student-info-system";

    public static void main(String[] args) throws Exception {
        File docBase = new File("src/main/webapp");
        if (!docBase.exists()) {
            docBase = new File("webapp");
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File("target/tomcat").getAbsolutePath());
        tomcat.setPort(PORT);
        tomcat.getConnector();
        tomcat.setAddDefaultWebXmlToWebapp(false);

        Context context = tomcat.addWebapp(CONTEXT_PATH, docBase.getAbsolutePath());
        context.setReloadable(false);

        tomcat.start();

        String url = "http://localhost:" + PORT + CONTEXT_PATH + "/login";
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  学生信息管理系统 启动成功");
        System.out.println("  访问地址：" + url);
        System.out.println("  管理员账号：admin / admin123");
        System.out.println("==================================================");
        System.out.println();

        tomcat.getServer().await();
    }
}