package com.dmitry.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.PrimaryKeyJoinColumn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/* Описание (2026): профиль пользователя - таблица profile, связь один-к-одному (уроки 30-34). Владелец связи -
 * профиль: в его таблице колонка user_id (уникальная), а у User - @OneToOne(mappedBy = "user").
 * setUser ставит обе стороны связи сразу, чтобы объекты в памяти совпадали с базой. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Profile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne
	@JoinColumn(name = "user_id")
	private User user;
	
	private String street;
	
	private String language;
	
	public void setUser(User user) {
		// fix 2026: setUser(null) падал с NullPointerException
		if (user != null) {
			user.setProfile(this);
		}
		this.user = user;
	}
}
