//package com.delic.web.core;
//
//
//import com.delic.common.utils.StringUtils;
//import com.delic.system.domain.customer.CustomerOrderValidDto;
//import com.delic.system.mapper.CustomerOrderMapper;
//import com.delic.system.service.ICustomerOrderService;
//import com.delic.system.service.ISysConfigService;
//import lombok.extern.java.Log;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.scheduling.annotation.Scheduled;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Log
//@Configuration
//public class JobService {
//
////    @Autowired
////    private ICustomerOrderService customerOrderService;
//
//    @Autowired
//    private CustomerOrderMapper customerOrderMapper;
//
//    @Autowired
//    private ISysConfigService sysConfigService;
//
//
//    @Scheduled(initialDelay = 10000, fixedRate = 60000)
//    public void core() throws InterruptedException {
//        boolean flag = true;
//        List<CustomerOrderValidDto> validList = null;
//        Integer timeLimit = 1440;
//        String taskTime = sysConfigService.selectConfigByKey("sys.task.time");
//        if (!StringUtils.isBlank(taskTime)) {
//            timeLimit = Integer.parseInt(taskTime);
//        }
//        int num = 0;
//        while (flag) {
//            validList = customerOrderMapper.validList(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), timeLimit);
//            if (null == validList || validList.isEmpty()) {
//                flag = false;
//            } else {
//                num += validList.size();
//                log.info("Number of tasks completed：" + validList.size());
//                List<Integer> ids = validList.stream().map(CustomerOrderValidDto::getId).collect(Collectors.toList());
//                customerOrderMapper.batchUpdateStatus(ids);
//            }
//            if (num > 500) {
//                flag = false;
//            }
//        }
//    }
//
////    @Scheduled(initialDelay = 10000, fixedRate = 60000)
////    public void core() throws InterruptedException {
////        boolean flag = true;
////        List<CustomerOrderValidDto> validList = null;
////        Integer timeLimit = 240;
////        String taskTime = sysConfigService.selectConfigByKey("sys.task.time");
////        if (!StringUtils.isBlank(taskTime)) {
////            timeLimit = Integer.parseInt(taskTime);
////        }
////        while (flag) {
////            validList = customerOrderMapper.validList(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME), timeLimit);
////            if (null == validList || validList.isEmpty()) {
////                flag = false;
////            } else {
////                log.info("Number of tasks completed：" + validList.size());
////                Map<Integer, List<Integer>> orderMap = validList.stream().collect(Collectors.groupingBy(CustomerOrderValidDto::getCustomerId,
////                        Collectors.mapping(CustomerOrderValidDto::getId, Collectors.toList())));
////                for (Integer key : orderMap.keySet()) {
////                    customerOrderService.orderEarningHandle(key, orderMap.get(key));
////                }
////            }
////        }
////    }
//}
