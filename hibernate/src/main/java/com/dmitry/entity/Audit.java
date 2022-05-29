package com.dmitry.entity;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.sql.rowset.serial.SerialArray;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Audit {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//Идентификатор нашей сущности
	private Serializable entityId;
	
	//название сущности, которой принадлежит идентификатор
	private String entityName;
	
	//Контент сущности, т.е. то, что изменилось
	private String entityContent;
	
	//Операция, которую мы произвели с нашей сущностью
	private Operation operation;
	
	public enum Operation{
		
		SAVE, UPDATE, DELETE, INSERT
	}
}
