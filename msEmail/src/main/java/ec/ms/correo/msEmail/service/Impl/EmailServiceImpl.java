package ec.ms.correo.msEmail.service.Impl;

import ec.ms.correo.msEmail.service.IEmailService;
import ec.ms.correo.msEmail.service.model.EmailDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.boot.autoconfigure.jms.JmsProperties;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailServiceImpl implements IEmailService {
    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    public EmailServiceImpl (JavaMailSender javaMailSender,TemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
    }
    @Override
    public void sendMail (EmailDTO emailDTO) throws MessagingException {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(emailDTO.getDestinatario());
            helper.setSubject(emailDTO.getAsunto());
            Context context = new Context();
            context.setVariable("mensaje", emailDTO.getMensaje());
            String contenHTLM = templateEngine.process("plantilla", context);
            helper.setText(contenHTLM, true);
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Error envio mail"+e.getMessage(),e);
        }
    }


}
