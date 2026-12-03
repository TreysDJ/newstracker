package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserStatusConverter implements AttributeConverter<UserStatus, String> {
    @Override
    public String convertToDatabaseColumn(@Nonnull UserStatus status) {
        return status.getValue();
    }

    @Override
    public UserStatus convertToEntityAttribute(@Nonnull String dbData) {
        for (UserStatus status : UserStatus.values()) {
            if (status.getValue().equals(dbData)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status in table: " + dbData);
    }
}
