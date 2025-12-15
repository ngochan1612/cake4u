package com.example.cake4u;

import android.content.Context;
import android.os.AsyncTask;
import java.util.Properties;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class JavaMailAPI extends AsyncTask<Void, Void, Void> {

    // CẤU HÌNH EMAIL CỦA BẠN (SENDER)
    // Lưu ý: Mật khẩu này KHÔNG PHẢI mật khẩu đăng nhập Gmail
    // Mà là "MẬT KHẨU ỨNG DỤNG" (App Password) bạn lấy trong cài đặt Google Account
    private static final String EMAIL = "nml19122004@gmail.com";
    private static final String PASSWORD = "bswh udvs sfjh zblv";

    private Context context;
    private Session session;
    private String emailReceiver, subject, message;

    public JavaMailAPI(Context context, String emailReceiver, String subject, String message) {
        this.context = context;
        this.emailReceiver = emailReceiver;
        this.subject = subject;
        this.message = message;
    }

    @Override
    protected Void doInBackground(Void... params) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.socketFactory.port", "465");
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "465");

        session = Session.getDefaultInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL, PASSWORD);
            }
        });

        try {
            MimeMessage mm = new MimeMessage(session);
            mm.setFrom(new InternetAddress(EMAIL));
            mm.addRecipient(Message.RecipientType.TO, new InternetAddress(emailReceiver));
            mm.setSubject(subject);
            mm.setText(message);
            Transport.send(mm);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
        return null;
    }
}