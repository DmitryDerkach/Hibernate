package com.dmitry.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import com.dmitry.converter.BirthdayConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/* Описание (2026): встраиваемый объект (@Embeddable, уроки 19-21): своих таблицы и id нет, его поля -
 * колонки таблицы users (firstname, lastname, birth_date). Serializable - так требует JPA для встраиваемых
 * объектов, которые могут быть частью ключа. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Embeddable
public class PersonalInfo implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private String firstname;
	private String lastname;
	
	@Column(name = "birth_date")
	private Birthday birthDate;
}
