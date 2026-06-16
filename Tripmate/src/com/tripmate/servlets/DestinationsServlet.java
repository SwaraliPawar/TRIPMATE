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
import com.tripmate.model.Destination;

public class DestinationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        String userName = loggedIn ? String.valueOf(session.getAttribute("userName")) : "";

        List<Destination> list = new DestinationDAO().getAll();
        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Destinations", cp, loggedIn, userName);
        out.println("<div class='d-flex justify-content-between align-items-center mb-3'><h3 class='mb-0'>Explore Destinations</h3><a class='btn btn-outline-info btn-sm' href='" + cp + "/packages'>View All Packages</a></div>");
        out.println("<div class='row g-3'>");
        for (Destination d : list) {
            out.println("<div class='col-md-4'><div class='tm-card h-100'>");
            out.println("<img src='" + destinationImage(d, cp) + "' class='w-100' style='height:190px;object-fit:cover;' alt='destination'>");
            out.println("<div class='p-3'><h5>" + HtmlUtil.esc(d.getName()) + "</h5>");
            out.println("<p class='small text-muted mb-2'>" + HtmlUtil.esc(d.getCountry()) + "</p>");
            out.println("<div class='d-flex gap-2 mb-3'><span class='tm-pill'>" + HtmlUtil.esc(d.getClimate()) + "</span><span class='tm-pill'>Best " + HtmlUtil.esc(d.getBestSeason()) + "</span></div>");
            out.println("<a class='btn tm-btn btn-sm w-100' href='" + cp + "/packages?dest=" + d.getDestId() + "'>Choose Packages</a>");
            out.println("</div></div></div>");
        }
        out.println("</div>");
        HtmlUtil.pageEnd(out);
    }

    private String destinationImage(Destination d, String cp) {
        String n = d.getName() == null ? "" : d.getName().toLowerCase();
        if (n.contains("goa")) return "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("manali")) return "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("kerala")) return "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("jaipur")) return "https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("dubai")) return "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("bali")) return "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("paris")) return "https://images.unsplash.com/photo-1431274172761-fca41d930114?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("zurich")) return "https://images.unsplash.com/photo-1534413340928-7bd74b651f77?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("rajasthan")) return "https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("singapore")) return "https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("italy")) return "https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?auto=format&fit=crop&w=1200&q=80";
        if (n.contains("tokyo")) return "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1200&q=80";
        String image = d.getImageUrl() == null ? "" : d.getImageUrl().trim();
        if (image.startsWith("assets/")) return cp + "/" + image;
        return HtmlUtil.esc(image);
    }
}
