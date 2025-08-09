package com.delic.zwds.dto;

import com.delic.zwds.astro.ZwEarthlyBranchEnum;
import com.delic.zwds.astro.ZwHeavenlyStemEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZwSoulAndBodyDto {

    private Integer soulIndex;
    private Integer bodyIndex;
    private ZwHeavenlyStemEnum heavenlyStemOfSoul;
    private ZwEarthlyBranchEnum earthlyBranchOfSoul;


}
