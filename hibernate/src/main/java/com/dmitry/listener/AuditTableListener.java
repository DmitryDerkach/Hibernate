package com.dmitry.listener;

import org.hibernate.event.spi.AbstractPreDatabaseOperationEvent;
import org.hibernate.event.spi.PreDeleteEvent;
import org.hibernate.event.spi.PreDeleteEventListener;
import org.hibernate.event.spi.PreInsertEvent;
import org.hibernate.event.spi.PreInsertEventListener;

import com.dmitry.entity.Audit;
import com.dmitry.entity.Audit.Operation;

public class AuditTableListener implements PreDeleteEventListener, PreInsertEventListener {

	@Override
	public boolean onPreInsert(PreInsertEvent event) {
		auditEntity(event, Operation.DELETE);
		return false;
	}

	@Override
	public boolean onPreDelete(PreDeleteEvent event) {
		auditEntity(event, Operation.INSERT);
		return false;
	}
	
	//Выносим общую логику в отдельный метод
	private void auditEntity(AbstractPreDatabaseOperationEvent event, Audit.Operation operation) {
		if(event.getEntity().getClass() != Audit.class) {
			Audit audit = Audit.builder()
					.entityId(event.getId())
					.entityName(event.getEntityName())
					.entityContent(event.getEntity().toString())
					.operation(operation)
					.build();
					//Все, что на осталось сделать, это сохранить сущность в БД
					event.getSession().save(audit);
		}
	}

}
