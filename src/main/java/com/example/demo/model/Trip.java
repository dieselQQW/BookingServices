package com.example.demo.model;

import com.example.demo.model.enums.TrainType;
import com.example.demo.model.enums.TripStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trips")
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_id")
    private Integer id;
    @Column(name = "trip_num")
    private String tripNum;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "train_type", columnDefinition = "train_type_enum")
    private TrainType trainType;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", columnDefinition = "trip_status_enum")
    private TripStatus status = TripStatus.SCHEDULED;
    @Column(name = "departure_city") private String departureCity;
    @Column(name = "arrival_city") private String arrivalCity;
    @Column(name = "departure_date") private LocalDateTime departureDate;
    @Column(name = "arrival_date") private LocalDateTime arrivalDate;
    @Column(name = "price") private BigDecimal price;
}
