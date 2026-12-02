package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.util.List;
import java.util.Objects;

public record Project(
        @Nullable Long id,
        @Nonnull Long userId,
        @Nonnull String name,
        @Nonnull List<Source> src,
        @Nonnull List<Tag> tags
) {
    public Project {
        Objects.requireNonNull(userId);
        Objects.requireNonNull(name);
        Objects.requireNonNull(src);
        Objects.requireNonNull(tags);
    }
}
