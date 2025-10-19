package com.jne.system.repository;

import com.jne.system.entity.Ticket;
import com.jne.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findBySenderId(Long senderId);
    List<Ticket> findByReceiverId(Long receiverId);
    List<Ticket> findByCreatedBy(String createdBy);
    List<Ticket> findBySender(User sender);
    List<Ticket> findByReceiver(User receiver);

    @Query("SELECT t FROM Ticket t WHERE t.inputTime BETWEEN :startDate AND :endDate")
    List<Ticket> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT t FROM Ticket t WHERE t.sender.username LIKE %:senderName%")
    List<Ticket> findBySenderName(@Param("senderName") String senderName);
    List<Ticket> findByItemNameContainingIgnoreCase(String itemName);
    List<Ticket> findByVerified(boolean verified);

    

}
