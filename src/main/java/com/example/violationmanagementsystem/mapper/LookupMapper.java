package com.example.violationmanagementsystem.mapper;

import com.example.violationmanagementsystem.dto.common.LocalizedEntity;
import com.example.violationmanagementsystem.dto.response.LookupResponse;
import com.example.violationmanagementsystem.entity.Region;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;
// TODO: use Localizer
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LookupMapper {

    LookupResponse map(LocalizedEntity entity);

    List<LookupResponse> map(List<? extends LocalizedEntity> entities);
}
