package com.speechflow.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Transcription {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false, columnDefinition="TEXT") private String text;
  private String language;
  private LocalDateTime createdAt;
  @PrePersist void onCreate(){ createdAt=LocalDateTime.now(); }
  public Long getId(){return id;} public String getText(){return text;}
  public void setText(String text){this.text=text;} public String getLanguage(){return language;}
  public void setLanguage(String language){this.language=language;}
  public LocalDateTime getCreatedAt(){return createdAt;}
}
