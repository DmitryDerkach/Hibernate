package com.dmitry.entity;

import javax.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class LocaleInfo {

	//Поле company_id мы не переносим
	
	private String lang;
	private String description;
}
