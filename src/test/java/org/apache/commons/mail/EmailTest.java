package org.apache.commons.mail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Date;
import java.util.Properties;

import javax.mail.Session;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class EmailTest {
	
	private static final String[] TEST_EMAILS = {"ab@bc.com", "a.b@c.org", 
	"abcdefghijklmnopqrst@abcdefghijklmnopqrst.com.bd"};
	
	private static final String test_name = "Billy";
	private static final String test_value = "13";
	
	/* Concrete Email Class for testing */
	private EmailConcrete email;
	
	/* Runs before every test - creates a fresh email instance with a mock session */
	@Before 
	public void setUpEmailTest() throws Exception {
		email = new EmailConcrete();
		email.setHostName("localhost");
	    email.setSmtpPort(25);
	    
	    // Tell JavaMail not to actually connect to a real SMTP server
	    Properties props = new Properties();
	    props.setProperty("mail.smtp.host", "localhost");
	    Session session = Session.getInstance(props);
	    email.setMailSession(session);
	}
	
	/* Runs after every test - nothing to clean up since we use a mock session */
	@After
	public void tearDownEmailTest() throws Exception {
		
	}
	
	/* Test adding multiple BCC addresses at once */
	@Test
	public void testAddBcc() throws Exception {		
		email.addBcc(TEST_EMAILS);
		assertEquals(3, email.getBccAddresses().size());
	}

	/* Test that passing an empty array to addBcc throws EmailException */
	@Test(expected = EmailException.class)
	public void testAddBccEmptyList() throws Exception {		
		String[] EMPTY_LIST = {};
		email.addBcc(EMPTY_LIST);
	}
	
	/* Test that passing null to addBcc throws EmailException */
	@Test(expected = EmailException.class)
	public void testAddBccNull() throws Exception {
	    email.addBcc((String[]) null);
	}
	
	/* Test adding a single CC address */
	@Test
	public void testAddCc() throws Exception {		
		email.addCc(TEST_EMAILS[0]);
		assertEquals(1, email.getCcAddresses().size());
	}
	
	/* Test adding a valid header name and value */
	@Test
	public void testAddHeader() throws Exception {		
		email.addHeader(test_name, test_value);
		assertEquals(1, email.getHeaders().size());
	}
	
	/* Test that a null header name throws IllegalArgumentException */
	@Test(expected = IllegalArgumentException.class)
	public void testAddHeaderNullName() throws Exception {
	    email.addHeader(null, test_value);
	}
	
	/* Test that a null header value throws IllegalArgumentException */
	@Test(expected = IllegalArgumentException.class)
	public void testAddHeaderNullValue() throws Exception {
	    email.addHeader(test_name, null);
	}
	
	/* Test adding a reply-to address with a name */
	@Test
	public void testAddReplyTo() throws Exception {		
		email.addReplyTo(TEST_EMAILS[0], test_name);
		assertEquals(1, email.getReplyList().size());
	}
	
	/* Test a fully configured email builds a valid MimeMessage */
	@Test
	public void testBuildMimeMessageSuccess() throws Exception {
	    email.setFrom("sender@example.com");
	    email.addTo("receiver@example.com");
	    email.setSubject("Test Subject");
	    email.setMsg("Test body");
	    email.addBcc(TEST_EMAILS);
	    email.addCc(TEST_EMAILS[0]);

	    email.buildMimeMessage();

	    assertNotNull(email.getMimeMessage());
	    assertEquals("Test Subject", email.getMimeMessage().getSubject());
	}
	
	/* Test that subject is correctly encoded when a charset is specified */
	@Test
	public void testBuildMimeMessageWithCharSet() throws Exception {
	    email.setFrom("sender@example.com");
	    email.addTo("receiver@example.com");
	    email.setSubject("Test Subject");
	    email.setMsg("Test body");
	    email.setCharset("UTF-8");

	    email.buildMimeMessage();

	    assertNotNull(email.getMimeMessage());
	    assertEquals("Test Subject", email.getMimeMessage().getSubject());
	}
	
	/* Test that calling buildMimeMessage twice throws IllegalStateException */
	@Test(expected = IllegalStateException.class)
	public void testBuildMimeMessageCalledTwice() throws Exception {
	    email.setFrom("sender@example.com");
	    email.addTo("receiver@example.com");
	    email.buildMimeMessage();
	    email.buildMimeMessage();
	}
	
	/* Test that building without a from address throws EmailException */
	@Test(expected = EmailException.class)
	public void testBuildMimeMessageMissingFrom() throws Exception {
	    email.addTo("receiver@example.com");
	    email.buildMimeMessage();
	}
	
	/* Test that building without any recipients throws EmailException */
	@Test(expected = EmailException.class)
	public void testBuildMimeMessageMissingRecipients() throws Exception {
	    email.setFrom("sender@example.com");
	    email.buildMimeMessage();
	}
	
	/* Test that custom headers are applied to the built MimeMessage */
	@Test
	public void testBuildMimeMessageWithHeaders() throws Exception {
	    email.setFrom("sender@example.com");
	    email.addTo("receiver@example.com");
	    email.addHeader("X-Priority", "1");

	    email.buildMimeMessage();

	    assertEquals("1", email.getMimeMessage().getHeader("X-Priority")[0]);
	}
	
	/* Test that getHostName returns the hostname from the active session */
	@Test
	public void testGetHostNameFromSession() throws Exception {
		assertEquals("localhost", email.getHostName());
	}
	
	/* Test that getHostName returns null when no session or hostname is set */
	@Test
	public void testGetHostNameReturnsNull() throws Exception {
		EmailConcrete freshEmail = new EmailConcrete();
		assertNull(freshEmail.getHostName());
	}
	
	/* Test that getMailSession throws EmailException when no hostname is configured */
	@Test(expected = EmailException.class)
	public void testGetMailSessionNoHostName() throws Exception {
		EmailConcrete freshEmail = new EmailConcrete();
		assertNull(freshEmail.getMailSession());
	}
	
	/* Test that getMailSession creates a valid session when hostname is set */
	@Test
	public void testGetMailSessionCreatesSession() throws Exception {
		EmailConcrete freshEmail = new EmailConcrete();
		freshEmail.setHostName("localhost");
		assertNotNull(freshEmail.getMailSession()); 
	}
	
	/* Test that getSentDate returns the date that was set */
	@Test
	public void testGetSentDate() throws Exception {
		Date date = new Date();
		email.sentDate = date;
		assertNotNull(email.getSentDate()); 
	}
	
	/* Test that getSocketConnectionTimeout returns a value */
	@Test
	public void testGetSocketConnectionTimeout() throws Exception {
		assertNotNull(email.getSocketConnectionTimeout()); 
	}
	
	/* Test that setFrom correctly sets the from address */
	@Test
	public void testSetFromEmailOnly() throws Exception {
	    assertNotNull(email.setFrom(TEST_EMAILS[0]));
	}
}