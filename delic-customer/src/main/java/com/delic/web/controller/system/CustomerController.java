package com.delic.web.controller.system;

import com.delic.common.core.domain.AjaxCustomerResult;
import com.delic.common.core.page.TableDataInfo;
import com.delic.common.exception.ServiceException;
import com.delic.utils.CustomerBaseController;
import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.dto.CustomerChartSubmitDto;
import com.delic.web.domain.dto.CustomerInfoDto;
import com.delic.web.domain.dto.CustomerReportSubmitDto;
import com.delic.web.domain.dto.CustomerUpdateDto;
import com.delic.web.domain.entity.*;
import com.delic.web.domain.login.LoginCustomerVo;
import com.delic.web.service.*;
import com.delic.zwds.ZwRequest;
import com.delic.zwds.ZwService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;
import java.util.Objects;


@RestController
@RequestMapping("/api/customer")
public class CustomerController extends CustomerBaseController {

    @Autowired
    private CustomerService customerService;
    @Autowired
    private CustomerChartService customerChartService;
    @Autowired
    private CustomerReportService customerReportService;
    @Autowired
    private ChatSessionService chatSessionService;
    @Autowired
    private ChatMessageService chatMessageService;
    @Autowired
    private ZwService zwService;

    @GetMapping("/info")
    public AjaxCustomerResult getInfo() {
        Customer customer = customerService.selectCustomerByCustomerId(CustomerSecurityUtils.getUserId());
        if (customer == null) {
            throw new ServiceException("用户不存在");
        }
        CustomerInfoDto result = new CustomerInfoDto();
        BeanUtils.copyProperties(customer, result);
        return success(result);
    }

    @PostMapping("/update")
    public AjaxCustomerResult updateCustomer(@RequestBody @Validated CustomerUpdateDto customerUpdateDto) {
        return success(customerService.updateCustomer(customerUpdateDto));
    }

    /**
     * 获取紫薇斗数数据
     */
    @PostMapping("/chart/bySolar")
    public AjaxCustomerResult getInfo(@RequestBody @Validated ZwRequest zwRequest) throws ParseException {
        if (!Objects.equals(zwRequest.getGender(), "男") && !Objects.equals(zwRequest.getGender(), "女")) {
            return error("性别只能为男或女");
        }
        return success(zwService.bySolar(zwRequest));
    }

    @PostMapping("/chart/submit")
    public AjaxCustomerResult chartSubmit(@RequestBody @Validated CustomerChartSubmitDto chartSubmitDto) {
        chartSubmitDto.setCustomerId(CustomerSecurityUtils.getUserId());
        return success(customerChartService.chartSubmit(chartSubmitDto));
    }

    @GetMapping("/chart/info")
    public AjaxCustomerResult chartInfo() {
        CustomerChartSubmitDto result = null;
        CustomerChart customerChart = customerChartService.selectInfoByCustomerId(
                CustomerSecurityUtils.getUserId());
        if (customerChart != null) {
            result = new CustomerChartSubmitDto();
            result.setCustomerId(customerChart.getCustomerId());
            result.setSolarDate(customerChart.getSolarDate());
            result.setGender(customerChart.getSex() == 1 ? "男" : "女");
            result.setTimeIndex(customerChart.getTimePeriod());
            result.setMbti(customerChart.getMbti());
            result.setZwJson(customerChart.getZwJson());
        }
        return success(result);
    }

    @PostMapping("/report/submit")
    public AjaxCustomerResult reportSubmit(@RequestBody @Validated CustomerReportSubmitDto chartSubmitDto) {
        // 分享次数大于等于5，则允许保存
        Customer customer = customerService.selectCustomerByCustomerId(CustomerSecurityUtils.getUserId());
        if (customer == null) {
            throw new ServiceException("用户不存在，请联系管理员");
        }
        if (customer.getShareNum() == null || customer.getShareNum() < 5) {
            throw new ServiceException("分享次数不足，请稍后再试");
        }
        chartSubmitDto.setCustomerId(CustomerSecurityUtils.getUserId());
        return success(customerReportService.reportSubmit(chartSubmitDto));
    }

    @GetMapping("/report/info")
    public AjaxCustomerResult reportInfo() {
        CustomerReportSubmitDto result = null;
        CustomerReport customerReport = customerReportService.selectInfoByCustomerId(
                CustomerSecurityUtils.getUserId());
        if (customerReport != null) {
            result = new CustomerReportSubmitDto();
            result.setCustomerId(customerReport.getCustomerId());
            result.setSolarDate(customerReport.getSolarDate());
            result.setGender(customerReport.getSex() == 1 ? "男" : "女");
            result.setTimeIndex(customerReport.getTimePeriod());
            result.setMbti(customerReport.getMbti());
            result.setZwReport(customerReport.getZwReport());
        }
        return success(result);
    }


    @GetMapping("/chat/session/list")
    public AjaxCustomerResult chatSessionList() {
        return success(chatSessionService.selectList(CustomerSecurityUtils.getUserId()));
    }

    @PostMapping("/chat/session/delete")
    public AjaxCustomerResult chatSessionDelete(@RequestBody List<Long> ids) {
        return success(chatSessionService.deleteByIds(CustomerSecurityUtils.getUserId(), ids));
    }

    @GetMapping("/chat/message/page")
    public TableDataInfo chatMessagePage(@RequestParam Long sessionId) {
        startPage();
        List<ChatMessage> list = chatMessageService.selectList(CustomerSecurityUtils.getUserId(), sessionId);
        return getDataTable(list);
    }

}
