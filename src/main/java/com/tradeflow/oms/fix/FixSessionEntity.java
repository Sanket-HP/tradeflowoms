package com.tradeflow.oms.fix;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fix_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FixSessionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", length = 100, unique = true, nullable = false)
    private String sessionId;

    @Column(length = 20, nullable = false)
    private String role; // INITIATOR or ACCEPTOR

    @Column(length = 20, nullable = false)
    private String status; // CONNECTED, DISCONNECTED

    @Column(name = "last_connected")
    private LocalDateTime lastConnected;
}
