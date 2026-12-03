package br.gov.rs.canoas.bettercanoas.domain.status;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StatusDenunciaConverter implements AttributeConverter<StatusDenuncia, Integer> {

    @Override
    public Integer convertToDatabaseColumn(StatusDenuncia status) {
        return status != null ? status.getId() : null;
    }

    @Override
    public StatusDenuncia convertToEntityAttribute(Integer dbData) {
        return dbData != null ? StatusDenuncia.fromId(dbData) : null;
    }
}
