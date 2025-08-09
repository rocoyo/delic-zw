package com.delic.web.service;

import com.delic.common.enums.EmailTypeEnum;
import com.delic.common.exception.ServiceException;
import com.delic.common.utils.StringUtils;
import com.delic.utils.email.EmailStorageConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * MailService
 **/
@Slf4j
@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private EmailStorageConfig emailStorageConfig;

    @Value("${spring.mail.username:}")
    private String from;

    public void sendHtmlMail(String userEmail, String emailCaptcha) {
        if (emailStorageConfig.getType() == EmailTypeEnum.LOCAL) {
            return;
        }
        if (StringUtils.isBlank(from)) {
            throw new ServiceException("邮件发送失败，请联系客服");
        }

        log.info("userEmail:{}, start：{}", userEmail, emailCaptcha);
        try {
            Context contextk = new Context();
            contextk.setVariable("emailCaptcha", emailCaptcha);

            String emailTemplate = templateEngine.process("mail", contextk);
            sendHtmlMail(userEmail, "Partnership", emailTemplate);
        } catch (Exception e) {
            log.error("userEmail:{}, 发送失败：{}", userEmail, e.getMessage());
            throw new ServiceException("邮件发送失败，请联系客服");
        }
        log.info("userEmail:{}, end", userEmail);
    }

    /**
     * 发送HTML邮件
     *
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param cc      抄送地址
     * @throws MessagingException 邮件发送异常
     */
    public void sendHtmlMail(String toEnmail, String subject, String content, String... cc) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(from);
        helper.setTo(toEnmail);
        helper.setSubject(subject);
        helper.setText(content, true);
        if (null != cc && cc.length > 0) {
            helper.setCc(cc);
        }
        mailSender.send(message);
    }

}
