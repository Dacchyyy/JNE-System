package com.jne.system.controller;

import com.jne.system.entity.Ticket;
import com.jne.system.entity.User;
import com.jne.system.repository.UserRepository;
import com.jne.system.service.TicketService;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Controller
public class PageController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    public PageController(TicketService ticketService, UserRepository userRepository) {
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/home")
    public String home(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        model.addAttribute("currentUser", currentUser);
        return "home";
    }

    @GetMapping("/sender/home")
    public String senderHome(Model model) {
        model.addAttribute("message", "Welcome Sender!");
        return "home_sender";
    }
    @GetMapping("/receiver/home")
    public String receiverHome(Model model) {
        model.addAttribute("message", "Welcome Receiver!");
        return "home_receiver";
    }

    @GetMapping("/ticket/input")
    public String inputTicketForm(Model model) {
        model.addAttribute("ticket", new Ticket());
        model.addAttribute("receivers", userRepository.findAll()
                .stream().filter(u -> u.getRole().name().equals("RECEIVER")).toList());
        return "ticket_input";
    }

    @PostMapping("/ticket/input")
    public String inputTicketSubmit(@ModelAttribute Ticket ticket,
                                    @RequestParam("receiverId") Long receiverId,
                                    @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        var sender = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        ticket.setSender(sender);

        var receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));
        ticket.setReceiver(receiver);

        ticket.setCreatedBy(username);

        ticketService.saveTicketWithFile(ticket, file);
        return "redirect:/ticket/list";
    }

    @GetMapping("/ticket/list")
    public String listTickets(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");
        boolean isSender = currentUser.getRole().name().equals("SENDER");
        boolean isReceiver = currentUser.getRole().name().equals("RECEIVER");

        if (isAdmin) {
            model.addAttribute("tickets", ticketService.getAllTickets());
        } else if (isSender) {
            model.addAttribute("tickets", ticketService.getTicketsBySender(currentUser));
        } else if (isReceiver) {
            model.addAttribute("tickets", ticketService.getTicketsByReceiver(currentUser));
        }

        model.addAttribute("currentUser", currentUser);
        return "ticket_list";
    }

    @PostMapping("/ticket/verify/{id}")
    public String verifyTicket(@PathVariable Long id) {
        ticketService.verifyTicket(id);
        return "redirect:/ticket/list";
    }
}
