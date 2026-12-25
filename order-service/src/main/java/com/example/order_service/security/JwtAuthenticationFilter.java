package com.example.order_service.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;


import java.io.IOException;



@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {



    @Autowired
    private JwtUtil jwtUtil;



    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {



        String path = request.getRequestURI();



        // Allow Swagger/OpenAPI without JWT
        if (path.contains("/v3/api-docs")
                || path.contains("/swagger-ui")
                || path.contains("swagger-ui.html")) {


            filterChain.doFilter(request, response);
            return;

        }



        String authHeader =
                request.getHeader("Authorization");



        if(authHeader != null &&
                authHeader.startsWith("Bearer ")) {


            String token =
                    authHeader.substring(7);



            if(jwtUtil.validateToken(token)) {


                String username =
                        jwtUtil.extractUsername(token);



                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                null
                        );


                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);


            }
            else {


                response.setStatus(
                        HttpServletResponse.SC_UNAUTHORIZED
                );

                return;

            }
        }



        filterChain.doFilter(request, response);
    }
}