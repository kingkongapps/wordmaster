package com.kingkongapps.wordmaster.util;

public class StringConverter {

    // ✅ snake_case → camelCase 변환
    public static String toCamelCase(String str) {
        if (str == null || str.isEmpty()) return str;

        str = str.toLowerCase(); // 전체 소문자로 변환
        String[] parts = str.split("_"); // "_" 기준으로 나누기

        StringBuilder result = new StringBuilder(parts[0]); // 첫 단어는 그대로

        // 두 번째 단어부터 첫 글자를 대문자로 변환
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].length() > 0) {
                result.append(parts[i].substring(0, 1).toUpperCase())
                        .append(parts[i].substring(1));
            }
        }
        return result.toString();
    }

    // ✅ 단순히 모두 소문자로 변환 (snake_case 유지)
    public static String toSnakeCase(String str) {
        if (str == null) return null;
        return str.toLowerCase();
    }

    // ✅ 테스트용 main()
    public static void main(String[] args) {
        System.out.println(toCamelCase("user_name"));       // 👉 userName
        System.out.println(toCamelCase("hello_world_java")); // 👉 helloWorldJava

        System.out.println(toSnakeCase("HelloWorld"));       // 👉 helloworld
        System.out.println(toSnakeCase("USER_NAME"));        // 👉 user_name
    }
}
