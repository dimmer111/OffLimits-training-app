package hu.offlimits.service;

import hu.offlimits.dto.request.ContactRequest;
import hu.offlimits.dto.response.ContactMessageResponse;
import hu.offlimits.exception.BadRequestException;
import hu.offlimits.repository.ContactMessageRepository;
import hu.offlimits.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactService {
    private final ContactMessageRepository messages;

    public ContactService(ContactMessageRepository messages) {
        this.messages = messages;
    }

    public void send(CurrentUser cu, ContactRequest r) {
        String name = Text.clean(r.name(), 100), email = Text.clean(r.email(), 255);
        String subject = Text.clean(r.subject(), 150), text = Text.clean(r.text(), 5000);
        if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || text.isEmpty())
            throw new BadRequestException("Please fill in every field.");
        messages.create(cu.admin() ? null : cu.id(), name, email, subject, text);
    }

    public List<ContactMessageResponse> list() {
        return messages.findAll().stream()
                .map(m -> new ContactMessageResponse(String.valueOf(m.id()), m.name(), m.email(), m.subject(), m.text(),
                        m.read(), m.createdAt() == null ? null : m.createdAt().toString()))
                .toList();
    }

    public void setRead(long id, Boolean read) {
        messages.setRead(id, Boolean.TRUE.equals(read));
    }

    public void delete(long id) {
        messages.delete(id);
    }
}
