package spring.newstracker;

import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;

@Component
public class CreateProjectRequestValidator {
    public void validate(@Nonnull CreateProjectRequestDTO requestDTO) {
        if (requestDTO.src().isEmpty()) {
            throw new IllegalArgumentException("List of tags cannot be empty");
        }
    }
}
