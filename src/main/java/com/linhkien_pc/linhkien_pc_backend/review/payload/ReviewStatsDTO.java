package com.linhkien_pc.linhkien_pc_backend.review.payload;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewStatsDTO {
    private Double averageRating;
    private Long reviewCount;
}