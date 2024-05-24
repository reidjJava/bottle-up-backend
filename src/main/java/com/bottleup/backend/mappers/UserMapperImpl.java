package com.bottleup.backend.mappers;

import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.entities.User;
import org.springframework.stereotype.Component;

import javax.annotation.processing.Generated;

@Generated(
        value = "org.mapstruct.ap.MappingProcessor",
        date = "2024-03-11T18:47:04+0300",
        comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.5.jar, environment: Java 21.0.1 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }

        UserDto.UserDtoBuilder userDto = UserDto.builder();

        userDto.id(user.getId());
        userDto.name(user.getName());
        userDto.login(user.getLogin());

        return userDto.build();
    }

    @Override
    public User signUpToUser(SignUpDto signUpDto) {
        if (signUpDto == null) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.telegramId(signUpDto.telegramId());
        user.name(signUpDto.name());
        user.login(signUpDto.login());

        return user.build();
    }
}
