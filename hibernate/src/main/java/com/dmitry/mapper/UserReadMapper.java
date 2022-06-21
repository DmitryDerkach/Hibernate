package com.dmitry.mapper;

import java.util.Optional;

import com.dmitry.dto.CompanyReadDto;
import com.dmitry.dto.UserReadDto;
import com.dmitry.entity.User;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserReadMapper implements Mapper<User, UserReadDto> {

	private final CompanyReadMapper companyReadMapper;
	
	@Override
	public UserReadDto mapFrom(User object) {
		return new UserReadDto(
				object.getId(),
				object.getPersonalInfo(),
				object.getUsername(),
				object.getInfo(),
				object.getRole(),
				Optional.ofNullable(object.getCompany())
					.map(company -> companyReadMapper.mapFrom(company))
					.orElse(null)
				);
	}

}
