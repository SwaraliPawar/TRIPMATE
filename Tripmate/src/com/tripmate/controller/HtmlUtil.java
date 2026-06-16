package com.tripmate.controller;

import java.io.PrintWriter;

public class HtmlUtil {

    public static String esc(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static void pageStart(PrintWriter out, String title, String contextPath, boolean loggedIn, String userName) {
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<title>" + esc(title) + "</title>");
        out.println("<link href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css' rel='stylesheet'>");
        out.println("<style>");
        out.println(":root{--tm-blue:#0ea5e9;--tm-soft:#e0f2fe;--tm-dark:#0c4a6e;}body{background:#f8fcff;color:#1e293b;}");
        out.println(".tm-nav{background:#fff;border-bottom:1px solid #dbeafe;position:sticky;top:0;z-index:99;}");
        out.println(".tm-logo{font-weight:800;color:var(--tm-blue)!important;letter-spacing:.5px;}");
        out.println(".tm-brand{display:inline-flex;align-items:center;gap:10px;text-decoration:none;}");
        out.println(".tm-brand-mark{width:34px;height:34px;border-radius:10px;background:linear-gradient(145deg,#0ea5e9,#0284c7);box-shadow:0 8px 16px rgba(14,165,233,.24);display:grid;place-items:center;}");
        out.println(".tm-brand-mark svg{width:22px;height:22px;}");
        out.println(".tm-brand-text{font-size:1.55rem;font-weight:800;line-height:1;color:#0ea5e9;letter-spacing:.4px;}");
        out.println(".tm-hero{background:linear-gradient(135deg,#e0f2fe,#ffffff);padding:40px 20px;border-radius:18px;border:1px solid #bae6fd;}");
        out.println(".tm-hero-logo-wrap{display:flex;justify-content:center;}");
        out.println(".tm-hero-logo{width:100%;max-width:510px;min-height:310px;border-radius:22px;border:1px solid #c9e9fb;background:radial-gradient(circle at 20% 20%,#f0f9ff 0,#d7effe 40%,#bae3fb 100%);box-shadow:0 14px 32px rgba(14,165,233,.16);display:flex;flex-direction:column;align-items:center;justify-content:center;padding:24px;text-align:center;}");
        out.println(".tm-hero-logo svg{width:170px;height:170px;}");
        out.println(".tm-hero-wordmark{font-size:2.1rem;font-weight:800;color:#0b4f76;letter-spacing:.4px;margin-top:8px;}");
        out.println(".tm-hero-tagline{font-size:1rem;color:#0d6b9d;font-weight:600;margin-top:4px;margin-bottom:0;}");
        out.println(".tm-card{border:1px solid #dbeafe;border-radius:14px;box-shadow:0 8px 20px rgba(14,165,233,.08);overflow:hidden;background:#fff;}");
        out.println(".tm-pill{background:#e0f2fe;color:#0369a1;padding:4px 10px;border-radius:999px;font-size:12px;font-weight:600;}");
        out.println(".tm-btn{background:var(--tm-blue);color:#fff;border:none;} .tm-btn:hover{background:#0284c7;color:#fff;}");
        out.println(".tm-side{background:#fff;border:1px solid #dbeafe;border-radius:14px;}");
        out.println("@media(max-width:768px){.tm-hero{padding:24px 16px}.tm-hide-mobile{display:none}}");
        out.println("</style></head><body>");
        out.println("<nav class='navbar navbar-expand-lg tm-nav'><div class='container'>");
        out.println("<a class='navbar-brand tm-logo tm-brand' href='" + contextPath + "/home'>");
        out.println("<span class='tm-brand-mark' aria-hidden='true'><svg viewBox='0 0 64 64' fill='none' xmlns='http://www.w3.org/2000/svg'><path d='M32 6C22.1 6 14 14.1 14 24C14 38.2 32 58 32 58S50 38.2 50 24C50 14.1 41.9 6 32 6Z' fill='white'/><circle cx='32' cy='24' r='8' fill='#0284c7'/><path d='M22 38C25.3 34.2 28.8 32.2 32 32.2C35.2 32.2 38.7 34.2 42 38' stroke='#0284c7' stroke-width='3.5' stroke-linecap='round'/></svg></span>");
        out.println("<span class='tm-brand-text'>Tripmate</span></a>");
        out.println("<button class='navbar-toggler' type='button' data-bs-toggle='collapse' data-bs-target='#n'><span class='navbar-toggler-icon'></span></button>");
        out.println("<div class='collapse navbar-collapse' id='n'><ul class='navbar-nav ms-auto align-items-lg-center gap-lg-2'>");
        out.println("<li class='nav-item'><a class='nav-link' href='" + contextPath + "/destinations'>Destinations</a></li>");
        out.println("<li class='nav-item'><a class='nav-link' href='" + contextPath + "/packages'>Packages</a></li>");
        if (loggedIn) {
            out.println("<li class='nav-item'><a class='nav-link' href='" + contextPath + "/dashboard'>Dashboard</a></li>");
            out.println("<li class='nav-item'><span class='nav-link tm-pill'>Hi, " + esc(userName) + "</span></li>");
            out.println("<li class='nav-item'><a class='btn btn-sm tm-btn' href='" + contextPath + "/logout'>Logout</a></li>");
        } else {
            out.println("<li class='nav-item'><a class='nav-link' href='" + contextPath + "/login'>Login</a></li>");
            out.println("<li class='nav-item'><a class='btn btn-sm tm-btn' href='" + contextPath + "/register'>Register</a></li>");
        }
        out.println("</ul></div></div></nav><main class='container py-4'>");
    }

    public static void pageEnd(PrintWriter out) {
        out.println("</main>");
        out.println("<script src='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js'></script>");
        out.println("</body></html>");
    }
}
