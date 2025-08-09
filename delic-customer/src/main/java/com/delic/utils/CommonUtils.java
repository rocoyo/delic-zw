package com.delic.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Random;

/**
 **/
public class CommonUtils {

    private static final String charSet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String charSetNew = "abcdefghijklmnopqrstuvwxyz";
    private static final String charSetNew2 = "abcdefghijklmnopqrstuvwxyz1234567890";


    public static String generateRandomNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            int index = random.nextInt(10);
            sb.append(index);
        }
        return sb.toString();
    }


    public static String generateRemarkRandom() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 4; i++) {
            int index = random.nextInt(charSet.length());
            char randomChar = charSet.charAt(index);
            sb.append(randomChar);
        }
        sb.append(random.nextInt(10));
        return sb.toString();
    }


    public static String generatePromotionNo(String username) {

        LocalDate localDate = LocalDate.now();
        int year = localDate.getYear() - 2000;
        int month = localDate.getMonthValue();
        int day = localDate.getDayOfMonth();
        StringBuilder sb = new StringBuilder();
        sb.append("#").append(day);
        Random random = new Random();
        for (int i = 0; i < 2; i++) {
            int index = random.nextInt(charSet.length());
            char randomChar = charSet.charAt(index);
            sb.append(randomChar);
        }
        sb.append(month);
        sb.append(random.nextInt(10));
        sb.append(random.nextInt(10));
        sb.append(random.nextInt(10));
        sb.append(random.nextInt(10));
        sb.append(year);
        for (int i = 0; i < 3; i++) {
            int index = random.nextInt(charSet.length());
            char randomChar = charSet.charAt(index);
            sb.append(randomChar);
        }
        sb.append(username.substring(username.length() - 4));
        return sb.toString();
    }
    
    public static String generatePromotionNoNew(String username) {
        StringBuilder sb = new StringBuilder();
        sb.append("#");
        Random random = new Random();
        for (int i = 0; i < 2; i++) {
            int index = random.nextInt(charSetNew.length());
            char randomChar = charSetNew.charAt(index);
            sb.append(randomChar);
        }
        sb.append(random.nextInt(10));
        for (int i = 0; i < 3; i++) {
            int index = random.nextInt(charSetNew2.length());
            char randomChar = charSetNew2.charAt(index);
            sb.append(randomChar);
        }
        return sb.toString();
    }




    public static BigDecimal generateAmount(BigDecimal taskAmount, Integer taskFloat) {
        if (null == taskFloat || taskFloat <= 0) {
            return taskAmount;
        }
        Random random = new Random();

        int flag = random.nextInt(2);
        int randomNum = random.nextInt(taskFloat * taskAmount.intValue());
        float randomFloat = random.nextFloat();
        if (flag == 0) {
            taskAmount = taskAmount.multiply(BigDecimal.valueOf(100)).subtract(BigDecimal.valueOf(randomNum))
                    .subtract(BigDecimal.valueOf(randomFloat)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            taskAmount = taskAmount.multiply(BigDecimal.valueOf(100)).add(BigDecimal.valueOf(randomNum))
                    .add(BigDecimal.valueOf(randomFloat)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return taskAmount;
    }


    public static Integer getRandomVideoId(Integer curVideoId, Integer videoMaxId) {
        if (null == curVideoId || null == videoMaxId) {
            return 0;
        }
        int flag = 0;
        Random random = new Random();
        if (videoMaxId < 20) {
            flag = random.nextInt(videoMaxId);
        } else if (videoMaxId < 500) {
            int num = random.nextInt(3);
            int b = curVideoId / 3;
            flag = (b + 1) * 3 + num;
        } else {
            int num = random.nextInt(5);
            int b = curVideoId / 5;
            flag = (b + 1) * 5 + num;
        }
        if (flag == curVideoId) {
            flag = flag + 1;
        }
        return flag >= videoMaxId ? 0 : flag;
    }

}
