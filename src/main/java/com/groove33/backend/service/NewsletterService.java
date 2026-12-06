package com.groove33.backend.service;

import com.groove33.backend.entity.NewsletterSubscriber;
import com.groove33.backend.newsletter.ResendMailer;
import com.groove33.backend.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NewsletterService {

    private final NewsletterSubscriberRepository repository;
    private final ResendMailer resendMailer;

    @Transactional
    public boolean subscribe(String email) {
        String normalized = email.trim().toLowerCase();
        NewsletterSubscriber subscriber = repository.findByEmailIgnoreCase(normalized)
                .orElseGet(() -> NewsletterSubscriber.builder().email(normalized).build());
        boolean isNew = subscriber.getId() == null;
        boolean wasUnsubscribed = subscriber.getUnsubscribedAt() != null;

        subscriber.setUnsubscribedAt(null);
        repository.save(subscriber);

        if (!resendMailer.configured()) return false;

        resendMailer.upsertContact(normalized);

        boolean shouldWelcome = (isNew || wasUnsubscribed)
                && subscriber.getWelcomeSentAt() == null;
        if (!shouldWelcome) return false;

        boolean sent = resendMailer.sendWelcome(normalized);
        if (sent) {
            subscriber.setWelcomeSentAt(Instant.now());
            repository.save(subscriber);
        }
        return sent;
    }

    @Transactional
    public void unsubscribe(String email) {
        String normalized = email.trim().toLowerCase();
        repository.findByEmailIgnoreCase(normalized).ifPresent(subscriber -> {
            subscriber.setUnsubscribedAt(Instant.now());
            repository.save(subscriber);
            resendMailer.unsubscribe(normalized);
        });
    }
}
