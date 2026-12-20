package com.example.violationmanagementsystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Getter
@Setter
@RequiredArgsConstructor
@Table(name = "violations_vim")
public class VimViolation extends Violation {

    @NotNull
    @Column(name = "vehicle_id", nullable = false)
    private String vehicleId;

    @NotNull
    @Column(name = "event_id", nullable = false)
    private String eventId;

}
