package app.entities;

import app.enums.SowEvent;
import app.enums.SowType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Sow {
    @Id
    private Integer earmark;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SowType type;

    private int virginId;
    private int litter;
    private int tits;
    private int days;

    @Enumerated(EnumType.STRING)
    private SowEvent lastEvent;

    private LocalDate lastEventDate;

    @ManyToOne
    @JoinColumn(name = "pen_id", nullable = false)
    private Pen pen;

    public Sow(Integer earmark, SowType type) {
        this.earmark = earmark;
        this.type = type;
    }
}