package dev.bugflow.config;
import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import dev.bugflow.model.AppUser;
import dev.bugflow.model.Issue;
import dev.bugflow.model.Sprint;
import dev.bugflow.repo.IssueRepository;
import dev.bugflow.repo.SprintRepository;
import dev.bugflow.repo.UserRepository;
@Configuration
public class SeedData {
 @Bean CommandLineRunner seed(UserRepository users,IssueRepository issues,SprintRepository sprints){
  return args->{
   var enc=new BCryptPasswordEncoder();
   Object[][] demo={{"BugFlow Admin","admin@bugflow.dev","ADMIN"},{"Project Manager","manager@bugflow.dev","PROJECT_MANAGER"},{"Developer","developer@bugflow.dev","DEVELOPER"},{"QA Tester","tester@bugflow.dev","TESTER"}};
   for(Object[] d:demo) if(users.findByEmail((String)d[1]).isEmpty()) users.save(new AppUser((String)d[0],(String)d[1],enc.encode("BugFlow@123"),(String)d[2]));

   seedIssue(issues,"Login page validation error","Invalid email format is accepted by the login form.","HIGH","HIGH","OPEN","tester@bugflow.dev","developer@bugflow.dev","Sprint 1",-12,false);
   seedIssue(issues,"Dashboard loading delay","Dashboard takes longer than expected to load issue metrics.","MEDIUM","MEDIUM","IN_PROGRESS","manager@bugflow.dev","developer@bugflow.dev","Sprint 1",-9,false);
   seedIssue(issues,"Payment confirmation not received","Successful payments do not always trigger a confirmation notification.","CRITICAL","CRITICAL","OPEN","tester@bugflow.dev","developer@bugflow.dev","Sprint 1",-7,false);
   seedIssue(issues,"Search results return duplicates","The issue search endpoint can return the same issue more than once.","MEDIUM","MEDIUM","IN_PROGRESS","manager@bugflow.dev","developer@bugflow.dev","Sprint 1",-5,false);
   seedIssue(issues,"Mobile navigation overlaps content","The sidebar and top navigation overlap on narrow screens.","LOW","MEDIUM","OPEN","tester@bugflow.dev","developer@bugflow.dev","Sprint 2",-3,false);
   seedIssue(issues,"Sprint report export fails","Exporting a sprint report returns an empty CSV file.","HIGH","HIGH","RESOLVED","manager@bugflow.dev","developer@bugflow.dev","Sprint 1",-20,true);
   seedIssue(issues,"Attachment upload rejects valid files","PDF and PNG attachments fail validation in some browsers.","HIGH","HIGH","RESOLVED","tester@bugflow.dev","developer@bugflow.dev","Sprint 2",-15,true);
   seedIssue(issues,"Closed issues remain in active count","Resolving an issue does not update the active issue summary immediately.","MEDIUM","MEDIUM","CLOSED","manager@bugflow.dev","developer@bugflow.dev","Sprint 1",-30,true);

   if(sprints.count()==0){Sprint s=new Sprint();s.name="Sprint 1";s.status="ACTIVE";sprints.save(s);Sprint s2=new Sprint();s2.name="Sprint 2";s2.status="PLANNING";sprints.save(s2);}
  };
 }
 private void seedIssue(IssueRepository issues,String title,String description,String priority,String severity,String status,String reporter,String assignee,String sprint,int daysAgo,boolean resolved){
  boolean exists=issues.findAll().stream().anyMatch(i->title.equalsIgnoreCase(i.title));
  if(exists)return;
  Issue issue=new Issue();issue.title=title;issue.description=description;issue.priority=priority;issue.severity=severity;issue.status=status;issue.reporterEmail=reporter;issue.assigneeEmail=assignee;issue.sprintName=sprint;
  issue.createdAt=LocalDateTime.now().minusDays(Math.abs(daysAgo));issue.updatedAt=issue.createdAt;if(resolved){issue.resolvedAt=issue.createdAt.plusDays(2);if(issue.resolvedAt.isAfter(LocalDateTime.now()))issue.resolvedAt=LocalDateTime.now();}
  issues.save(issue);
 }
}
