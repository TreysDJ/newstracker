package spring.newstracker;

import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.Objects;

public record CreateProjectResponseDTO(
        @Nonnull String name,
        @Nonnull List<Source> sources,
        @Nonnull List<Tag> tags
) {
    public CreateProjectResponseDTO {
        Objects.requireNonNull(name);
        Objects.requireNonNull(sources);
        Objects.requireNonNull(tags);
    }
}
