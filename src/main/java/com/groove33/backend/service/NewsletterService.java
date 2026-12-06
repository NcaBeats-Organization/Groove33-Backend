package com.groove33.backend.service;

import com.groove33.backend.entity.NewsletterSubscriber;
import com.groove33.backend.repository.NewsletterSubscriberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NewsletterService {

    private final NewsletterSubscriberRepository repository;

    @Transactional
    public void subscribe(String email) {
        String normalized = email.trim().toLowerCase();
        NewsletterSubscriber subscriber = repository.findByEmailIgnoreCase(normalized)
                .orElseGet(() -> NewsletterSubscriber.builder().email(normalized).build());
        subscriber.setActive(true);
        subscriber.setUnsubscribedAt(null);
        repository.save(subscriber);
    }

    @Transactional
    public void unsubscribe(String email) {
        repository.findByEmailIgnoreCase(email.trim().toLowerCase()).ifPresent(subscriber -> {
            subscriber.setActive(false);
            subscriber.setUnsubscribedAt(Instant.now());
            repository.save(subscriber);
        });
    }
}
