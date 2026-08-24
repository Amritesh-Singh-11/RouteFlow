package com.routeflow.entity; import jakarta.persistence.*; import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor public class Area { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; private String name; private String pincode; private boolean active=true; @ManyToOne(optional=false) private Zone zone; }
