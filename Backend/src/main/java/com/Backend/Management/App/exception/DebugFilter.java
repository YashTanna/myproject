package com.Backend.Management.App.exception;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class DebugFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        System.out.println("\n========== REQUEST START ==========");
        System.out.println("URI: " + httpRequest.getRequestURI());
        System.out.println("Method: " + httpRequest.getMethod());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            System.out.println("Auth before chain: " + auth.getName());
            System.out.println("Authorities before chain: " + auth.getAuthorities());
        }

        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            System.out.println("EXCEPTION in filter chain: " + e.getClass().getName());
            System.out.println("Message: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }

        System.out.println("Response Status: " + httpResponse.getStatus());
        System.out.println("========== REQUEST END ==========\n");
    }
}