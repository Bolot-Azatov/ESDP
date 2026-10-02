package org.test.esdp.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "support_threads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportThread extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curator_id")
    private User curator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_item_id")
    private ModuleItem moduleItem;

    @Column(nullable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ThreadStatus status = ThreadStatus.OPEN;

    @OneToMany(mappedBy = "thread", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private List<ThreadMessage> messages = new ArrayList<>();

    public enum ThreadStatus {
        OPEN,
        WAITING_CURATOR,
        ANSWERED,
        CLOSED
    }
}