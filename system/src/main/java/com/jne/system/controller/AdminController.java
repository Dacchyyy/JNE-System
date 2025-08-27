package com.jne.system.controller;

import com.jne.system.entity.Ticket;
import com.jne.system.entity.User;
import com.jne.system.repository.TicketRepository;
import com.jne.system.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }


    @GetMapping("/home") 
    public String adminHome(Model model) { 
        model.addAttribute("users", userRepository.findAll()); 
        model.addAttribute("tickets", ticketRepository.findAll()); 
        return "home_admin"; 
    }


    // User 
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin_users";
    }

    @GetMapping("/users/add")
    public String addUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin_user_form";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user) {
        if (user.getId() != null) {
            User existingUser = userRepository.findById(user.getId()).orElseThrow();
            existingUser.setUsername(user.getUsername());
            existingUser.setRole(user.getRole());

            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            userRepository.save(existingUser);
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userRepository.findById(id).orElseThrow();
        user.setPassword("");
        model.addAttribute("user", user);
        return "admin_user_form";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/users";
    }

    // Ticket 
    @GetMapping("/tickets")
    public String listTickets(Model model) {
        model.addAttribute("tickets", ticketRepository.findAll());
        return "admin_tickets";
    }

    @GetMapping("/tickets/add")
    public String addTicketForm(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "admin_ticket_form";
    }

    @GetMapping("/tickets/edit/{id}")
    public String editTicket(@PathVariable Long id, Model model) {
        Ticket ticket = ticketRepository.findById(id).orElseThrow();
        model.addAttribute("ticket", ticket);
        return "admin_ticket_form";
    }

    @GetMapping("/tickets/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketRepository.deleteById(id);
        return "redirect:/admin/tickets";
    }

    @PostMapping("/tickets/verify/{id}")
    public String verifyTicket(@PathVariable Long id) {
        Ticket ticket = ticketRepository.findById(id).orElseThrow();
        ticket.setVerified(true);
        ticket.setVerificationTime(LocalDateTime.now());
        ticketRepository.save(ticket);

        return "redirect:/admin/tickets";
    }
                            

    @PostMapping("/tickets/save")
    public String saveTicket(@ModelAttribute Ticket ticket,
                         @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {

    Ticket existingTicket = null;

    if (ticket.getId() != null) {
        existingTicket = ticketRepository.findById(ticket.getId()).orElseThrow();

        existingTicket.setConnoteNumber(ticket.getConnoteNumber());
        existingTicket.setItemName(ticket.getItemName());
        existingTicket.setQuantity(ticket.getQuantity());
        existingTicket.setWeight(ticket.getWeight());
        existingTicket.setVerified(ticket.isVerified());
        existingTicket.setSender(ticket.getSender());
        existingTicket.setReceiver(ticket.getReceiver());
    } else {
        existingTicket = ticket;
    }

    if (file != null && !file.isEmpty()) {
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) uploadFolder.mkdirs();

        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        File destination = new File(uploadDir + filename);

        if (existingTicket.getPicturePath() != null) {
            File oldFile = new File(System.getProperty("user.dir") + existingTicket.getPicturePath().replace("/uploads/", "uploads/"));
            if (oldFile.exists()) oldFile.delete();
        }

        file.transferTo(destination);

        existingTicket.setPicturePath("/uploads/" + filename);
    }

    ticketRepository.save(existingTicket);
    return "redirect:/admin/tickets";
}

}
