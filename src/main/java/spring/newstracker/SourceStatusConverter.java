package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SourceStatusConverter implements AttributeConverter<SourceStatus, String> {
    @Override
    public String convertToDatabaseColumn(@Nonnull SourceStatus status) {
        return status.getValue();
    }

    @Override
    public SourceStatus convertToEntityAttribute(@Nonnull String dbData) {
        for (SourceStatus status : SourceStatus.values()) {
            if (status.getValue().equals(dbData)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status in table: " + dbData);
    }
}
