/*
 * Copyright 2024 European Union
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *     https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 */
package eu.europa.ec.leos.security;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class IframeAuthenticationFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Check if request is from iframe
        String secFetchDest = httpRequest.getHeader("Sec-Fetch-Dest");
        String secFetchMode = httpRequest.getHeader("Sec-Fetch-Mode");
        String referer = httpRequest.getHeader("Referer");
        
        boolean isIframe = "iframe".equals(secFetchDest) || 
                          ("navigate".equals(secFetchMode) && referer != null && !referer.contains(httpRequest.getServerName())) ||
                          (referer != null && !referer.contains(httpRequest.getServerName()));
        
        // Debug logging
        System.out.println("=== IFRAME DETECTION ===");
        System.out.println("Sec-Fetch-Dest: " + secFetchDest);
        System.out.println("Sec-Fetch-Mode: " + secFetchMode);
        System.out.println("Referer: " + referer);
        System.out.println("Server Name: " + httpRequest.getServerName());
        System.out.println("Is Iframe: " + isIframe);
        System.out.println("========================");
        
        // Always show debug info for testing
        httpResponse.setContentType("text/html");
        httpResponse.getWriter().write(
            "<div style='padding:10px;background:#f0f0f0;font-family:Arial;font-size:12px'>" +
            "<strong>FILTER DEBUG:</strong><br>" +
            "Sec-Fetch-Dest: " + secFetchDest + "<br>" +
            "Sec-Fetch-Mode: " + secFetchMode + "<br>" +
            "Referer: " + referer + "<br>" +
            "Server: " + httpRequest.getServerName() + "<br>" +
            "IsIframe: " + isIframe + "<br>" +
            "IsAuth: " + isAuthenticated(httpRequest) + "<br>" +
            "User: " + (httpRequest.getUserPrincipal() != null ? httpRequest.getUserPrincipal().getName() : "null") +
            "</div>"
        );
        
        if (isIframe && !isAuthenticated(httpRequest)) {
            httpResponse.getWriter().write(
                "<div style='padding:20px;text-align:center;font-family:Arial'>" +
                "<h3>Authentication Required</h3>" +
                "<p>Please <a href='https://ecas.ec.europa.eu/cas/login?service=" + 
                httpRequest.getRequestURL() + "' target='_parent'>login</a> to access this application.</p>" +
                "</div>"
            );
            return;
        }
        
        if (isIframe && isAuthenticated(httpRequest)) {
            httpResponse.getWriter().write("<div>AUTHENTICATED IFRAME - Continuing...</div>");
        }
        
        // Not an iframe - proceed normally
        chain.doFilter(request, response);
    }
    
    private boolean isAuthenticated(HttpServletRequest request) {
        return request.getUserPrincipal() != null;
    }
    
    @Override
    public void init(FilterConfig filterConfig) {}
    
    @Override
    public void destroy() {}
}