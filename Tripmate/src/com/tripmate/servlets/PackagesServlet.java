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
import com.tripmate.dao.DestinationDAO;
import com.tripmate.dao.PackageDAO;
import com.tripmate.model.Destination;
import com.tripmate.model.PackageModel;

public class PackagesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        render(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        render(request, response);
    }

    private Integer intVal(String s) {
        try { return (s == null || s.trim().isEmpty()) ? null : Integer.valueOf(s.trim()); } catch (Exception e) { return null; }
    }

    private Double dblVal(String s) {
        try { return (s == null || s.trim().isEmpty()) ? null : Double.valueOf(s.trim()); } catch (Exception e) { return null; }
    }

    private void render(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        String userName = loggedIn ? String.valueOf(session.getAttribute("userName")) : "";

        Integer dest = intVal(request.getParameter("dest"));
        String type = request.getParameter("type");
        Double min = dblVal(request.getParameter("minBudget"));
        Double max = dblVal(request.getParameter("maxBudget"));
        String season = request.getParameter("season");
        String climate = request.getParameter("climate");
        List<Destination> destinations = new DestinationDAO().getAll();

        List<PackageModel> list = new PackageDAO().filter(dest, type, min, max, season, climate);

        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Packages", cp, loggedIn, userName);

        out.println("<div class='tm-card p-3 mb-4'><h4 class='mb-3'>Filter Packages</h4>");
        out.println("<form method='post' action='" + cp + "/packages' class='row g-2'>");
        out.println("<div class='col-md-3'><select class='form-select' name='dest'><option value=''>Destination</option>");
        for (Destination d : destinations) {
            String selected = (dest != null && d.getDestId() == dest.intValue()) ? "selected" : "";
            out.println("<option " + selected + " value='" + d.getDestId() + "'>" + HtmlUtil.esc(d.getName()) + " (" + HtmlUtil.esc(d.getCountry()) + ")</option>");
        }
        out.println("</select></div>");
        out.println("<div class='col-md-2'><select class='form-select' name='type'><option value=''>Trip Type</option><option " + sel(type, "SOLO") + ">SOLO</option><option " + sel(type, "COUPLE") + ">COUPLE</option><option " + sel(type, "GROUP") + ">GROUP</option></select></div>");
        out.println("<div class='col-md-2'><input class='form-control' name='minBudget' placeholder='Min Budget' value='" + HtmlUtil.esc(request.getParameter("minBudget")) + "'></div>");
        out.println("<div class='col-md-2'><input class='form-control' name='maxBudget' placeholder='Max Budget' value='" + HtmlUtil.esc(request.getParameter("maxBudget")) + "'></div>");
        out.println("<div class='col-md-2'><input class='form-control' name='season' placeholder='Season' value='" + HtmlUtil.esc(season) + "'></div>");
        out.println("<div class='col-md-1'><input class='form-control' name='climate' placeholder='Climate' value='" + HtmlUtil.esc(climate) + "'></div>");
        out.println("<div class='col-md-12 d-grid'><button class='btn tm-btn'>Apply Filters</button></div>");
        out.println("</form></div>");

        out.println("<div class='row g-3'>");
        if (list.isEmpty()) {
            out.println("<div class='col-12'><div class='alert alert-info'>No packages found for selected filters.</div></div>");
        } else {
            for (PackageModel p : list) {
                out.println("<div class='col-md-6'><div class='tm-card p-3 h-100'>");
                out.println("<img src='" + packageImage(p) + "' class='w-100 rounded-3 mb-3' style='height:190px;object-fit:cover;' alt='package'>");
                out.println("<div class='d-flex justify-content-between align-items-start'><div><h5 class='mb-1'>" + HtmlUtil.esc(p.getName()) + "</h5><div class='small text-muted'>" + HtmlUtil.esc(p.getDestinationName()) + " | " + p.getDurationDays() + " days</div></div><span class='tm-pill'>" + HtmlUtil.esc(p.getType()) + "</span></div>");
                out.println("<p class='small mt-2 mb-1'><b>Highlights:</b> " + HtmlUtil.esc(p.getHighlights()) + "</p>");
                out.println("<p class='small mb-2'><b>Transport:</b> " + HtmlUtil.esc(p.getTransportIncluded()) + "</p>");
                out.println("<p class='small text-success mb-1'><b>Offer:</b> " + offerText(p) + "</p>");
                out.println("<p class='small text-muted'>" + HtmlUtil.esc(p.getDescription()) + "</p>");
                out.println("<h5 class='text-info'>INR " + p.getBasePrice() + "</h5>");
                out.println("<div class='d-flex gap-2'><a class='btn btn-outline-info btn-sm flex-fill' href='" + cp + "/customize?pkg=" + p.getPkgId() + "'>Customize</a>");
                out.println("<a class='btn tm-btn btn-sm flex-fill' href='" + cp + "/booking?pkg=" + p.getPkgId() + "'>Book</a></div>");
                out.println("</div></div>");
            }
        }
        out.println("</div>");
        HtmlUtil.pageEnd(out);
    }

    private String sel(String current, String option) {
        return option.equalsIgnoreCase(current == null ? "" : current) ? "selected" : "";
    }

    private String packageImage(PackageModel p) {
        String d = p.getDestinationName() == null ? "" : p.getDestinationName().toLowerCase();
        if (d.contains("goa")) return "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("manali")) return "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("kerala")) return "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("dubai")) return "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("bali")) return "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("paris")) return "https://images.unsplash.com/photo-1431274172761-fca41d930114?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("udaipur")) return "https://images.unsplash.com/photo-1599661046827-dacde6976548?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("singapore")) return "https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("tokyo")) return "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1200&q=80";
        return "https://picsum.photos/seed/pkg" + p.getPkgId() + "/800/500";
    }

    private String offerText(PackageModel p) {
        String txt = p.getDescription() == null ? "" : p.getDescription().toLowerCase();
        if (txt.contains("offer")) return HtmlUtil.esc(p.getDescription());
        if ("GROUP".equalsIgnoreCase(p.getType())) return "Group Saver 20% OFF + free transfer";
        if ("COUPLE".equalsIgnoreCase(p.getType())) return "Couple Special 15% OFF + dinner";
        return "Solo Smart Deal 10% OFF";
    }
}
