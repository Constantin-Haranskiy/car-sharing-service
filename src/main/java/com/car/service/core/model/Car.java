package com.car.service.core.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@Table(name = "cars", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"model", "brand", "type"})})
@SQLRestriction("is_deleted = false")
@SQLDelete(table = "cars", sql = "UPDATE cars SET is_deleted = true WHERE id=?")
public class Car {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CarType type;

    @Column(nullable = false)
    private int inventory = 0;

    @Column(nullable = false)
    private BigDecimal dailyFee;

    @Column(nullable = false)
    private Boolean isDeleted = false;

    public void decrementInventory() {
        this.inventory--;
    }

    public void incrementInventory() {
        this.inventory++;
    }
}
