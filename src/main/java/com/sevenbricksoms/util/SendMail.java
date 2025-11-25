package com.sevenbricksoms.util;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Properties;


@Slf4j
@Component
public class SendMail {

    private static String mailSmtpHost;
    private static String mailSmtpPort;
    private static String mailSmtpAuthId;
    private static String mailSmtpAuthPw;
    private static String mailSmtpSender;

    @Value("${MAIL_SMTP_HOST}")
    public void setMailSmtpHost(String value){
        mailSmtpHost = value;
    }

    @Value("${MAIL_SMTP_PORT}")
    public void setMailSmtpPort(String value){
        mailSmtpPort = value;
    }

    @Value("${MAIL_SMTP_AUTH_ID}")
    public void setMailSmtpAuthId(String value){
        mailSmtpAuthId = value;
    }

    @Value("${MAIL_SMTP_AUTH_PW}")
    public void setMailSmtpAuthPw(String value){
        mailSmtpAuthPw = value;
    }

    @Value("${MAIL_SMTP_SENDER}")
    public void setMailSmtpSender(String value){
        mailSmtpSender = value;
    }

	public static void sendEmail(String toEmailAddress, String subject, String content) throws Exception{
		
		log.debug("=============sendEmail Start==========================");
		log.debug("toEmailAddress	    : "+ toEmailAddress);
		log.debug("subject				: "+ subject);
		
		log.debug("mailSmtpHost   : " + mailSmtpHost);
		log.debug("mailSmtpPort   : " + mailSmtpPort);
		log.debug("mailSmtpAuthId : " + mailSmtpAuthId);
		log.debug("mailSmtpAuthPw : " + mailSmtpAuthPw);
		log.debug("mailSmtpSender : " + mailSmtpSender);

        Properties p = System.getProperties();
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.transport.protocol", "smtp");
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.port", mailSmtpPort);
        p.put("mail.smtp.ssl.enable", "false");
        p.put("mail.smtp.ssl.trust", mailSmtpHost);
        
        //session 생성 및  MimeMessage생성
        Session session = Session.getDefaultInstance(p);
        
        MimeMessage msg = new MimeMessage(session);
        
        Transport transport = session.getTransport();
        
        try{
        	
            //편지보낸시간
            msg.setSentDate(new Date());
             
            InternetAddress from = new InternetAddress() ;
             
            from = new InternetAddress(mailSmtpAuthId);
            
            // 이메일 발신자
            msg.setFrom(from);
            
			InternetAddress to = new InternetAddress(toEmailAddress);  //toEmailAddress
			
            msg.setRecipient(Message.RecipientType.TO, to);

            // 이메일 제목
            msg.setSubject(subject, "UTF-8");
             
            // 이메일 내용
            msg.setText(content, "UTF-8");
             
            // 이메일 헤더
            msg.setHeader("content-Type", "text/html");
            
            //메일서버 연결
            transport.connect(mailSmtpHost,mailSmtpAuthId,mailSmtpAuthPw);
            
            //메일전송
            transport.sendMessage(msg, msg.getAllRecipients());
            
            log.debug("====================================================================================");
            log.debug("send mail !!");
            
        }catch (AddressException addr_e) {
            addr_e.printStackTrace();
        }catch (MessagingException msg_e) {
            msg_e.printStackTrace();
        }finally {
			transport.close();
        }
    }
}
