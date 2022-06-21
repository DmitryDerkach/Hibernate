package com.dmitry.mapper;

import org.hibernate.Hibernate;

import com.dmitry.dto.CompanyReadDto;
import com.dmitry.entity.Company;

public class CompanyReadMapper implements Mapper<Company, CompanyReadDto>{

	@Override
	public CompanyReadDto mapFrom(Company object) {
		//Важно проинициализировать Map, потому что это Hibernate PersistentMap - иначе может упасть LIE
		Hibernate.initialize(object.getLocales());
		return new CompanyReadDto(
				object.getId(),
				object.getName(),
				object.getLocales());
	}

}
