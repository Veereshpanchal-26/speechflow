package com.speechflow.controller;
import com.speechflow.model.Transcription;
import com.speechflow.repository.TranscriptionRepository;
import com.speechflow.service.WhisperClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
@RestController
@RequestMapping("/api/transcriptions")
@CrossOrigin
public class TranscriptionController {
  private final TranscriptionRepository repository; private final WhisperClient whisper;
  public TranscriptionController(TranscriptionRepository repository,WhisperClient whisper){this.repository=repository;this.whisper=whisper;}
  @GetMapping public List<Transcription> all(){return repository.findAllByOrderByCreatedAtDesc();}
  @PostMapping public Transcription create(@RequestBody Map<String,String> data){
    Transcription t=new Transcription(); t.setText(data.getOrDefault("text","").trim()); t.setLanguage(data.getOrDefault("language","Unknown"));
    if(t.getText().isBlank()) throw new IllegalArgumentException("Transcription text cannot be empty");
    return repository.save(t);
  }
  @PostMapping("/transcribe") public Transcription transcribe(@RequestParam("file") MultipartFile file) throws Exception {
    Map result=whisper.transcribe(file); Transcription t=new Transcription();
    t.setText(String.valueOf(result.getOrDefault("text",""))); t.setLanguage(String.valueOf(result.getOrDefault("language","auto")));
    return repository.save(t);
  }
  @PutMapping("/{id}") public ResponseEntity<Transcription> update(@PathVariable Long id,@RequestBody Map<String,String> data){
    return repository.findById(id).map(t->{t.setText(data.getOrDefault("text",t.getText()));t.setLanguage(data.getOrDefault("language",t.getLanguage()));return ResponseEntity.ok(repository.save(t));}).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){
    if(!repository.existsById(id)) return ResponseEntity.notFound().build(); repository.deleteById(id); return ResponseEntity.noContent().build();
  }
}
