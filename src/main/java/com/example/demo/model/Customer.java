package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer id;
    @Column(name = "first_name") private String first_name;
    @Column(name = "last_name") private String last_name;
    @Column(name = "patronymic") private String patronymic;
    @Column(name = "birth_date") private LocalDate birth_date;
    @Column(name = "email") private String email;
    @Column(name = "phone_number") private String phone_number;
}
