package com.speechflow.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
@Service
public class WhisperClient {
  @Value("${whisper.service-url:http://localhost:8001/transcribe}") private String whisperUrl;
  public Map transcribe(MultipartFile audio) throws Exception {
    ByteArrayResource resource = new ByteArrayResource(audio.getBytes()) {
      @Override public String getFilename(){ return audio.getOriginalFilename()==null?"recording.webm":audio.getOriginalFilename(); }
    };
    HttpHeaders partHeaders = new HttpHeaders(); partHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM);
    HttpEntity<ByteArrayResource> part = new HttpEntity<>(resource,partHeaders);
    MultiValueMap<String,Object> body = new LinkedMultiValueMap<>(); body.add("file",part);
    HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    return new RestTemplate().postForObject(whisperUrl,new HttpEntity<>(body,headers),Map.class);
  }
}
