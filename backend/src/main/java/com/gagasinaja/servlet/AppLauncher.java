package com.gagasinaja.servlet;

import com.gagasinaja.dao.DBConnectionManager;
import java.io.File;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/**
 * Embedded Apache Tomcat Launcher agar aplikasi web Java Servlet + JSP + JDBC
 * dapat langsung dijalankan dari VS Code atau terminal tanpa deploy manual.
 */
public class AppLauncher {

    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
            }
        }

        File frontendDir = new File("frontend").getAbsoluteFile();
        File classesDir = new File("build/classes").getAbsoluteFile();
        if (!frontendDir.exists()) {
            throw new IllegalStateException("Folder frontend tidak ditemukan di: " + frontendDir.getAbsolutePath());
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(new File("build/tomcat").getAbsolutePath());
        tomcat.getConnector();

        StandardContext ctx = (StandardContext) tomcat.addWebapp("", frontendDir.getAbsolutePath());
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir.getAbsolutePath(), "/"));
        ctx.setResources(resources);

        System.out.println("============================================================");
        System.out.println("  GAGASIN.AJA - Java Servlet + JDBC Web Application");
        try {
            DBConnectionManager db = DBConnectionManager.getInstance();
            db.ensureSchemaAndSeed();
            System.out.println("  Database JDBC aktif: " + db.getMode().toUpperCase());
        } catch (Exception e) {
            System.out.println("  [Peringatan DB]    : " + e.getMessage());
        }
        System.out.println("  Memulai Tomcat di  : http://localhost:" + port + "/");
        System.out.println("============================================================");

        tomcat.start();
        System.out.println("TOMCAT_READY");
        tomcat.getServer().await();
    }
}
