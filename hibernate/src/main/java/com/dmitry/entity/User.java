package com.dmitry.entity;

import java.time.LocalDate;

import javax.persistence.AttributeOverride;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import com.dmitry.converter.BirthdayConverter;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/* Описание (2026): пользователь - таблица users. Собран за весь курс: @Id был username (уроки 2-19), на уроке 20 -
 * автоинкремент Long id, на уроке 21 - составной ключ @EmbeddedId PersonalInfo, с урока 22 снова Long id;
 * firstname/lastname/дата рождения переехали во встраиваемый PersonalInfo (урок 19);
 * enum Role (урок 7), JSON-колонка info (урок 9), компания - @ManyToOne (урок 23), профиль - @OneToOne
 * (уроки 30-34). equals/hashCode только по username, toString без связей - урок 29 (иначе бесконечная
 * рекурсия user -> company -> users -> user...). Закомментированные геттеры и equals ниже - код урока 2
 * до Lombok. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@ToString(exclude = {"company", "profile"})
@EqualsAndHashCode(of = "username")
@Table(name = "users", schema = "public")
@TypeDef(name = "derkach", typeClass = JsonBinaryType.class)
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private PersonalInfo personalInfo;
	
	@Column(unique = true)
	private String username;
	
	@Enumerated(EnumType.STRING)
	private Role role;
	
	//@Type(type = "com.vladmihalcea.hibernate.type.json.JsonBinaryType")
	@Type(type = "derkach")
	private String info;
	
	// fix 2026: было cascade = {CascadeType.ALL}. ALL включает REMOVE: удаление ОДНОГО пользователя удаляло
	// его компанию, а та (Company.users, cascade ALL) - всех остальных сотрудников. Проверено на коде 2022:
	// после delete(anna) пропали и компания, и oleg. Каскад на стороне "многие к одному" оставлен только
	// на сохранение - новая компания по-прежнему сохраняется вместе с новым пользователем (урок 23)
	@ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	@Cascade(org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "company_id") // company_id
	private Company company;
	
	@OneToOne(mappedBy = "user", cascade = {CascadeType.ALL})
	private Profile profile;
	
	
//	public User() {
//		
//	}
//	
//	public User(String username, String firstname, String lastname, LocalDate birthDate, Integer age) {
//		this.username = username;
//		this.firstname = firstname;
//		this.lastname = lastname;
//		this.birthDate = birthDate;
//		this.age = age;
//	}
//
//	public String getUsername() {
//		return username;
//	}
//	
//	public void setUsername(String username) {
//		this.username = username;
//	}
//	
//	public String getFirstname() {
//		return firstname;
//	}
//	
//	public void setFirstname(String firstname) {
//		this.firstname = firstname;
//	}
//	
//	public String getLastname() {
//		return lastname;
//	}
//	
//	public void setLastname(String lastname) {
//		this.lastname = lastname;
//	}
//	
//	public LocalDate getBirthDate() {
//		return birthDate;
//	}
//	
//	public void setBirthDate(LocalDate birthDate) {
//		this.birthDate = birthDate;
//	}
//	
//	public Integer getAge() {
//		return age;
//	}
//	
//	public void setAge(Integer age) {
//		this.age = age;
//	}
//
//	@Override
//	public String toString() {
//		return "User [username=" + username + ", firstname=" + firstname + ", lastname=" + lastname + ", birthDate="
//				+ birthDate + ", age=" + age + "]";
//	}
//
//	@Override
//	public int hashCode() {
//		final int prime = 31;
//		int result = 1;
//		result = prime * result + ((age == null) ? 0 : age.hashCode());
//		result = prime * result + ((birthDate == null) ? 0 : birthDate.hashCode());
//		result = prime * result + ((firstname == null) ? 0 : firstname.hashCode());
//		result = prime * result + ((lastname == null) ? 0 : lastname.hashCode());
//		result = prime * result + ((username == null) ? 0 : username.hashCode());
//		return result;
//	}
//
//	@Override
//	public boolean equals(Object obj) {
//		if (this == obj) {
//			return true;
//		}
//		if (obj == null) {
//			return false;
//		}
//		if (getClass() != obj.getClass()) {
//			return false;
//		}
//		User other = (User) obj;
//		if (age == null) {
//			if (other.age != null) {
//				return false;
//			}
//		} else if (!age.equals(other.age)) {
//			return false;
//		}
//		if (birthDate == null) {
//			if (other.birthDate != null) {
//				return false;
//			}
//		} else if (!birthDate.equals(other.birthDate)) {
//			return false;
//		}
//		if (firstname == null) {
//			if (other.firstname != null) {
//				return false;
//			}
//		} else if (!firstname.equals(other.firstname)) {
//			return false;
//		}
//		if (lastname == null) {
//			if (other.lastname != null) {
//				return false;
//			}
//		} else if (!lastname.equals(other.lastname)) {
//			return false;
//		}
//		if (username == null) {
//			if (other.username != null) {
//				return false;
//			}
//		} else if (!username.equals(other.username)) {
//			return false;
//		}
//		return true;
//	}
	
}
