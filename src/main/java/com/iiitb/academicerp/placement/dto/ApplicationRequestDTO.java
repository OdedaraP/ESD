package com.iiitb.academicerp.placement.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class ApplicationRequestDTO {

    private MultipartFile cv;

    @Size(max = 1000, message = "The 'about' note must not exceed 1000 characters.")
    private String about;
}
