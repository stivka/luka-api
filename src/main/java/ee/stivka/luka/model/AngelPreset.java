package ee.stivka.luka.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "preset_messages_angel")
public class AngelPreset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;
}
