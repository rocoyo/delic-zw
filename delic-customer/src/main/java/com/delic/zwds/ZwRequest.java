package com.delic.zwds;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 信息填写
 * 1.出生年/月/日（日期控件）；
 * 2.出生时段（下拉单选）；
 * 3.性别（男/女）；
 * 4.MBTI类型（下拉单选）；
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwRequest {

    //出生年/月/日
    @NotBlank(message = "出生年月日不能为空")
    private String solarDate;

    //出生时段（下拉单选）
    @Range(min = 0,max = 12,message = "出生时段超过限制")
    @NotNull(message = "出生时段不能为空")
    private Integer timeIndex;

    //性别（男/女）
    @NotBlank(message = "性别不能为空")
    private String gender;

    //MBTI类型（下拉单选）
    private String mbti;


}
