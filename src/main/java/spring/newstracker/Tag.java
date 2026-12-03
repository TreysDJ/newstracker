package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public record Tag(
        @Nullable Long id,
        @Nonnull String tag
) {
}
