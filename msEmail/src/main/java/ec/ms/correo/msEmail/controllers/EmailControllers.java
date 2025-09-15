package ec.ms.correo.msEmail.controllers;

import ec.ms.correo.msEmail.service.IEmailService;
import ec.ms.correo.msEmail.service.model.EmailDTO;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173", originPatterns = "http://localhost:5174")
@RestController
@RequestMapping
public class EmailControllers {

    @Autowired
    IEmailService iEmailService;

    @PostMapping("/send-email")
    public ResponseEntity<Map<String, String>> sendEmail(@RequestBody EmailDTO email) {
        Map<String, String> response = new HashMap<>();
        try {
            iEmailService.sendMail(email);
            response.put("status", "success");
            response.put("message", "Correo enviado con éxito");
            return ResponseEntity.ok(response);
        } catch (MessagingException e) {
            response.put("status", "error");
            response.put("message", "No se pudo enviar el correo: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error inesperado: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
