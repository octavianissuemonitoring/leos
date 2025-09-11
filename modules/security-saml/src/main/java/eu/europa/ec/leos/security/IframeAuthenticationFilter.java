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
        boolean isIframe = "iframe".equals(secFetchDest);
        
        if (isIframe && !isAuthenticated(httpRequest)) {
            // Redirect parent window to login
            httpResponse.setContentType("text/html");
            httpResponse.getWriter().write(
                "<script>if(window.parent !== window) { window.parent.location.href = 'https://ecas.ec.europa.eu/cas/login?service=" + 
                httpRequest.getRequestURL() + "'; }</script>"
            );
            return;
        }
        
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