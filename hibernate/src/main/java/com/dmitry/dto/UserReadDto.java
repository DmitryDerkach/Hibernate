package com.dmitry.dto;

import com.dmitry.entity.Company;
import com.dmitry.entity.PersonalInfo;
import com.dmitry.entity.Role;

import lombok.Value;

@Value
public class UserReadDto {
	Long id;
	PersonalInfo personalInfo;
	String username;
	String info;
	Role role;
	CompanyReadDto company;
}
