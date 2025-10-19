package com.jne.system.service;

import com.jne.system.entity.Ticket;
import com.jne.system.entity.User;
import com.jne.system.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    @Autowired
    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket saveTicket(Ticket ticket) {
        if (ticket.getId() == null) {
            ticket.setInputTime(LocalDateTime.now());
        }
        return ticketRepository.save(ticket);
    }
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Ticket verifyTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId).orElseThrow();
        ticket.setVerified(true);
        ticket.setVerificationTime(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    public void saveTicketWithFile(Ticket ticket, MultipartFile file) throws IOException {
        if (ticket.getId() == null) {
            ticket.setInputTime(LocalDateTime.now());
        }

        if (file != null && !file.isEmpty()) {
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path path = Paths.get(uploadDir + filename);

            Files.createDirectories(path.getParent());
            file.transferTo(path.toFile());

            ticket.setPicturePath("/uploads/" + filename);
        }

        ticketRepository.save(ticket);
    }

    public List<Ticket> getTicketsBySender(User sender) {
        return ticketRepository.findBySender(sender);
    }

    public List<Ticket> getTicketsByReceiver(User receiver) {
        return ticketRepository.findByReceiver(receiver);
    }

    public List<Ticket> getTicketsByUsername(String username) {
        return ticketRepository.findByCreatedBy(username);
    }
    public List<Ticket> filterTickets(
            String senderName,
            String itemName,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Boolean verified
    ) {
        List<Ticket> tickets = ticketRepository.findAll();

        return tickets.stream()

                .filter(ticket -> {
                    if (senderName == null || senderName.isEmpty()) return true;
                    User sender = ticket.getSender();
                    if (sender == null || sender.getUsername() == null) return false;
                    return sender.getUsername().toLowerCase().contains(senderName.toLowerCase());
                })
                .filter(ticket -> {
                    if (itemName == null || itemName.isEmpty()) return true;
                    String name = ticket.getItemName();
                    return name != null && name.toLowerCase().contains(itemName.toLowerCase());
                })
                .filter(ticket -> {
                    if (startDate == null || endDate == null) return true;
                    LocalDateTime inputTime = ticket.getInputTime();
                    return inputTime != null && !inputTime.isBefore(startDate) && !inputTime.isAfter(endDate);
                })
                .filter(ticket -> {
                    if (verified == null) return true;
                    return ticket.isVerified() == verified;
                })
                .collect(Collectors.toList());
    }

    public List<Ticket> getAllTicketsSortedByDateDesc() {
        return ticketRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getInputTime().compareTo(a.getInputTime()))
                .toList();
    }
}
