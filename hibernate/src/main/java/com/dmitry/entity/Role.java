package com.dmitry.entity;

/* Описание (2026): роль пользователя (урок 7). @Enumerated(EnumType.STRING) в User хранит в колонке role
 * имя константы ("ADMIN"), а не номер - порядок констант можно менять без порчи данных. */
public enum Role {
	USER, ADMIN;
}
