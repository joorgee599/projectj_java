package com.projectj.projectj_java.app.users.infrastructure.mapper;
import com.projectj.projectj_java.app.users.domain.model.UserModel;
import com.projectj.projectj_java.app.users.infrastructure.dto.UserDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    
    UserDto toDto(UserModel userModel);
    UserModel toModel(UserDto userDto);
}
