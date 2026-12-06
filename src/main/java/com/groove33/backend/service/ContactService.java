package com.groove33.backend.service;

import com.groove33.backend.common.PageResponse;
import com.groove33.backend.dto.request.ContactRequest;
import com.groove33.backend.dto.response.ContactMessageResponse;
import com.groove33.backend.entity.ContactMessage;
import com.groove33.backend.entity.ContactStatus;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.repository.ContactMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMessageRepository repository;

    @Transactional
    public void submit(ContactRequest request) {
        repository.save(ContactMessage.builder()
                .name(request.name().trim())
                .email(request.email().trim().toLowerCase())
                .subject(request.subject().trim())
                .message(request.message().trim())
                .status(ContactStatus.NEW)
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<ContactMessageResponse> list(int page, int size) {
        Page<ContactMessage> result = repository.findAllByOrderByCreatedAtDesc(
                PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 50)));
        return PageResponse.from(result, this::map);
    }

    @Transactional
    public void markRead(Long id) {
        ContactMessage message = repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Mensaje no encontrado."));
        message.setStatus(ContactStatus.READ);
        message.setHandledAt(Instant.now());
        repository.save(message);
    }

    private ContactMessageResponse map(ContactMessage message) {
        return new ContactMessageResponse(message.getId(), message.getName(), message.getEmail(),
                message.getSubject(), message.getMessage(), message.getStatus(),
                message.getCreatedAt(), message.getHandledAt());
    }
}
