package dev.bugflow.controller;
import dev.bugflow.repo.IssueRepository;import dev.bugflow.model.Issue;
import org.springframework.web.bind.annotation.*;import java.time.*;import java.util.*;
@RestController @RequestMapping("/api/reports")
public class ReportController {
 private final IssueRepository repo;public ReportController(IssueRepository r){repo=r;}
 @GetMapping("/summary") public Map<String,Object> summary(){
  List<Issue> all=repo.findAll();long total=all.size(),resolved=all.stream().filter(i->"RESOLVED".equals(i.status)||"CLOSED".equals(i.status)).count();
  double avg=all.stream().filter(i->i.resolvedAt!=null).mapToLong(i->Duration.between(i.createdAt,i.resolvedAt).toHours()).average().orElse(0);
  Map<String,Long> status=new LinkedHashMap<>();for(String s:List.of("OPEN","IN_PROGRESS","RESOLVED","CLOSED"))status.put(s,all.stream().filter(i->s.equals(i.status)).count());
  return Map.of("totalIssues",total,"openIssues",status.get("OPEN"),"inProgressIssues",status.get("IN_PROGRESS"),"resolvedIssues",resolved,"bugFixRate",total==0?0:Math.round(resolved*1000.0/total)/10.0,"averageResolutionHours",Math.round(avg*10.0)/10.0,"statusBreakdown",status);
 }
 @GetMapping("/monthly") public List<Map<String,Object>> monthly(){
  List<Issue> all=repo.findAll();List<Map<String,Object>> out=new ArrayList<>();YearMonth now=YearMonth.now();
  for(int n=5;n>=0;n--){YearMonth m=now.minusMonths(n);long created=all.stream().filter(i->i.createdAt!=null&&YearMonth.from(i.createdAt).equals(m)).count();long fixed=all.stream().filter(i->i.resolvedAt!=null&&YearMonth.from(i.resolvedAt).equals(m)).count();out.add(Map.of("month",m.toString(),"created",created,"resolved",fixed));}return out;
 }
}
