package com.adityaraj.distributed_lovable.account_service.mapper;


import com.adityaraj.distributed_lovable.account_service.dto.auth.AppUserProfileResponse;
import com.adityaraj.distributed_lovable.account_service.dto.auth.SignupRequest;
import com.adityaraj.distributed_lovable.account_service.entity.AppUser;
import com.adityaraj.distributed_lovable.common_lib.dto.AppUserDto;
import com.adityaraj.distributed_lovable.common_lib.security.JwtUserPrincipal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppUserMapper {

    AppUser toEntity(SignupRequest request);


    @Mapping(target = "id", source = "userId")
    AppUserProfileResponse toAppUserProfileResponse(JwtUserPrincipal appUser);
    AppUserDto toAppUserDto(AppUser appUser);
}
