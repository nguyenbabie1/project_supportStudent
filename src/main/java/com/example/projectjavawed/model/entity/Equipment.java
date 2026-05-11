package com.example.projectjavawed.model.entity;

import com.example.projectjavawed.model.enums.EquipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(
        name = "equipments",
        indexes = @Index(name = "idx_equipment_name", columnList = "name")
)
@Getter
@Setter
@NoArgsConstructor
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Min(0)
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Lob
    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private EquipmentStatus status = EquipmentStatus.active;

    @OneToMany(mappedBy = "equipment")
    private List<BorrowingDetail> borrowingDetails;
}

