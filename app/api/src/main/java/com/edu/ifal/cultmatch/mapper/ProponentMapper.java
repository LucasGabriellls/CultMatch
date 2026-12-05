package com.edu.ifal.cultmatch.mapper;

import com.edu.ifal.cultmatch.dto.proponent.ProponentResponseDTO;
import com.edu.ifal.cultmatch.entity.Proponent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProponentMapper {
    ProponentResponseDTO toResponseDTO(Proponent proponent);
}
