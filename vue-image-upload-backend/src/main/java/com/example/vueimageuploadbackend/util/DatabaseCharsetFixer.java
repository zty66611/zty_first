package com.example.vueimageuploadbackend.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 用于修复数据库字符集问题的工具类
 */
// @Component - 暂时禁用这个类，因为它在启动时引起问题
public class DatabaseCharsetFixer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始执行数据库字符集修复...");
        try {
            executeSqlScript("d:\\temp\\vue-image-upload-backend\\fix_charset.sql");
            System.out.println("数据库字符集修复完成！");
        } catch (Exception e) {
            System.out.println("数据库字符集修复失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 执行SQL脚本文件
     */
    private void executeSqlScript(String scriptPath) throws IOException, SQLException {
        try (Connection connection = dataSource.getConnection();
             BufferedReader reader = new BufferedReader(new FileReader(scriptPath));
             Statement statement = connection.createStatement()) {

            List<String> sqlStatements = parseSqlStatements(reader);
            for (String sql : sqlStatements) {
                if (!sql.trim().isEmpty()) {
                    System.out.println("执行SQL: " + sql);
                    statement.executeUpdate(sql);
                }
            }
        }
    }

    /**
     * 解析SQL脚本文件中的SQL语句
     */
    private List<String> parseSqlStatements(BufferedReader reader) throws IOException {
        List<String> statements = new ArrayList<>();
        StringBuilder currentStatement = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            // 跳过注释行
            if (line.trim().startsWith("--") || line.trim().isEmpty()) {
                continue;
            }
            currentStatement.append(line);
            // 检查是否是语句结束
            if (line.trim().endsWith(";")) {
                statements.add(currentStatement.toString());
                currentStatement.setLength(0);
            }
        }
        // 处理最后一个没有分号结束的语句
        if (currentStatement.length() > 0) {
            statements.add(currentStatement.toString());
        }
        return statements;
    }
}