package com.example.api.entity;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.*;
@Converter(autoApply=true)
public class InstantLocalConverter implements AttributeConverter<Instant,LocalDateTime> {
 private static final ZoneId ZONE=ZoneId.of("America/Sao_Paulo");
 public LocalDateTime convertToDatabaseColumn(Instant value){return value==null?null:LocalDateTime.ofInstant(value,ZONE);}
 public Instant convertToEntityAttribute(LocalDateTime value){return value==null?null:value.atZone(ZONE).toInstant();}
}
