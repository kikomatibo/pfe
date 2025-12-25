package tn.afroser.wfm.modeling.entity;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;  // NOT org.codehaus.jackson
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tn.afroser.wfm.core.model.modeling.FormFieldTemplateEntity;

import java.util.ArrayList;
import java.util.List;

@Converter
public class FieldTemplateListJsonConverter implements AttributeConverter<List<FormFieldTemplateEntity>, String> {

    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public String convertToDatabaseColumn(List<FormFieldTemplateEntity> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Error converting FieldTemplateEntity list to JSON", e);
        }
    }

    @Override
    public List<FormFieldTemplateEntity> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(dbData,
                    new TypeReference<List<FormFieldTemplateEntity>>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Error converting JSON to FieldTemplateEntity list", e);
        }
    }
}
