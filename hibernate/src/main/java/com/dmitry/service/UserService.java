package com.dmitry.service;

import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

import org.hibernate.graph.GraphSemantic;

import com.dmitry.dao.UserRepository;
import com.dmitry.dto.UserCreateDto;
import com.dmitry.dto.UserReadDto;
import com.dmitry.entity.User;
import com.dmitry.mapper.Mapper;
import com.dmitry.mapper.UserCreateMapper;
import com.dmitry.mapper.UserReadMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final UserReadMapper userReadMapper;
	private final UserCreateMapper userCreateMapper;
	
	@Transactional
	public Long create (UserCreateDto userDto) {
		//Шаг №1: Валидация - об этом на сл. занятии
		//Шаг №2: Преобразование dto в сущность
		//Шаг №3: Сохранение
		User userEntity = userCreateMapper.mapFrom(userDto);
		return userRepository.save(userEntity).getId();
	}
	
	@Transactional
	public <T> Optional<T> findById(Long id, Mapper<User, T> mapper) {
		Map<String, Object> properties = Map.of(
				GraphSemantic.LOAD.getJpaHintName(), userRepository.getEntityManager().getEntityGraph("WithCompany")
				);
		return userRepository.findById(id, properties)
				.map(mapper::mapFrom);
	}
	
	@Transactional
	public Optional<UserReadDto> findById(Long id) {
		return findById(id, userReadMapper);
	}
	
	@Transactional
	public boolean delete(Long id) {
		Optional<User> maybeUser = userRepository.findById(id);
		maybeUser.ifPresent(user -> userRepository.delete(user.getId()));
		return maybeUser.isPresent();
	}
	
}
