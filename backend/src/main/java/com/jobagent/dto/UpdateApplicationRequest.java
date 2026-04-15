package com.jobagent.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateApplicationRequest {
    private String status;
    private LocalDate responseDate;
    private String notes;
}
