package com.edu.ifal.cultmatch.mapper;

import com.edu.ifal.cultmatch.dto.publicNotice.PublicNoticeRequestDTO;
import com.edu.ifal.cultmatch.dto.publicNotice.PublicNoticeResponseDTO;
import com.edu.ifal.cultmatch.entity.PublicNotice;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PublicNoticeMapper {
    PublicNotice toEntity(PublicNoticeRequestDTO publicNoticeRequestDTO);
    PublicNoticeResponseDTO toResponseDTO(PublicNotice publicNotice);
}
