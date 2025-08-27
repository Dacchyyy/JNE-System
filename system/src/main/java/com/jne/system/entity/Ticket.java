package com.jne.system.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String connoteNumber;
    private String itemName;
    private int quantity;
    private double weight;
    private String createdBy;
    
    @Column(name = "picture_path")
    private String picturePath;

@ManyToOne
@JoinColumn(name = "sender_id", referencedColumnName = "id")
private User sender;

@ManyToOne
@JoinColumn(name = "receiver_id", referencedColumnName = "id")
private User receiver;


    private boolean verified = false;
    private LocalDateTime inputTime;
    private LocalDateTime verificationTime;




}


