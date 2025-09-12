package ec.ms.correo.msEmail.service;

import ec.ms.correo.msEmail.service.model.EmailDTO;
import jakarta.mail.MessagingException;

public interface IEmailService {
    public void sendMail (EmailDTO emailDTO) throws MessagingException;
}
