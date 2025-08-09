package com.delic.web.controller.system;

import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.utils.CustomerBaseController;
import com.delic.zwds.ZwRequest;
import com.delic.zwds.ZwService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.Objects;


@RestController
@RequestMapping("/api/customer")
public class DemoController extends CustomerBaseController {

    @Autowired
    private ZwService zwService;


    @PostMapping("/demo")
    public AjaxCustomerResult getInfo(@RequestBody @Validated ZwRequest zwRequest) throws ParseException {
        if (!Objects.equals(zwRequest.getGender(), "男") && !Objects.equals(zwRequest.getGender(), "女")) {
            return error("性别只能为男或女");
        }
        return success(zwService.bySolar(zwRequest));
    }


}
