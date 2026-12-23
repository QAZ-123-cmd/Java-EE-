package edu.classscore.web;

/**
 * 登录会话对象：role 为 teacher 或 student。
 */
public record LoginUser(String role, Long id, String name, String className) {

    public static final String KEY = "loginUser";

    public boolean isTeacher() {
        return "teacher".equals(role);
    }
}
