package com.tradeflow.oms.user.dto;

import com.tradeflow.oms.auth.dto.UserProfileResponse;
import com.tradeflow.oms.user.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-15T15:32:35+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.19 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto.UserDtoBuilder userDto = UserDto.builder();

        userDto.roles( mapRolesToNames( user.getRoles() ) );
        userDto.id( user.getId() );
        userDto.username( user.getUsername() );
        userDto.email( user.getEmail() );
        userDto.createdAt( user.getCreatedAt() );

        return userDto.build();
    }

    @Override
    public UserProfileResponse toProfileResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserProfileResponse.UserProfileResponseBuilder userProfileResponse = UserProfileResponse.builder();

        userProfileResponse.roles( mapRolesToListNames( user.getRoles() ) );
        userProfileResponse.id( user.getId() );
        userProfileResponse.username( user.getUsername() );
        userProfileResponse.email( user.getEmail() );
        userProfileResponse.createdAt( user.getCreatedAt() );

        return userProfileResponse.build();
    }
}
