package com.email.generator;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "https://mail.google.com")
@RequestMapping("/api/email")
@AllArgsConstructor
public class EmailGeneratorController {
    private EmailGeneratorService emailGeneratorService;

    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest) {
        String reply=emailGeneratorService.generateEmailReply(emailRequest);
        return ResponseEntity.ok(reply);
    }


}
