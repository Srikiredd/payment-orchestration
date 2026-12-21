package com.swaroop.payflow.api;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class ApiKeyFilter extends OncePerRequestFilter {
 @Value("${app.api-key}") String apiKey;
 @Override protected boolean shouldNotFilter(HttpServletRequest r){return r.getRequestURI().startsWith("/swagger-ui")||r.getRequestURI().startsWith("/v3/api-docs")||r.getRequestURI().equals("/actuator/health");}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  if(!apiKey.equals(req.getHeader("X-API-Key"))){res.setStatus(401);res.setContentType("application/json");res.getWriter().write("{\"error\":{\"code\":\"UNAUTHORIZED\",\"message\":\"Valid X-API-Key required\"}}");return;} chain.doFilter(req,res);
 }
}
