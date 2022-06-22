package com.dmitry.dto;

import com.dmitry.entity.PersonalInfo;
import com.dmitry.entity.Role;

import lombok.Value;

@Value
public class UserCreateDto {
	PersonalInfo personalInfo;
	String username;
	String info;
	Role role;
	Integer companyId;

}
