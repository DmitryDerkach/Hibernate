package com.dmitry.mapper;

//Конвертация From (F) -> To (T)
public interface Mapper<F, T> {
	
	T mapFrom (F object);
}
