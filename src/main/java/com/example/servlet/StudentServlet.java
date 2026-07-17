package com.example.servlet;

import com.example.bean.Student;
import com.example.bean.User;
import com.example.dao.StudentDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/student")
@MultipartConfig
public class StudentServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        StudentDAO dao = new StudentDAO();
        String action = request.getParameter("action");
        if ("list".equals(action)) {
            int page = request.getParameter("page") != null ? Integer.parseInt(request.getParameter("page")) : 1;
            int size = 10;
            String search = request.getParameter("search");
            String sortBy = request.getParameter("sortBy");
            String sortDir = request.getParameter("sortDir");
            boolean ascending = !"desc".equals(sortDir); // 默认升序
            
            List<Student> students = dao.getStudents(user.getRole(), user.getId(), page, size, search, sortBy, ascending);
            int total = dao.getTotalStudents(user.getRole(), user.getId(), search);
            request.setAttribute("students", students);
            request.setAttribute("total", total);
            request.setAttribute("page", page);
            request.setAttribute("size", size);
            request.setAttribute("search", search);
            request.setAttribute("sortBy", sortBy);
            request.setAttribute("sortDir", sortDir);
            request.getRequestDispatcher("studentList.jsp").forward(request, response);
        } else if ("export".equals(action)) {
            List<Student> students = dao.getStudents(user.getRole(), user.getId(), 1, Integer.MAX_VALUE, null, null, true);
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Students");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("学号");
            header.createCell(2).setCellValue("姓名");
            header.createCell(3).setCellValue("学院");
            int rowNum = 1;
            for (Student s : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getId());
                row.createCell(1).setCellValue(s.getStudentId());
                row.createCell(2).setCellValue(s.getName());
                row.createCell(3).setCellValue(s.getAcademy());
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=students.xlsx");
            workbook.write(response.getOutputStream());
            workbook.close();
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Student student = dao.getStudentById(id);
            request.setAttribute("student", student);
            request.getRequestDispatcher("editStudent.jsp").forward(request, response);
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            dao.deleteStudent(id, user.getRole(), user.getId());
            response.sendRedirect("student?action=list");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        StudentDAO dao = new StudentDAO();
        String action = request.getParameter("action");
        if ("add".equals(action)) {
            Student student = new Student();
            student.setStudentId(request.getParameter("studentId"));
            student.setName(request.getParameter("name"));
            student.setAcademy(request.getParameter("academy"));
            student.setMajor(request.getParameter("major"));
            student.setGrade(request.getParameter("grade"));
            student.setIntroduction(request.getParameter("introduction"));
            dao.addStudent(student, user.getRole(), user.getId());
        } else if ("update".equals(action)) {
            Student student = new Student();
            student.setId(Integer.parseInt(request.getParameter("id")));
            student.setStudentId(request.getParameter("studentId"));
            student.setName(request.getParameter("name"));
            student.setAcademy(request.getParameter("academy"));
            student.setMajor(request.getParameter("major"));
            student.setGrade(request.getParameter("grade"));
            student.setIntroduction(request.getParameter("introduction"));
            dao.updateStudent(student, user.getRole(), user.getId());
        } else if ("batchDelete".equals(action)) {
            String[] idsStr = request.getParameterValues("ids");
            if (idsStr != null) {
                int[] ids = new int[idsStr.length];
                for (int i = 0; i < idsStr.length; i++) {
                    ids[i] = Integer.parseInt(idsStr[i]);
                }
                dao.batchDelete(ids, user.getRole(), user.getId());
            }
        } else if ("batchAdd".equals(action)) {
            Part filePart = request.getPart("file");
            if (filePart != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), "UTF-8"));
                List<String[]> data = new ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    data.add(line.split(","));
                }
                dao.batchAdd(data, user.getRole(), user.getId());
            }
        }
        response.sendRedirect("student?action=list");
    }
}