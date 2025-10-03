package com.kingkongapps.wordmaster.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MariaDBComment {
    // DB 접속 정보
    private static final String URL = "jdbc:mariadb://ec2-43-201-22-29.ap-northeast-2.compute.amazonaws.com:3306/cgmoffice?useUnicode=true&characterEncoding=utf8";
    private static final String USER = "devuser";
    private static final String PASSWORD = "devuser@316!";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("[INFO] ✅ DB 연결 성공");

            List<String> tables = getAllTables(conn);

            for (String table : tables) {
                System.out.println("\n[INFO] 테이블 처리 중: " + table);
                List<ColumnInfo> columns = getColumns(conn, table);

                for (ColumnInfo col : columns) {
                    String hangulComment = callHangulComment(col.name); // 외부 API 호출
                    if (hangulComment != null && !hangulComment.isEmpty()) {
                        addOrUpdateColumnComment(conn, table, col, hangulComment);
                        System.out.printf("  -> [%s] %s → %s%n", table, col.name, hangulComment);
                    }
                }
            }

            System.out.println("\n[INFO] ✅ 전체 작업 완료!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** 모든 테이블 이름 조회 */
    private static List<String> getAllTables(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        String sql = "SHOW TABLES";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String tableName = rs.getString(1);
                System.out.println("tableName=" + tableName);

                if( tableName.startsWith("tb_")) {
                    tables.add(rs.getString(1));
//                    break;
                }
            }
        }
        return tables;
    }

    /** 테이블의 컬럼 정보 조회 */
    private static List<ColumnInfo> getColumns(Connection conn, String tableName) throws SQLException {
        List<ColumnInfo> columns = new ArrayList<>();
        String sql = "SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, COLUMN_COMMENT " +
                "FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tableName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ColumnInfo info = new ColumnInfo();
                    info.name = rs.getString("COLUMN_NAME");
                    info.type = rs.getString("COLUMN_TYPE");
                    info.nullable = rs.getString("IS_NULLABLE");
                    info.defaultValue = rs.getString("COLUMN_DEFAULT");
                    info.comment = rs.getString("COLUMN_COMMENT");
                    columns.add(info);
                }
            }
        }
        return columns;
    }

    /** COMMENT 추가 또는 갱신 */
    private static void addOrUpdateColumnComment(Connection conn, String table, ColumnInfo col, String hangulComment) throws SQLException {
        String alterSql = String.format(
                "ALTER TABLE `%s` MODIFY COLUMN `%s` %s %s %s COMMENT '%s'",
                table,
                col.name,
                col.type,
                "YES".equalsIgnoreCase(col.nullable) ? "NULL" : "NOT NULL",
                (col.defaultValue != null ? "DEFAULT " + col.defaultValue  : ""),
                hangulComment.replace("'", "''") // SQL Injection 방지용 escape
        );

        try (Statement stmt = conn.createStatement()) {
            //
            System.out.println("alter table...");
            System.out.println(alterSql);
            stmt.execute(alterSql);
        }
    }

    /** 외부 API 호출 예시 (여기서는 단순히 더미 구현) */
//    private static String callHangulComment(String engColumnName) {
//        // TODO: 실제 외부 API 호출 로직을 구현하세요.
//        // 예: HttpClient 사용해서 REST API 호출 후 결과 반환
//        // 여기서는 예제로 단순 변환
//        return "한글_" + engColumnName;
//    }

    private static String callHangulComment(String engColumnName) {
        try {
            // 1️⃣ API 엔드포인트 예제 (GET 방식)
            String apiUrl = "https://www.kingkongapps.kr:37070/terms/comment?column=" + engColumnName;
//            apiUrl = "http://127.0.0.1:37070/terms/comment?column=" + engColumnName;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .GET()
                    .header("Accept", "application/json") // 필요 시 헤더 추가
                    .build();

            // 2️⃣ API 호출
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // 3️⃣ 응답 JSON 예: {"comment":"사용자 아이디"}
                String body = response.body();
                return parseCommentFromJson(body);
            } else {
                System.err.println("[WARN] API 호출 실패: " + response.statusCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /** JSON에서 comment 필드만 추출하는 간단한 파서 */
    private static String parseCommentFromJson(String json) {
        // {"comment":"사용자 아이디"} 형태라고 가정
        int start = json.indexOf(":");
        int end = json.lastIndexOf("}");
        if (start > 0 && end > start) {
            return json.substring(start + 2, end - 1); // 따옴표 제거
        }
        return "";
    }

    /** 컬럼 메타데이터 저장용 DTO */
    static class ColumnInfo {
        String name;
        String type;
        String nullable;
        String defaultValue;
        String comment;
    }
}
