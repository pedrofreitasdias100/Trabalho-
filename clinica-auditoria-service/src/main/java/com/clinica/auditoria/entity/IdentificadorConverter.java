package com.clinica.auditoria.entity;
import jakarta.persistence.*;
@Converter public class IdentificadorConverter implements AttributeConverter<Long,String>{
 public String convertToDatabaseColumn(Long id){return id==null?null:id.toString();}
 public Long convertToEntityAttribute(String id){return id==null?null:Long.valueOf(id);}
}
