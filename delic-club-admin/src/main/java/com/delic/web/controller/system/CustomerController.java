package com.delic.web.controller.system;

import java.util.List;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.delic.common.annotation.Log;
import com.delic.common.enums.BusinessType;
import com.delic.system.domain.Customer;
import com.delic.system.service.ICustomerService;
import com.delic.common.core.controller.BaseController;
import com.delic.common.core.domain.AjaxResult;
import com.delic.common.utils.poi.ExcelUtil;
import com.delic.common.core.page.TableDataInfo;

/**
 * api-客户信息Controller
 *
 * @author delic
 * @date 2025-05-17
 */
@Controller
@RequestMapping("/system/customer")
public class CustomerController extends BaseController {
    private String prefix = "system/customer";

    @Autowired
    private ICustomerService customerService;

    @RequiresPermissions("system:customer:view")
    @GetMapping()
    public String customer() {
        return prefix + "/customer";
    }

    /**
     * 查询api-客户信息列表
     */
    @RequiresPermissions("system:customer:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(Customer customer) {
        startPage();
        List<Customer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    /**
     * 导出api-客户信息列表
     */
    @RequiresPermissions("system:customer:export")
    @Log(title = "api-客户信息" , businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(Customer customer) {
        List<Customer> list = customerService.selectCustomerList(customer);
        ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
        return util.exportExcel(list, "客户信息数据");
    }

    /**
     * 新增api-客户信息
     */
    @RequiresPermissions("system:customer:add")
    @GetMapping("/add")
    public String add() {
        return prefix + "/add";
    }

    /**
     * 新增保存api-客户信息
     */
    @RequiresPermissions("system:customer:add")
    @Log(title = "api-客户信息" , businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(Customer customer) {
        return toAjax(customerService.insertCustomer(customer));
    }

    /**
     * 修改api-客户信息
     */
    @RequiresPermissions("system:customer:edit")
    @GetMapping("/edit/{customerId}")
    public String edit(@PathVariable("customerId") Long customerId, ModelMap mmap) {
        Customer customer = customerService.selectCustomerByCustomerId(customerId);
        mmap.put("customer" , customer);
        return prefix + "/edit";
    }

    /**
     * 修改保存api-客户信息
     */
    @RequiresPermissions("system:customer:edit")
    @Log(title = "客户信息" , businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(Customer customer) {
        return toAjax(customerService.updateCustomer(customer));
    }

    /**
     * 删除api-客户信息
     */
    @RequiresPermissions("system:customer:remove")
    @Log(title = "客户信息" , businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(String ids) {
        return toAjax(customerService.deleteCustomerByCustomerIds(ids));
    }
}
