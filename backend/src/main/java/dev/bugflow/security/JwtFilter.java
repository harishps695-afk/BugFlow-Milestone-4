package dev.bugflow.security;
import jakarta.servlet.*;import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
@Component
public class JwtFilter extends OncePerRequestFilter {
 private final JwtService jwt;
 public JwtFilter(JwtService jwt){this.jwt=jwt;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  String h=req.getHeader("Authorization");
  if(h!=null && h.startsWith("Bearer ")){
   try{req.setAttribute("userEmail",jwt.subject(h.substring(7)));req.setAttribute("userRole",jwt.role(h.substring(7)));}catch(Exception ignored){}
  }
  chain.doFilter(req,res);
 }
}
