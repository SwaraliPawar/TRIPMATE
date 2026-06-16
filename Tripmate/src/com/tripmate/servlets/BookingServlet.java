package com.tripmate.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.sql.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tripmate.controller.HtmlUtil;
import com.tripmate.dao.BookingDAO;
import com.tripmate.dao.CustomizationDAO;
import com.tripmate.dao.PackageDAO;
import com.tripmate.model.Booking;
import com.tripmate.model.Customization;
import com.tripmate.model.PackageModel;

public class BookingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            String redirect = request.getContextPath() + "/login?next=" + URLEncoder.encode(request.getRequestURI(), "UTF-8");
            response.sendRedirect(redirect);
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        String cp = request.getContextPath();
        PrintWriter out = response.getWriter();

        int pkgId = parseInt(request.getParameter("pkg"), 0);
        int people = parseInt(request.getParameter("people"), 1);
        String travelDate = nvl(request.getParameter("travelDate"), "");
        String addedPlaces = nvl(request.getParameter("addedPlaces"), "");
        String transportMode = nvl(request.getParameter("transportMode"), "");
        double adjustedBudget = parseDouble(request.getParameter("adjustedBudget"), 0.0);
        boolean seasonMatch = "1".equals(request.getParameter("seasonMatch"));

        PackageModel p = new PackageDAO().getById(pkgId);
        if (p == null) {
            HtmlUtil.pageStart(out, "Booking", cp, true, String.valueOf(session.getAttribute("userName")));
            out.println("<div class='alert alert-danger'>Invalid package selected.</div>");
            HtmlUtil.pageEnd(out);
            return;
        }

        if (people < 1) people = 1;
        double total = adjustedBudget > 0 ? adjustedBudget : p.getBasePrice() * people;
        double discount = 0;
        if (people > 4) discount += 15;
        if (seasonMatch) discount += 10;
        total = total * (1 - discount / 100.0);

        HtmlUtil.pageStart(out, "Booking", cp, true, String.valueOf(session.getAttribute("userName")));
        out.println("<div class='row g-4'><div class='col-lg-8'><div class='tm-card p-4'>");
        out.println("<h4 class='mb-3'>Review & Book</h4>");
        out.println("<form method='post' action='" + cp + "/booking' id='bookingForm'>");
        out.println("<input type='hidden' name='pkg' value='" + p.getPkgId() + "'>");
        out.println("<input type='hidden' name='people' id='hPeople' value='" + people + "'>");
        out.println("<input type='hidden' name='travelDate' value='" + HtmlUtil.esc(travelDate) + "'>");
        out.println("<input type='hidden' name='addedPlaces' value='" + HtmlUtil.esc(addedPlaces) + "'>");
        out.println("<input type='hidden' name='transportMode' value='" + HtmlUtil.esc(transportMode) + "'>");
        out.println("<input type='hidden' name='adjustedBudget' value='" + adjustedBudget + "'>");
        out.println("<input type='hidden' name='discountPercent' id='discountPercent' value='" + discount + "'>");
        out.println("<input type='hidden' name='totalAmount' id='totalAmount' value='" + total + "'>");

        out.println("<div class='row g-3'>");
        out.println("<div class='col-md-6'><label class='form-label'>Trip Type</label><div class='form-control'>");
        out.println("<input checked type='radio' name='tripType' value='ONE_WAY' onclick='calcTrip()'> One-way &nbsp; ");
        out.println("<input type='radio' name='tripType' value='ROUND_TRIP' onclick='calcTrip()'> Round-trip");
        out.println("</div></div>");
        out.println("<div class='col-md-6'><label class='form-label'>People</label><input id='people' type='number' min='1' value='" + people + "' class='form-control' oninput='calcTrip()'></div>");
        out.println("<div class='col-md-12'><label class='form-label'>Payment</label><button type='submit' class='btn tm-btn w-100'>Mock Pay & Confirm Booking</button></div>");
        out.println("</div></form>");
        out.println("</div></div>");

        out.println("<div class='col-lg-4'><div class='tm-card p-4'>");
        out.println("<h5 class='mb-2'>Summary</h5>");
        out.println("<p class='small mb-1'><b>Package:</b> " + HtmlUtil.esc(p.getName()) + "</p>");
        out.println("<p class='small mb-1'><b>Destination:</b> " + HtmlUtil.esc(p.getDestinationName()) + "</p>");
        out.println("<p class='small mb-1'><b>Date:</b> " + HtmlUtil.esc(travelDate) + "</p>");
        out.println("<p class='small mb-1'><b>Transport:</b> " + HtmlUtil.esc(transportMode.isEmpty() ? p.getTransportIncluded() : transportMode) + "</p>");
        out.println("<p class='small mb-1'><b>Added Places:</b> " + HtmlUtil.esc(addedPlaces) + "</p>");
        out.println("<p class='small mb-1'><b>Discount:</b> <span id='dshow'>" + discount + "%</span></p>");
        out.println("<h4 class='text-info mt-2'>INR <span id='showTotal'>" + String.format("%.2f", total) + "</span></h4>");
        out.println("<div class='small text-muted'>Equal split: INR <span id='showSplit'>" + String.format("%.2f", total / people) + "</span> per person</div>");
        out.println("</div></div></div>");

        out.println("<script>");
        out.println("var base=" + (adjustedBudget > 0 ? adjustedBudget : p.getBasePrice()) + "; var baseDiscount=" + discount + "; function calcTrip(){var ppl=parseInt(document.getElementById('people').value||'1');if(ppl<1)ppl=1;document.getElementById('hPeople').value=ppl;var t=document.querySelector('input[name=tripType]:checked').value;var subtotal=(" + (adjustedBudget > 0 ? "base" : "base*ppl") + ");var dis=0;if(ppl>4)dis+=15;" + (seasonMatch ? "dis+=10;" : "") + "var total=subtotal*(1-dis/100);if(t==='ROUND_TRIP'){total=total*1.2;}document.getElementById('discountPercent').value=dis;document.getElementById('totalAmount').value=total.toFixed(2);document.getElementById('showTotal').innerText=total.toFixed(2);document.getElementById('showSplit').innerText=(total/ppl).toFixed(2);document.getElementById('dshow').innerText=dis+'%';}calcTrip();");
        out.println("</script>");
        HtmlUtil.pageEnd(out);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = ((Integer) session.getAttribute("userId")).intValue();
        int pkgId = parseInt(request.getParameter("pkg"), 0);
        int people = parseInt(request.getParameter("people"), 1);
        String tripType = nvl(request.getParameter("tripType"), "ONE_WAY");
        String date = nvl(request.getParameter("travelDate"), "");
        double totalAmount = parseDouble(request.getParameter("totalAmount"), 0.0);
        double discountPercent = parseDouble(request.getParameter("discountPercent"), 0.0);
        String addedPlaces = nvl(request.getParameter("addedPlaces"), "");
        String transportMode = nvl(request.getParameter("transportMode"), "");
        double adjustedBudget = parseDouble(request.getParameter("adjustedBudget"), 0.0);

        if (people < 1) people = 1;
        String split = "INR " + String.format("%.2f", (totalAmount / people)) + " per person"
                + (transportMode.isEmpty() ? "" : " | Transport: " + transportMode);

        Booking b = new Booking();
        b.setUserId(userId);
        b.setPkgId(pkgId);
        b.setTripType(tripType);
        b.setTravelDate(date.isEmpty() ? new Date(System.currentTimeMillis()) : Date.valueOf(date));
        b.setPeopleCount(people);
        b.setTotalAmount(totalAmount);
        b.setStatus("CONFIRMED");
        b.setGroupSplitDetails(split);

        int bookingId = new BookingDAO().create(b);
        if (bookingId > 0) {
            Customization c = new Customization();
            c.setBookingId(bookingId);
            c.setAddedPlaces(addedPlaces);
            c.setAdjustedBudget(adjustedBudget);
            c.setDiscountApplied(discountPercent);
            new CustomizationDAO().create(c);
            response.sendRedirect(request.getContextPath() + "/dashboard?msg=Booking%20confirmed");
            return;
        }
        response.sendRedirect(request.getContextPath() + "/dashboard?msg=Booking%20failed");
    }

    private int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private double parseDouble(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }

    private String nvl(String s, String def) {
        return s == null ? def : s;
    }
}
