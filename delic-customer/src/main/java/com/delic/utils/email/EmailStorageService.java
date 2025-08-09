package com.delic.utils.email;


public abstract class EmailStorageService {

    public EmailStorageConfig config;

    public abstract String getDefaultCaptcha();

    public abstract String send(String email, String message);


}
