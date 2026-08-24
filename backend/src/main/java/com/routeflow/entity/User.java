package com.routeflow.entity;
import com.routeflow.enums.Role; import jakarta.persistence.*; import lombok.*; import java.time.Instant;
@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class User { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(unique=true,nullable=false) private String email; private String name; private String password; private String phone; @Enumerated(EnumType.STRING) private Role role=Role.CUSTOMER; private boolean enabled=true; private Instant createdAt=Instant.now(); private Instant updatedAt=Instant.now(); }
