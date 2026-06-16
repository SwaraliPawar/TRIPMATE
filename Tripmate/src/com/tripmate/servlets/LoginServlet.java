package com.tripmate.servlets;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tripmate.controller.HtmlUtil;
import com.tripmate.dao.UserDAO;
import com.tripmate.model.User;

public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        render(request, response, null, "");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user = new UserDAO().login(email, password);
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getName());
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        render(request, response, "Invalid email or password.", email == null ? "" : email);
    }

    private void render(HttpServletRequest request, HttpServletResponse response, String error, String email) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Login", cp, false, "");
        out.println("<div class='row justify-content-center'><div class='col-md-5'><div class='tm-card p-4'>");
        out.println("<h3 class='mb-3'>Login</h3>");
        if ("1".equals(request.getParameter("registered"))) out.println("<div class='alert alert-success'>Registration successful. Please login.</div>");
        if (error != null) out.println("<div class='alert alert-danger'>" + HtmlUtil.esc(error) + "</div>");
        out.println("<form method='post' action='" + cp + "/login'>");
        out.println("<div class='mb-3'><label class='form-label'>Email</label><input required type='email' name='email' class='form-control' value='" + HtmlUtil.esc(email) + "'></div>");
        out.println("<div class='mb-3'><label class='form-label'>Password</label><input required type='password' name='password' class='form-control'></div>");
        out.println("<button class='btn tm-btn w-100'>Login</button>");
        out.println("</form><div class='mt-3 small'>No account? <a href='" + cp + "/register'>Register here</a></div>");
        out.println("</div></div></div>");
        HtmlUtil.pageEnd(out);
    }
}
