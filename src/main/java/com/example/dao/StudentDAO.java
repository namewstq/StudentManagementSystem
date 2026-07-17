package com.example.dao;

import com.example.bean.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StudentDAO extends BaseDAO {
    public List<Student> getStudents(String role, int userId, int page, int size, String search, String sortBy, boolean ascending) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.*, u.username AS publisher_username FROM students s JOIN users u ON s.publisher_id = u.id";
        if (search != null && !search.isEmpty()) {
            // 解析搜索词，支持引号包裹的短语和+分隔的多关键词
            List<String> keywords = parseSearchTerms(search);
            StringBuilder whereClause = new StringBuilder(" WHERE (");
            for (int i = 0; i < keywords.size(); i++) {
                if (i > 0) {
                    whereClause.append(" AND ");
                }
                whereClause.append("(s.name LIKE ? OR s.student_id LIKE ?)");
            }
            whereClause.append(")");
            sql += whereClause.toString();
            
            if ("teacher".equals(role)) {
                sql += " AND s.publisher_id = ?";
            } else if ("student".equals(role)) {
                // 使用student_id关联，通过userId获取用户名来匹配
                sql += " AND s.student_id = (SELECT username FROM users WHERE id = ?)";
            }
        } else {
            if ("teacher".equals(role)) {
                sql += " WHERE s.publisher_id = ?";
            } else if ("student".equals(role)) {
                // 使用student_id关联，通过userId获取用户名来匹配
                sql += " WHERE s.student_id = (SELECT username FROM users WHERE id = ?)";
            }
        }
        
        // 添加排序
        if (sortBy != null && !sortBy.isEmpty()) {
            switch (sortBy) {
                case "studentId":
                    sql += " ORDER BY s.student_id";
                    break;
                case "name":
                    sql += " ORDER BY s.name";
                    break;
                default:
                    sql += " ORDER BY s.id";
                    break;
            }
            sql += ascending ? " ASC" : " DESC";
        } else {
            sql += " ORDER BY s.id DESC";
        }
        
        sql += " LIMIT ? OFFSET ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (search != null && !search.isEmpty()) {
                // 为每个关键词设置参数
                List<String> keywords = parseSearchTerms(search);
                for (String keyword : keywords) {
                    String trimmedKeyword = keyword.trim();
                    pstmt.setString(paramIndex++, "%" + trimmedKeyword + "%");
                    pstmt.setString(paramIndex++, "%" + trimmedKeyword + "%");
                }
            }
            if ("teacher".equals(role) || "student".equals(role)) {
                pstmt.setInt(paramIndex++, userId);
            }
            pstmt.setInt(paramIndex++, size);
            pstmt.setInt(paramIndex, (page - 1) * size);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setAcademy(rs.getString("academy"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getString("grade"));
                student.setIntroduction(rs.getString("introduction"));
                student.setPublisherId(rs.getInt("publisher_id"));
                student.setPublisherUsername(rs.getString("publisher_username"));
                // 不再设置studentUserId，因为我们现在使用student_id直接关联
                students.add(student);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    public int getTotalStudents(String role, int userId, String search) {
        int total = 0;
        String sql = "SELECT COUNT(*) FROM students s JOIN users u ON s.publisher_id = u.id";
        if (search != null && !search.isEmpty()) {
            // 解析搜索词，支持引号包裹的短语和+分隔的多关键词
            List<String> keywords = parseSearchTerms(search);
            StringBuilder whereClause = new StringBuilder(" WHERE (");
            for (int i = 0; i < keywords.size(); i++) {
                if (i > 0) {
                    whereClause.append(" AND ");
                }
                whereClause.append("(s.name LIKE ? OR s.student_id LIKE ?)");
            }
            whereClause.append(")");
            sql += whereClause.toString();
            
            if ("teacher".equals(role)) {
                sql += " AND s.publisher_id = ?";
            } else if ("student".equals(role)) {
                // 使用student_id关联，通过userId获取用户名来匹配
                sql += " AND s.student_id = (SELECT username FROM users WHERE id = ?)";
            }
        } else {
            if ("teacher".equals(role)) {
                sql += " WHERE s.publisher_id = ?";
            } else if ("student".equals(role)) {
                // 使用student_id关联，通过userId获取用户名来匹配
                sql += " WHERE s.student_id = (SELECT username FROM users WHERE id = ?)";
            }
        }
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int paramIndex = 1;
            if (search != null && !search.isEmpty()) {
                // 为每个关键词设置参数
                List<String> keywords = parseSearchTerms(search);
                for (String keyword : keywords) {
                    String trimmedKeyword = keyword.trim();
                    pstmt.setString(paramIndex++, "%" + trimmedKeyword + "%");
                    pstmt.setString(paramIndex++, "%" + trimmedKeyword + "%");
                }
            }
            if ("teacher".equals(role) || "student".equals(role)) {
                pstmt.setInt(paramIndex, userId);
            }
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }

    private List<String> parseSearchTerms(String search) {
        List<String> terms = new ArrayList<>();
        
        // 匹配引号包裹的内容
        Pattern quotedPattern = Pattern.compile("\"([^\"]*)\"|([^+]+)");
        Matcher matcher = quotedPattern.matcher(search);
        
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                // 引号包裹的内容
                terms.add(matcher.group(1));
            } else if (matcher.group(2) != null) {
                // 普通内容，如果是+分隔的则进一步拆分
                String term = matcher.group(2);
                if (term.contains("+")) {
                    // 拆分+号
                    String[] subTerms = term.split("\\+");
                    for (String subTerm : subTerms) {
                        if (!subTerm.trim().isEmpty()) {
                            terms.add(subTerm.trim());
                        }
                    }
                } else {
                    terms.add(term.trim());
                }
            }
        }
        
        // 如果没有匹配到任何内容，则将整个搜索字符串作为一个词
        if (terms.isEmpty()) {
            terms.add(search);
        }
        
        return terms;
    }

    public void addStudent(Student student, String role, int userId) {
        String sql = "INSERT INTO students (student_id, name, academy, major, grade, introduction, publisher_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getAcademy());
            pstmt.setString(4, student.getMajor());
            pstmt.setString(5, student.getGrade());
            pstmt.setString(6, student.getIntroduction());
            int publisher = "student".equals(role) ? 0 : userId;
            if (publisher == 0) {
                pstmt.setNull(7, Types.INTEGER);
            } else {
                pstmt.setInt(7, publisher);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStudent(Student student, String role, int userId) {
        Student existing = getStudentById(student.getId());
        if (existing == null || (!"admin".equals(role) && userId != existing.getPublisherId() && !"student".equals(role))) {
            return; // 无权限
        }
        String sql = "UPDATE students SET student_id = ?, name = ?, academy = ?, major = ?, grade = ?, introduction = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getAcademy());
            pstmt.setString(4, student.getMajor());
            pstmt.setString(5, student.getGrade());
            pstmt.setString(6, student.getIntroduction());
            pstmt.setInt(7, student.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent(int id, String role, int userId) {
        Student existing = getStudentById(id);
        if (existing == null || (!"admin".equals(role) && userId != existing.getPublisherId())) {
            return; // 无权限
        }
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setAcademy(rs.getString("academy"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getString("grade"));
                student.setIntroduction(rs.getString("introduction"));
                student.setPublisherId(rs.getInt("publisher_id"));
                // 不再设置studentUserId，因为我们现在使用student_id直接关联
                return student;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void batchDelete(int[] ids, String role, int userId) {
        for (int id : ids) {
            deleteStudent(id, role, userId);
        }
    }

    public void batchAdd(List<String[]> data, String role, int userId) {
        for (String[] row : data) {
            Student student = new Student();
            student.setStudentId(row[0]);
            student.setName(row[1]);
            student.setAcademy(row[2]);
            student.setMajor(row[3]);
            student.setGrade(row[4]);
            student.setIntroduction(row[5]);
            addStudent(student, role, userId);
        }
    }
}