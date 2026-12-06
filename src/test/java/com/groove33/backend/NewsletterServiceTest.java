package com.groove33.backend;

import com.groove33.backend.entity.NewsletterSubscriber;
import com.groove33.backend.newsletter.ResendMailer;
import com.groove33.backend.repository.NewsletterSubscriberRepository;
import com.groove33.backend.service.NewsletterService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NewsletterServiceTest {

    private final NewsletterSubscriberRepository repository = mock(NewsletterSubscriberRepository.class);
    private final ResendMailer mailer = mock(ResendMailer.class);
    private final NewsletterService service = new NewsletterService(repository, mailer);

    @Test
    void sendsWelcomeAndSyncsContactForNewSubscriber() {
        when(repository.findByEmailIgnoreCase("nuevo@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(NewsletterSubscriber.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mailer.configured()).thenReturn(true);
        when(mailer.sendWelcome("nuevo@example.com")).thenReturn(true);

        boolean sent = service.subscribe("Nuevo@Example.com");

        assertThat(sent).isTrue();
        verify(mailer).upsertContact("nuevo@example.com");
        verify(mailer).sendWelcome("nuevo@example.com");
        verify(repository, org.mockito.Mockito.times(2)).save(any(NewsletterSubscriber.class));
    }

    @Test
    void doesNotResendWelcomeToActiveSubscriber() {
        NewsletterSubscriber existing = NewsletterSubscriber.builder()
                .email("activo@example.com")
                .welcomeSentAt(Instant.now())
                .build();
        when(repository.findByEmailIgnoreCase("activo@example.com")).thenReturn(Optional.of(existing));
        when(repository.save(any(NewsletterSubscriber.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mailer.configured()).thenReturn(true);

        boolean sent = service.subscribe("activo@example.com");

        assertThat(sent).isFalse();
        verify(mailer).upsertContact("activo@example.com");
        verify(mailer, never()).sendWelcome("activo@example.com");
    }

    @Test
    void savesSubscriptionWhenResendIsNotConfigured() {
        when(repository.findByEmailIgnoreCase("sinresend@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(NewsletterSubscriber.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mailer.configured()).thenReturn(false);

        boolean sent = service.subscribe("sinresend@example.com");

        assertThat(sent).isFalse();
        verify(repository).save(any(NewsletterSubscriber.class));
        verify(mailer, never()).upsertContact(any());
        verify(mailer, never()).sendWelcome(any());
    }

    @Test
    void unsubscribesContactInResend() {
        NewsletterSubscriber existing = NewsletterSubscriber.builder()
                .email("baja@example.com")
                .build();
        when(repository.findByEmailIgnoreCase("baja@example.com")).thenReturn(Optional.of(existing));
        when(repository.save(any(NewsletterSubscriber.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.unsubscribe("baja@example.com");

        assertThat(existing.getUnsubscribedAt()).isNotNull();
        verify(mailer).unsubscribe("baja@example.com");
    }
}
