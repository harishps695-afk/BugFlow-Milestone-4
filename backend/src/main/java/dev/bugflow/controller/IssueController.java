package dev.bugflow.controller;
import dev.bugflow.model.*;import dev.bugflow.repo.*;
import jakarta.servlet.http.HttpServletRequest;import jakarta.validation.Valid;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;import java.util.*;
@RestController @RequestMapping("/api/issues")
public class IssueController {
 private final IssueRepository issues;private final CommentRepository comments;
 public IssueController(IssueRepository i,CommentRepository c){issues=i;comments=c;}
 private String email(HttpServletRequest r){return (String)r.getAttribute("userEmail");}
 private String role(HttpServletRequest r){return "unknown";}
 @GetMapping public List<Issue> all(){return issues.findAllByOrderByCreatedAtDesc();}
 @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,String> b,HttpServletRequest r){
  String title=b.getOrDefault("title","").trim(), desc=b.getOrDefault("description","").trim();
  if(title.isBlank()||title.length()>180||desc.isBlank())return ResponseEntity.badRequest().body(Map.of("message","Title and description are required (title max 180 characters)."));
  Issue i=new Issue();i.title=title;i.description=desc;i.priority=clean(b.get("priority"),"MEDIUM");i.severity=clean(b.get("severity"),"MEDIUM");i.reporterEmail=email(r);i.assigneeEmail=b.get("assigneeEmail");i.sprintName=b.get("sprintName");return ResponseEntity.status(201).body(issues.save(i));
 }
 @GetMapping("/{id}") public ResponseEntity<?> get(@PathVariable Long id){return issues.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
 @PatchMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody Map<String,String>b){
  var found=issues.findById(id);if(found.isEmpty())return ResponseEntity.notFound().build();Issue i=found.get();
  if(b.containsKey("title")){if(b.get("title").isBlank()||b.get("title").length()>180)return ResponseEntity.badRequest().body(Map.of("message","Invalid title"));i.title=b.get("title").trim();}
  if(b.containsKey("description"))i.description=b.get("description").trim();
  if(b.containsKey("priority"))i.priority=clean(b.get("priority"),i.priority);
  if(b.containsKey("severity"))i.severity=clean(b.get("severity"),i.severity);
  if(b.containsKey("assigneeEmail"))i.assigneeEmail=b.get("assigneeEmail");
  if(b.containsKey("sprintName"))i.sprintName=b.get("sprintName");
  if(b.containsKey("status")){String s=clean(b.get("status"),i.status);if(!Set.of("OPEN","IN_PROGRESS","RESOLVED","CLOSED").contains(s))return ResponseEntity.badRequest().body(Map.of("message","Invalid status"));i.status=s;if(s.equals("RESOLVED")||s.equals("CLOSED")){if(i.resolvedAt==null)i.resolvedAt=LocalDateTime.now();}else i.resolvedAt=null;}
  return ResponseEntity.ok(issues.save(i));
 }
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){if(!issues.existsById(id))return ResponseEntity.notFound().build();issues.deleteById(id);return ResponseEntity.noContent().build();}
 @GetMapping("/{id}/comments") public ResponseEntity<?> listComments(@PathVariable Long id){if(!issues.existsById(id))return ResponseEntity.notFound().build();return ResponseEntity.ok(comments.findByIssueIdOrderByCreatedAtAsc(id));}
 @PostMapping("/{id}/comments") public ResponseEntity<?> addComment(@PathVariable Long id,@RequestBody Map<String,String>b,HttpServletRequest r){
  if(!issues.existsById(id))return ResponseEntity.notFound().build();String msg=b.getOrDefault("message","").trim();if(msg.isBlank()||msg.length()>2000)return ResponseEntity.badRequest().body(Map.of("message","Comment must be 1–2000 characters"));
  IssueComment c=new IssueComment();c.issueId=id;c.message=msg;c.authorEmail=email(r);return ResponseEntity.status(201).body(comments.save(c));
 }
 private String clean(String v,String fallback){if(v==null)return fallback;String s=v.trim().toUpperCase(Locale.ROOT);return s.matches("[A-Z_]{2,20}")?s:fallback;}
}
