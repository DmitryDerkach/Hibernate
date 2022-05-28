package com.dmitry.listener;

import javax.persistence.PostPersist;
import javax.persistence.PostRemove;

import com.dmitry.entity.Chat;
import com.dmitry.entity.UserChat;

public class UserChatListener {

	@PostPersist
	public void postPersist(UserChat userChat) {
		Chat chat = userChat.getChat();
		chat.setCount(chat.getCount() + 1);
	}
	
	@PostRemove
	public void postRemove(UserChat userChat) {
		Chat chat = userChat.getChat();
		chat.setCount(chat.getCount() - 1);
	}
}
