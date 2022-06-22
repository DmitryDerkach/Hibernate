package com.dmitry.mapper;

import com.dmitry.dao.CompanyRepository;
import com.dmitry.dto.UserCreateDto;
import com.dmitry.entity.User;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserCreateMapper implements Mapper<UserCreateDto, User> {

	private final CompanyRepository companyRepository;
	
	@Override
	public User mapFrom(UserCreateDto object) {
		return User.builder()
				.personalInfo(object.getPersonalInfo())
				.username(object.getUsername())
				.info(object.getInfo())
				.role(object.getRole())
				.company(companyRepository.findById(object.getCompanyId()).orElseThrow(IllegalArgumentException::new)) 
				.build();
	}

}
