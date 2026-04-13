package org.apache.commons.mail;

import java.util.List;
import java.util.Map;

import javax.mail.internet.InternetAddress;

public class EmailConcrete extends Email {
	
	@Override
	public Email setMsg(String msg) throws EmailException {
		// TODO Auto-generated method stub
		return null;
	}
	
	public Map<String, String> getHeaders() {
        return this.headers;
    }
	
	public List<InternetAddress> getReplyList() {
        return this.replyList;
    }

}
