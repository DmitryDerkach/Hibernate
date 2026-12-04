package com.dmitry.entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import org.hibernate.type.LocalDateTimeType;
import org.hibernate.type.descriptor.java.LocalDateJavaDescriptor;

/* Описание (2026): дата рождения как отдельный тип (урок 8). В базе это обычная колонка date - переводит
 * BirthdayConverter (AttributeConverter), а возраст не хранится, а считается (getAge). */
public class Birthday {

	private LocalDate birthDate;

	public Birthday() {
		// TODO Auto-generated constructor stub
	}

	public Birthday(LocalDate birthDate) {
		// TODO Auto-generated constructor stub
		this.birthDate = birthDate;
	}

	public LocalDate getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(LocalDate birthDate) {
		this.birthDate = birthDate;
	}

	public long getAge() {
		// fix 2026: без даты - NullPointerException в ChronoUnit.YEARS.between
		if (birthDate == null) {
			return 0;
		}
		return ChronoUnit.YEARS.between(birthDate, LocalDate.now());
	}

	// fix 2026: без equals/hashCode Hibernate не может понять, изменилось ли значение (предупреждение
	// HHH000481 в логе), считает его изменённым всегда - и после каждого INSERT пользователя с датой
	// рождения делал лишний UPDATE той же строки
	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		return Objects.equals(birthDate, ((Birthday) o).birthDate);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(birthDate);
	}

}
