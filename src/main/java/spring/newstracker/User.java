package spring.newstracker;

import jakarta.annotation.Nonnull;

import java.time.OffsetDateTime;

public record User(
        Long id,

        @Nonnull
        String username,

        @Nonnull
        String passwordHash,

        @Nonnull
        OffsetDateTime createdAt,

        @Nonnull
        String role
) {
}
