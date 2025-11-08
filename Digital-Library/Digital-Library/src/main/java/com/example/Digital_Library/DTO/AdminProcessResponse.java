package com.example.Digital_Library.DTO;

import com.example.Digital_Library.model.RequestStatus;
import lombok.Value;

@Value
public class AdminProcessResponse {
    Long requestId;
    RequestStatus finalStatus;
    String adminComment;
}
