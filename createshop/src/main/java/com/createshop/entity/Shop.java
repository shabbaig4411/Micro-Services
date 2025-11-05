package com.createshop.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name="name",unique = false, nullable = false)
    private String shopName;

    @Column(unique = false, nullable = false)
    private String area;
    @Column(unique = false, nullable = false)
    private String city;
    @Column(unique = false, nullable = false)
    private String state;

    // extract fron token
    @Column(unique = true, nullable = false)
    private String userId;

}
