package spring.newstracker;

import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.Objects;

public record CreateProjectRequestDTO(
    @Nonnull String name,
    @Nonnull List<String> tags,
    @Nonnull List<String> src
) {
    public CreateProjectRequestDTO {
        Objects.requireNonNull(name);
        Objects.requireNonNull(tags);
        Objects.requireNonNull(src);
    }
}
