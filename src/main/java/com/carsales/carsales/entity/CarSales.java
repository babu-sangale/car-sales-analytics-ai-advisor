package com.carsales.carsales.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "car_sales")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CarSales {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "car_sales",unique = true)
    private String carNumber;

    private String brand;
    private String model;
    private String color;
    private int year;
    @Column(name = "date_of_purchaes")
    private LocalDate dateOfPurchaes;
    @Column(name = "time_of_purchaes")
    private LocalTime timeOfPurchaes;
    private long price;
    private double milage;
    private int engine;
    private String fuleType;

    @Column(name = "payment_mode")
    private String paymentMode;
    private String state;
    private String city;
    private String customerName;

    @Column(name = "contact_number")
    private String contactNumber;
    private String email;

    @Column(name = "warranty_period")
    private int warrantyPeriod;

}
