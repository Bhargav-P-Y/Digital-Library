package com.example.Digital_Library.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data // Lombok: Generates getters, setters, toString, etc.
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    // User/Security Fields
    @NotBlank
    private String username;

    @NotBlank
    private String password;

}
