package dev.bugflow.controller;
import dev.bugflow.model.Sprint;import dev.bugflow.repo.SprintRepository;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.time.LocalDate;import java.util.*;
@RestController @RequestMapping("/api/sprints")
public class SprintController {
 private final SprintRepository repo;public SprintController(SprintRepository r){repo=r;}
 @GetMapping public List<Sprint> all(){return repo.findAll();}
 @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,String>b){
  String name=b.getOrDefault("name","").trim();if(name.isBlank())return ResponseEntity.badRequest().body(Map.of("message","Sprint name is required"));
  Sprint s=new Sprint();s.name=name;s.status="PLANNED";try{if(b.get("startDate")!=null&&!b.get("startDate").isBlank())s.startDate=LocalDate.parse(b.get("startDate"));if(b.get("endDate")!=null&&!b.get("endDate").isBlank())s.endDate=LocalDate.parse(b.get("endDate"));}catch(Exception e){return ResponseEntity.badRequest().body(Map.of("message","Dates must use YYYY-MM-DD"));}
  if(s.startDate!=null&&s.endDate!=null&&s.endDate.isBefore(s.startDate))return ResponseEntity.badRequest().body(Map.of("message","End date must be on or after start date"));
  return ResponseEntity.status(201).body(repo.save(s));
 }
}
