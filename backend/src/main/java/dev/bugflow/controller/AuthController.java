package dev.bugflow.controller;
import dev.bugflow.repo.UserRepository;import dev.bugflow.security.JwtService;
import org.springframework.http.*;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;private final JwtService jwt;private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
 public AuthController(UserRepository u,JwtService j){users=u;jwt=j;}
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Map<String,String> body){
  var u=users.findByEmail(body.getOrDefault("email","").trim().toLowerCase());
  if(u.isEmpty()||!encoder.matches(body.getOrDefault("password",""),u.get().passwordHash))return ResponseEntity.status(401).body(Map.of("message","Invalid email or password"));
  var user=u.get();return ResponseEntity.ok(Map.of("token",jwt.create(user.email,user.role),"user",Map.of("id",user.id,"name",user.name,"email",user.email,"role",user.role)));
 }
 @GetMapping("/me") public ResponseEntity<?> me(jakarta.servlet.http.HttpServletRequest req){String email=(String)req.getAttribute("userEmail");if(email==null)return ResponseEntity.status(401).body(Map.of("message","Unauthorized"));return users.findByEmail(email).<ResponseEntity<?>>map(u->ResponseEntity.ok(Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role))).orElseGet(()->ResponseEntity.status(401).build());}
}
