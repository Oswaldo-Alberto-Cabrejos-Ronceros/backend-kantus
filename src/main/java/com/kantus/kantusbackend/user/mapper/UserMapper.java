package com.kantus.kantusbackend.user.mapper;


import com.kantus.kantusbackend.user.dto.UserRequest;
import com.kantus.kantusbackend.user.dto.UserResponse;
import com.kantus.kantusbackend.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "person", ignore = true)
    User toEntity(UserRequest request);

    @Mapping(source = "person.id", target = "personId")
    @Mapping(source = "person.name", target = "personName")
    @Mapping(source = "person.lastname", target = "personLastname")
    UserResponse toResponse(User user);
}