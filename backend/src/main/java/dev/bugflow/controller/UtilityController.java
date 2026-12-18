package dev.bugflow.controller;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
@RestController @RequestMapping("/api")
public class UtilityController {
 @Value("${app.ml.url}") String mlUrl;
 @GetMapping("/health") public Map<String,Object> health(){return Map.of("status","UP","service","bugflow-api");}
 @PostMapping("/predictions/severity") public ResponseEntity<?> predict(@RequestBody Map<String,String>b){
  try{Object result=RestClient.create().post().uri(mlUrl+"/predict").body(Map.of("title",b.getOrDefault("title",""),"description",b.getOrDefault("description",""))).retrieve().body(Object.class);return ResponseEntity.ok(result);}
  catch(Exception e){return ResponseEntity.status(503).body(Map.of("message","ML service unavailable","fallbackSeverity","MEDIUM","detail",e.getMessage()==null ? e.getClass().getSimpleName() : e.getMessage()));}
 }
}
