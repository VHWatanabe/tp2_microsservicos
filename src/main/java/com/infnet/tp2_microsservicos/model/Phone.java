package com.infnet.tp2_microsservicos.model;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Phone {
    private Long id;
    private String brand;
    private String model;
    private String os;
    private Integer storageGb;
    private String color;
    private BigDecimal price;
    private Integer stock;
}