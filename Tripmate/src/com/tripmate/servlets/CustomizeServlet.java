package com.tripmate.servlets;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tripmate.controller.HtmlUtil;
import com.tripmate.dao.PackageDAO;
import com.tripmate.model.PackageModel;

public class CustomizeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        String userName = loggedIn ? String.valueOf(session.getAttribute("userName")) : "";

        int pkgId = parseInt(request.getParameter("pkg"), 0);
        PackageModel p = new PackageDAO().getById(pkgId);

        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Customize Package", cp, loggedIn, userName);

        if (p == null) {
            out.println("<div class='alert alert-warning'>Package not found.</div>");
            HtmlUtil.pageEnd(out);
            return;
        }

        out.println("<div class='row g-4'><div class='col-lg-7'><div class='tm-card p-4'>");
        out.println("<h4 class='mb-1'>Customize: " + HtmlUtil.esc(p.getName()) + "</h4><div class='text-muted small mb-3'>" + HtmlUtil.esc(p.getDestinationName()) + " | Base INR " + p.getBasePrice() + "</div>");
        out.println("<form method='get' action='" + cp + "/booking'>");
        out.println("<input type='hidden' name='pkg' value='" + p.getPkgId() + "'>");
        out.println("<input type='hidden' id='base' value='" + p.getBasePrice() + "'>");
        out.println("<div class='row g-3'>");
        out.println("<div class='col-md-6'><label class='form-label'>Travel Date</label><input required type='date' name='travelDate' id='travelDate' class='form-control'></div>");
        out.println("<div class='col-md-6'><label class='form-label'>People Count</label><input required type='number' min='1' value='1' name='people' id='people' class='form-control' oninput='calc()'></div>");
        out.println("<div class='col-md-12'><label class='form-label'>Transportation</label><select name='transportMode' class='form-select'>");
        out.println("<option value='" + HtmlUtil.esc(p.getTransportIncluded()) + "'>Included: " + HtmlUtil.esc(p.getTransportIncluded()) + "</option>");
        out.println("<option value='Flight'>Flight</option>");
        out.println("<option value='Train'>Train</option>");
        out.println("<option value='Bus'>Bus</option>");
        out.println("<option value='Self Drive'>Self Drive</option>");
        out.println("</select></div>");
        out.println("<div class='col-md-12'><label class='form-label'>Add Places (comma separated)</label><input name='addedPlaces' class='form-control' placeholder='Nearby attraction names'></div>");
        out.println("<div class='col-md-6'><label class='form-label'>Adjusted Budget (optional)</label><input name='adjustedBudget' id='adjustedBudget' class='form-control' type='number' oninput='calc()'></div>");
        out.println("<div class='col-md-6'><label class='form-label'>Season Match?</label><select name='seasonMatch' id='seasonMatch' class='form-select' onchange='calc()'><option value='0'>No</option><option value='1'>Yes</option></select></div>");
        out.println("<div class='col-md-12'><div class='alert alert-info mb-0'>Estimated Total: <b id='estTotal'>0</b> | Split per person: <b id='split'>0</b></div></div>");
        out.println("<div class='col-md-12 d-grid'><button class='btn tm-btn'>Continue to Booking</button></div>");
        out.println("</div></form></div></div>");

        out.println("<div class='col-lg-5'><div class='tm-card p-4'>");
        out.println("<h5>Package Snapshot</h5>");
        out.println("<p class='small mb-1'><b>Type:</b> " + HtmlUtil.esc(p.getType()) + "</p>");
        out.println("<p class='small mb-1'><b>Duration:</b> " + p.getDurationDays() + " days</p>");
        out.println("<p class='small mb-1'><b>Highlights:</b> " + HtmlUtil.esc(p.getHighlights()) + "</p>");
        out.println("<p class='small mb-0'><b>Transport:</b> " + HtmlUtil.esc(p.getTransportIncluded()) + "</p>");
        out.println("</div></div></div>");

        out.println("<script>");
        out.println("function calc(){var base=parseFloat(document.getElementById('base').value)||0;var people=parseInt(document.getElementById('people').value||'1');if(people<1)people=1;var adj=parseFloat(document.getElementById('adjustedBudget').value||'0');var season=document.getElementById('seasonMatch').value==='1';var total=(adj>0?adj:base*people);if(people>4){total=total*0.85;}if(season){total=total*0.90;}document.getElementById('estTotal').innerText='INR '+total.toFixed(2);document.getElementById('split').innerText='INR '+(total/people).toFixed(2);}calc();");
        out.println("</script>");

        HtmlUtil.pageEnd(out);
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
