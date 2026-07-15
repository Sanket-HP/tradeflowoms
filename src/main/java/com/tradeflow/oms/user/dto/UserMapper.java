package com.tradeflow.oms.user.dto;

import com.tradeflow.oms.auth.dto.UserProfileResponse;
import com.tradeflow.oms.user.Role;
import com.tradeflow.oms.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesToNames")
    UserDto toDto(User user);

    @Mapping(target = "roles", source = "roles", qualifiedByName = "mapRolesToListNames")
    UserProfileResponse toProfileResponse(User user);

    @Named("mapRolesToNames")
    default Set<String> mapRolesToNames(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());
    }

    @Named("mapRolesToListNames")
    default List<String> mapRolesToListNames(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toList());
    }
}
