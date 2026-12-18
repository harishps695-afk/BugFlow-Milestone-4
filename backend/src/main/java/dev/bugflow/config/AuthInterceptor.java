package dev.bugflow.config;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@Component
public class AuthInterceptor implements HandlerInterceptor {
 @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler)throws Exception{
  String path=req.getRequestURI(), method=req.getMethod();
  if(method.equals("OPTIONS")||path.equals("/api/auth/login")||path.equals("/api/health")||path.startsWith("/h2-console"))return true;
  if(req.getAttribute("userEmail")==null){deny(res,401,"Unauthorized: provide a valid Bearer token");return false;}
  String role=String.valueOf(req.getAttribute("userRole"));
  boolean manager=role.equals("ADMIN")||role.equals("PROJECT_MANAGER");
  if(path.matches("/api/issues/\\\\d+") && method.equals("DELETE") && !manager){deny(res,403,"Only Admin or Project Manager can delete issues");return false;}
  if(path.equals("/api/sprints") && method.equals("POST") && !manager){deny(res,403,"Only Admin or Project Manager can create sprints");return false;}
  return true;
 }
 private void deny(HttpServletResponse res,int status,String message)throws Exception{res.setStatus(status);res.setContentType("application/json");res.getWriter().write("{\\\"message\\\":\\\""+message+"\\\"}");}
}
