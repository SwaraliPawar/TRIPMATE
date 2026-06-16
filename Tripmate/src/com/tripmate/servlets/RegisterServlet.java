package com.tripmate.servlets;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tripmate.controller.HtmlUtil;
import com.tripmate.dao.UserDAO;
import com.tripmate.model.User;
import com.tripmate.util.DBConnection;

public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        render(request, response, null, "", "", "");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = new User();
        user.setName(request.getParameter("name"));
        user.setEmail(request.getParameter("email"));
        user.setPassword(request.getParameter("password"));
        user.setPhone(request.getParameter("phone"));
        user.setRole("USER");

        String name = val(request.getParameter("name"));
        String email = val(request.getParameter("email"));
        String phone = val(request.getParameter("phone"));
        String password = val(request.getParameter("password"));
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            render(request, response, "All fields are required.", name, email, phone);
            return;
        }

        boolean ok = new UserDAO().register(user);
        if (ok) {
            response.sendRedirect(request.getContextPath() + "/login?registered=1");
            return;
        }
        String dbError = DBConnection.getLastError();
        String msg = "Registration failed. Email may already exist.";
        if (!dbError.isEmpty()) {
            msg = "Registration failed. DB error: " + dbError + ". Update schema credentials in DBConnection or env vars TRIPMATE_DB_USER/TRIPMATE_DB_PASS.";
        }
        render(request, response, msg, name, email, phone);
    }

    private void render(HttpServletRequest request, HttpServletResponse response, String error, String name, String email, String phone) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Register", cp, false, "");
        out.println("<div class='row justify-content-center'><div class='col-md-6'><div class='tm-card p-4'>");
        out.println("<h3 class='mb-3'>Create Account</h3>");
        if (error != null) out.println("<div class='alert alert-danger'>" + HtmlUtil.esc(error) + "</div>");
        out.println("<form method='post' action='" + cp + "/register'>");
        out.println("<div class='row g-3'>");
        out.println("<div class='col-md-6'><label class='form-label'>Name</label><input required name='name' class='form-control' value='" + HtmlUtil.esc(name) + "'></div>");
        out.println("<div class='col-md-6'><label class='form-label'>Phone</label><input required name='phone' class='form-control' value='" + HtmlUtil.esc(phone) + "'></div>");
        out.println("<div class='col-md-12'><label class='form-label'>Email</label><input required type='email' name='email' class='form-control' value='" + HtmlUtil.esc(email) + "'></div>");
        out.println("<div class='col-md-12'><label class='form-label'>Password</label><input required type='password' name='password' class='form-control'></div>");
        out.println("</div><button class='btn tm-btn mt-3 w-100'>Register</button></form>");
        out.println("</div></div></div>");
        HtmlUtil.pageEnd(out);
    }

    private String val(String s) {
        return s == null ? "" : s.trim();
    }
}
