package com.routeflow.entity; import jakarta.persistence.*; import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor public class Address { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private String addressLine; private String city; private String state; private String pincode; private Double latitude; private Double longitude; @ManyToOne private Area area; }
