package com.example.Digital_Library.DTO;

import com.example.Digital_Library.model.RequestStatus;
import lombok.Data;


@Data
public class AdminProcessRequest {
    private RequestStatus action; // Will be APPROVED or REJECTED
    private String adminComment;
}
