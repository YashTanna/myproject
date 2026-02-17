package com.Backend.Management.App.controller;

//import com.Backend.Management.App.service.EmailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public")
public class EmailTestController {

//    private final EmailService emailService;

//    public EmailTestController(EmailService emailService) {
//        this.emailService = emailService;
//    }

    @GetMapping("/send")
    public String sendEmail() {
        String to = "yashtanna0505@gmail.com";
        String subject = "TestEmail";
        String content = "Hello World!";
//        emailService.sendEmail(to, subject, content);
        return "Email Sent";
    }

}
