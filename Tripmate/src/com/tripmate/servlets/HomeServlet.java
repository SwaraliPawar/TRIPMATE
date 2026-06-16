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

public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        String userName = loggedIn ? String.valueOf(session.getAttribute("userName")) : "";

        List<Destination> destinations = new DestinationDAO().getAll();
        List<PackageModel> featured = new PackageDAO().getFeatured(6);

        PrintWriter out = response.getWriter();
        String cp = request.getContextPath();
        HtmlUtil.pageStart(out, "Tripmate - Home", cp, loggedIn, userName);

        out.println("<section class='tm-hero mb-4'>");
        out.println("<div class='row align-items-center g-4'><div class='col-lg-7'>");
        out.println("<h1 class='fw-bold'>Plan your perfect trip with Tripmate</h1>");
        out.println("<p class='text-muted mb-3'>Simple planning for solo, couple, or group travel. Customize packages, compare offers, and book in minutes.</p>");
        out.println("<form class='row g-2' method='get' action='" + cp + "/packages'>");
        out.println("<div class='col-md-8'><input class='form-control' name='season' placeholder='Season (Winter/Summer)'></div>");
        out.println("<div class='col-md-4 d-grid'><button class='btn tm-btn'>Search</button></div>");
        out.println("</form></div>");
        out.println("<div class='col-lg-5 tm-hide-mobile'><div class='tm-hero-logo-wrap'><div class='tm-hero-logo' aria-label='Tripmate logo'>");
        out.println("<svg viewBox='0 0 320 320' fill='none' xmlns='http://www.w3.org/2000/svg'>");
        out.println("<defs><linearGradient id='tmStroke' x1='0' y1='0' x2='1' y2='1'><stop offset='0%' stop-color='#0ea5e9'/><stop offset='100%' stop-color='#0369a1'/></linearGradient></defs>");
        out.println("<path d='M160 54C102 54 56 100 56 158C56 236 160 294 160 294S264 236 264 158C264 100 218 54 160 54Z' fill='white' stroke='url(#tmStroke)' stroke-width='14'/>");
        out.println("<circle cx='160' cy='158' r='66' fill='#e0f2fe' stroke='#0284c7' stroke-width='8'/>");
        out.println("<path d='M109 178L136 145L156 170L181 136L211 178' stroke='#0369a1' stroke-width='10' stroke-linecap='round' stroke-linejoin='round' fill='none'/>");
        out.println("<circle cx='198' cy='126' r='12' fill='#0ea5e9'/>");
        out.println("<path d='M100 206C118 194 137 188 160 188C183 188 202 194 220 206' stroke='#0284c7' stroke-width='8' stroke-linecap='round'/>");
        out.println("<circle cx='160' cy='158' r='8' fill='#0369a1'/>");
        out.println("</svg>");
        out.println("<div class='tm-hero-wordmark'>Tripmate</div><p class='tm-hero-tagline'>Find good places. Plan better trips.</p>");
        out.println("</div></div></div>");
        out.println("</div></section>");

        out.println("<h4 class='fw-bold mb-3'>Popular Destinations</h4><div class='row g-3 mb-4'>");
        for (Destination d : destinations) {
            out.println("<div class='col-md-4'><div class='tm-card h-100'>");
            out.println("<img src='" + destinationImage(d, cp) + "' class='w-100' style='height:180px;object-fit:cover;' alt='dest'>");
            out.println("<div class='p-3'><h5 class='mb-1'>" + HtmlUtil.esc(d.getName()) + "</h5>");
            out.println("<div class='text-muted small mb-2'>" + HtmlUtil.esc(d.getCountry()) + " | " + HtmlUtil.esc(d.getClimate()) + "</div>");
            out.println("<span class='tm-pill me-2'>Best: " + HtmlUtil.esc(d.getBestSeason()) + "</span>");
            out.println("<a class='btn btn-sm tm-btn mt-3 w-100' href='" + cp + "/packages?dest=" + d.getDestId() + "'>View Packages</a></div></div></div>");
        }
        out.println("</div>");

        out.println("<h4 class='fw-bold mb-3'>Featured Packages & Offers</h4><div class='row g-3'>");
        for (PackageModel p : featured) {
            out.println("<div class='col-md-4'><div class='tm-card h-100 p-3'>");
            out.println("<img src='" + packageImage(p, cp) + "' class='w-100 rounded-3 mb-3' style='height:170px;object-fit:cover;' alt='package'>");
            out.println("<div class='d-flex justify-content-between'><h5 class='mb-1'>" + HtmlUtil.esc(p.getName()) + "</h5><span class='tm-pill'>" + HtmlUtil.esc(p.getType()) + "</span></div>");
            out.println("<div class='text-muted small mb-2'>" + HtmlUtil.esc(p.getDestinationName()) + " | " + p.getDurationDays() + " days</div>");
            out.println("<p class='small mb-1'>" + HtmlUtil.esc(p.getHighlights()) + "</p>");
            out.println("<p class='small text-success mb-2'><b>Offer:</b> " + offerText(p) + "</p>");
            out.println("<h5 class='text-info'>INR " + p.getBasePrice() + "</h5>");
            out.println("<div class='d-grid gap-2'><a class='btn btn-outline-info btn-sm' href='" + cp + "/customize?pkg=" + p.getPkgId() + "'>Customize</a>");
            out.println("<a class='btn tm-btn btn-sm' href='" + cp + "/booking?pkg=" + p.getPkgId() + "'>Book</a></div>");
            out.println("</div></div>");
        }
        out.println("</div>");

        HtmlUtil.pageEnd(out);
    }

    private String packageImage(PackageModel p, String cp) {
        String d = p.getDestinationName() == null ? "" : p.getDestinationName().toLowerCase();
        if (d.contains("goa")) return "https://images.unsplash.com/photo-1518509562904-e7ef99cdcc86?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("manali")) return "https://images.unsplash.com/photo-1626621341517-bbf3d9990a23?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("kerala")) return "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("dubai")) return "https://images.unsplash.com/photo-1512453979798-5ea266f8880c?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("bali")) return "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("paris")) return "https://images.unsplash.com/photo-1431274172761-fca41d930114?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("rajasthan")) return "https://images.unsplash.com/photo-1477587458883-47145ed94245?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("singapore")) return "https://images.unsplash.com/photo-1525625293386-3f8f99389edd?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("italy")) return "https://images.unsplash.com/photo-1523906834658-6e24ef2386f9?auto=format&fit=crop&w=1200&q=80";
        if (d.contains("tokyo")) return "https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?auto=format&fit=crop&w=1200&q=80";
        return "https://picsum.photos/seed/pkg" + p.getPkgId() + "/800/500";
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

    private String offerText(PackageModel p) {
        String txt = p.getDescription() == null ? "" : p.getDescription().toLowerCase();
        if (txt.contains("offer")) return p.getDescription();
        if ("GROUP".equalsIgnoreCase(p.getType())) return "Group Special 20% OFF";
        if ("COUPLE".equalsIgnoreCase(p.getType())) return "Couple Delight 15% OFF";
        return "Early Bird 10% OFF";
    }
}
