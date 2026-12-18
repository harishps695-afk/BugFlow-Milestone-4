package dev.bugflow.controller;
import dev.bugflow.model.IssueAttachment;import dev.bugflow.repo.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;import org.springframework.core.io.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;import java.util.*;
@RestController @RequestMapping("/api/issues/{issueId}/attachments")
public class AttachmentController {
 private final IssueRepository issues;private final AttachmentRepository attachments;
 @Value("${app.upload.dir:./uploads}") private String uploadDir;
 public AttachmentController(IssueRepository i,AttachmentRepository a){issues=i;attachments=a;}
 @GetMapping public ResponseEntity<?> list(@PathVariable Long issueId){if(!issues.existsById(issueId))return ResponseEntity.notFound().build();return ResponseEntity.ok(attachments.findByIssueIdOrderByUploadedAtDesc(issueId));}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<?> upload(@PathVariable Long issueId,@RequestParam("file") MultipartFile file,HttpServletRequest req){
  if(!issues.existsById(issueId))return ResponseEntity.notFound().build();
  if(file.isEmpty()||file.getSize()>5*1024*1024)return ResponseEntity.badRequest().body(Map.of("message","Choose a non-empty file up to 5 MB"));
  String original=Path.of(Objects.requireNonNullElse(file.getOriginalFilename(),"upload.bin")).getFileName().toString();
  String ext="";int dot=original.lastIndexOf('.');if(dot>=0&&dot<original.length()-1)ext=original.substring(dot).replaceAll("[^A-Za-z0-9.]","");
  String stored=UUID.randomUUID()+ext;
  try{
   Path dir=Paths.get(uploadDir).toAbsolutePath().normalize();Files.createDirectories(dir);Path target=dir.resolve(stored).normalize();if(!target.startsWith(dir))return ResponseEntity.badRequest().build();file.transferTo(target);
   IssueAttachment a=new IssueAttachment();a.issueId=issueId;a.originalName=original;a.storedName=stored;a.contentType=Objects.requireNonNullElse(file.getContentType(),"application/octet-stream");a.size=file.getSize();a.uploadedBy=(String)req.getAttribute("userEmail");
   return ResponseEntity.status(201).body(attachments.save(a));
  }catch(Exception e){return ResponseEntity.internalServerError().body(Map.of("message","File could not be stored"));}
 }
 @GetMapping("/{attachmentId}") public ResponseEntity<?> download(@PathVariable Long issueId,@PathVariable Long attachmentId){
  var found=attachments.findById(attachmentId);if(found.isEmpty()||!found.get().issueId.equals(issueId))return ResponseEntity.notFound().build();
  try{Path file=Paths.get(uploadDir).toAbsolutePath().normalize().resolve(found.get().storedName).normalize();if(!file.startsWith(Paths.get(uploadDir).toAbsolutePath().normalize())||!Files.exists(file))return ResponseEntity.notFound().build();
   return ResponseEntity.ok().contentType(MediaType.parseMediaType(found.get().contentType)).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(found.get().originalName).build().toString()).body(new FileSystemResource(file));
  }catch(Exception e){return ResponseEntity.internalServerError().build();}
 }
}
