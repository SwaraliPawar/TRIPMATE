package com.tripmate.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tripmate.controller.HtmlUtil;
import com.tripmate.dao.BookingDAO;
import com.tripmate.model.BookingView;

public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = ((Integer) session.getAttribute("userId")).intValue();
        String userName = String.valueOf(session.getAttribute("userName"));
        List<BookingView> list = new BookingDAO().listByUser(userId);

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Dashboard", cp, true, userName);

        int totalBookings = list.size();
        int confirmed = 0;
        int pending = 0;
        for (BookingView b : list) {
            String s = b.getStatus() == null ? "" : b.getStatus().toLowerCase();
            if (s.contains("confirm")) {
                confirmed++;
            } else if (s.contains("pending")) {
                pending++;
            }
        }

        out.println("<style>");
        out.println(".tm-dash-hero{background:linear-gradient(120deg,#0ea5e9,#0284c7);border-radius:18px;padding:22px;color:#fff;box-shadow:0 14px 24px rgba(2,132,199,.2);}");
        out.println(".tm-dash-metric{background:#fff;border:1px solid #dbeafe;border-radius:14px;padding:14px 16px;}");
        out.println(".tm-dash-metric .num{font-size:1.7rem;font-weight:800;color:#0b4f76;line-height:1;}");
        out.println(".tm-dash-metric .lbl{font-size:.82rem;color:#64748b;text-transform:uppercase;letter-spacing:.5px;}");
        out.println(".tm-dash-panel{background:#fff;border:1px solid #dbeafe;border-radius:14px;box-shadow:0 8px 20px rgba(14,165,233,.08);}");
        out.println(".tm-dash-table thead th{background:#f0f9ff;color:#0b4f76;border-bottom:1px solid #dbeafe;font-size:.86rem;}");
        out.println(".tm-status{padding:5px 10px;border-radius:999px;font-size:12px;font-weight:700;background:#e0f2fe;color:#0369a1;}");
        out.println("</style>");

        out.println("<div class='tm-dash-hero mb-4'>");
        out.println("<div class='d-flex flex-wrap justify-content-between align-items-center gap-3'>");
        out.println("<div><h3 class='mb-1'>Welcome back, " + HtmlUtil.esc(userName) + "</h3><div class='small'>Track plans, manage bookings, and discover your next getaway.</div></div>");
        out.println("<a class='btn btn-light btn-sm fw-semibold' href='" + cp + "/packages'>Book New Trip</a>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='row g-3 mb-4'>");
        out.println("<div class='col-md-4'><div class='tm-dash-metric'><div class='lbl'>Total Bookings</div><div class='num'>" + totalBookings + "</div></div></div>");
        out.println("<div class='col-md-4'><div class='tm-dash-metric'><div class='lbl'>Confirmed Trips</div><div class='num'>" + confirmed + "</div></div></div>");
        out.println("<div class='col-md-4'><div class='tm-dash-metric'><div class='lbl'>Pending / Active</div><div class='num'>" + pending + "</div></div></div>");
        out.println("</div>");

        out.println("<div class='row g-4'>");
        out.println("<div class='col-lg-3'><div class='tm-dash-panel p-3'><h5 class='mb-1'>Quick Access</h5><div class='small text-muted mb-3'>Welcome back, " + HtmlUtil.esc(userName) + "</div>");
        out.println("<a class='btn btn-outline-info btn-sm w-100 mb-2' href='" + cp + "/destinations'>Explore Destinations</a>");
        out.println("<a class='btn btn-outline-info btn-sm w-100 mb-2' href='" + cp + "/packages'>Find Packages</a>");
        out.println("<a class='btn tm-btn btn-sm w-100' href='" + cp + "/packages'>Plan New Trip</a></div></div>");

        out.println("<div class='col-lg-9'><div class='tm-dash-panel p-3'><div class='d-flex justify-content-between align-items-center mb-3'><h4 class='mb-0'>My Bookings</h4><a class='btn tm-btn btn-sm' href='" + cp + "/packages'>New Booking</a></div>");
        String msg = request.getParameter("msg");
        if (msg != null && !msg.trim().isEmpty()) {
            out.println("<div class='alert alert-info py-2'>" + HtmlUtil.esc(msg) + "</div>");
        }

        if (list.isEmpty()) {
            out.println("<div class='alert alert-warning mb-0'>No bookings yet. Start with a package.</div>");
        } else {
            out.println("<div class='table-responsive'><table class='table table-hover align-middle tm-dash-table'>");
            out.println("<thead><tr><th>ID</th><th>Package</th><th>Trip</th><th>Date</th><th>People</th><th>Total</th><th>Status</th><th>Split</th></tr></thead><tbody>");
            for (BookingView b : list) {
                out.println("<tr><td>#" + b.getBookingId() + "</td><td>" + HtmlUtil.esc(b.getPackageName()) + "<div class='small text-muted'>" + HtmlUtil.esc(b.getDestinationName()) + "</div></td><td>" + HtmlUtil.esc(b.getTripType()) + "</td><td>" + HtmlUtil.esc(b.getTravelDate()) + "</td><td>" + b.getPeopleCount() + "</td><td>INR " + String.format("%.2f", b.getTotalAmount()) + "</td><td><span class='tm-status'>" + HtmlUtil.esc(b.getStatus()) + "</span></td><td class='small'>" + HtmlUtil.esc(b.getSplitDetails()) + "</td></tr>");
            }
            out.println("</tbody></table></div>");
        }
        out.println("</div></div></div>");

        HtmlUtil.pageEnd(out);
    }
}
