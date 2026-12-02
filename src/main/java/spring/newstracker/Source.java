package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

import java.time.OffsetDateTime;

public record Source(
        @Nullable
        Long id,

        @Nonnull
        String url,

        @Nonnull
        SourceStatus status,

        OffsetDateTime lastFetched
) {
}
