package com.delic.web.controller.common;


import com.delic.utils.RedisCache;
import com.delic.common.constant.CacheConstants;
import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.common.utils.sign.Base64;
import com.delic.common.utils.uuid.IdUtils;
import com.google.code.kaptcha.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.FastByteArrayOutputStream;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;


@RestController
public class CaptchaController {
    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    @Autowired
    private RedisCache redisCache;


    //    @RateLimiter(key = "customer:rate_limit:", time = 60, count = 3, limitType = LimitType.IP)
    @GetMapping("/api/customer/captchaImage")
    public AjaxCustomerResult getCaptchaImage(HttpServletResponse response) throws IOException {
        AjaxCustomerResult ajax = AjaxCustomerResult.success();
//        boolean captchaEnabled = configService.selectCaptchaEnabled();
//        ajax.put("captchaEnabled", captchaEnabled);
//        if (!captchaEnabled) {
//            return ajax;
//        }

        String uuid = IdUtils.simpleUUID();
        String verifyKey = CacheConstants.CUSTOMER_CAPTCHA_CODE_KEY + uuid;

        String capStr = null, code = null;
        BufferedImage image = null;


        String captchaType = "char";
        if ("math".equals(captchaType)) {
            String capText = captchaProducerMath.createText();
            capStr = capText.substring(0, capText.lastIndexOf("@"));
            code = capText.substring(capText.lastIndexOf("@") + 1);
            image = captchaProducerMath.createImage(capStr);
        } else if ("char".equals(captchaType)) {
            capStr = code = captchaProducer.createText();
            image = captchaProducer.createImage(capStr);
        }

        redisCache.setCacheObject(verifyKey, code, 3, TimeUnit.MINUTES);
        // 转换流信息写出
        FastByteArrayOutputStream os = new FastByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpg", os);
        } catch (IOException e) {
            return AjaxCustomerResult.error(e.getMessage());
        }
//        ajax.put("captcha", code);
        ajax.put("uuid", uuid);
        ajax.put("img", Base64.encode(os.toByteArray()));
        return ajax;
    }
}
