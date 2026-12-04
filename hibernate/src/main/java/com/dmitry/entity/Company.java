package com.dmitry.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;

/* Описание (2026): компания - таблица company (урок 23). Сотрудники - обратная сторона связи
 * (@OneToMany(mappedBy = "company"), уроки 27-28): колонка company_id живёт в таблице users, а addUser
 * ставит обе стороны сразу. cascade = ALL здесь оставлен как в курсе: компания владеет списком, и удаление
 * компании удаляет её сотрудников (тест deleteCompany). Обратный каскад (User.company) исправлен в 2026. */
@Data
@NoArgsConstructor
@ToString(exclude = "users")
@EqualsAndHashCode(of = "name")
@AllArgsConstructor
@Builder
@Entity
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;
    
    @Builder.Default
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL)
    //@JoinColumn(name = "company_id")
    private Set<User> users = new HashSet<>();
    
    public void addUser(User user) {
    	users.add(user);
    	user.setCompany(this);
    }
}