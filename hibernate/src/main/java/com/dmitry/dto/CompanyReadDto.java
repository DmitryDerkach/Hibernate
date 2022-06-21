package com.dmitry.dto;

import java.util.Map;

import lombok.Value;

@Value
public class CompanyReadDto {
	Integer id;
	String name;
	Map<String, String> locales;
}
