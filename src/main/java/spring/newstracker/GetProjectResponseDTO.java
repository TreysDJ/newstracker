package spring.newstracker;

import jakarta.annotation.Nonnull;

import java.util.List;
import java.util.Objects;

public record GetProjectResponseDTO(
        @Nonnull String name,
        @Nonnull List<Source> sources,
        @Nonnull List<Tag> tags
) {
    public GetProjectResponseDTO {
        Objects.requireNonNull(name);
        Objects.requireNonNull(sources);
        Objects.requireNonNull(tags);
    }
}
