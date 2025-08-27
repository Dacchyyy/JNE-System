package com.jne.system.repository;

import com.jne.system.entity.Ticket;
import com.jne.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findBySenderId(Long senderId);
    List<Ticket> findByReceiverId(Long receiverId);
    List<Ticket> findByCreatedBy(String createdBy);
    List<Ticket> findBySender(User sender);
    List<Ticket> findByReceiver(User receiver);

}
