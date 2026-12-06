package com.groove33.backend.newsletter;

import com.groove33.backend.config.AppProperties;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.contacts.model.CreateContactOptions;
import com.resend.services.contacts.model.UpdateContactOptions;
import com.resend.services.emails.model.CreateEmailOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResendMailer {

    private final AppProperties properties;

    public boolean configured() {
        String apiKey = properties.getResend().getApiKey();
        return apiKey != null && !apiKey.isBlank();
    }

    public boolean upsertContact(String email) {
        if (!configured()) return false;

        CreateContactOptions contact = CreateContactOptions.builder()
                .email(email)
                .unsubscribed(false)
                .build();

        try {
            client().contacts().create(contact);
            return true;
        } catch (ResendException | RuntimeException exception) {
            log.warn("No se pudo sincronizar el contacto {} con Resend", email, exception);
            return false;
        }
    }

    public boolean sendWelcome(String email) {
        if (!configured()) return false;

        CreateEmailOptions emailOptions = CreateEmailOptions.builder()
                .from(properties.getResend().getFrom())
                .to(email)
                .subject("Bienvenido a Groove33")
                .html("""
                        <div style="background:#EFEAE0;color:#111;font-family:Arial,sans-serif;padding:32px">
                          <h1 style="font-size:42px;line-height:1;margin:0 0 16px">GROOVE33</h1>
                          <p style="font-size:18px;line-height:1.5;margin:0 0 12px">
                            Gracias por suscribirte al newsletter.
                          </p>
                          <p style="font-size:16px;line-height:1.6;margin:0 0 24px">
                            Vas a recibir nuevos ingresos, artículos y novedades de la bodega.
                          </p>
                          <a href="%s/catalogo"
                             style="display:inline-block;background:#FF4A1C;color:#111;border:1px solid #111;
                                    padding:12px 18px;font-weight:bold;text-decoration:none">
                            Explorar catálogo →
                          </a>
                          <p style="font-size:12px;color:#55524B;margin-top:32px">
                            Groove33 · Tienda online · Despacho a todo Chile
                          </p>
                        </div>
                        """.formatted(properties.getFrontendUrl()))
                .build();

        try {
            client().emails().send(emailOptions);
            return true;
        } catch (ResendException | RuntimeException exception) {
            log.warn("No se pudo enviar el correo de bienvenida a {}", email, exception);
            return false;
        }
    }

    public boolean unsubscribe(String email) {
        if (!configured()) return false;

        UpdateContactOptions options = UpdateContactOptions.builder()
                .email(email)
                .unsubscribed(true)
                .build();

        try {
            client().contacts().update(options);
            return true;
        } catch (ResendException | RuntimeException exception) {
            log.warn("No se pudo desuscribir {} en Resend", email, exception);
            return false;
        }
    }

    private Resend client() {
        return new Resend(properties.getResend().getApiKey());
    }
}
