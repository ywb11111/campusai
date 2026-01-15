package com.ruoyi.campusai.controller;

import java.util.List;

import com.ruoyi.campusai.service.RabbitSendService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.campusai.domain.Notice;
import com.ruoyi.campusai.service.INoticeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 公告栏Controller
 * 
 * @author Shawn
 * @date 2025-11-19
 */
@Controller
@RequestMapping("/campusai/notice")
public class NoticeController extends BaseController
{
    private String prefix = "campusai/notice";

    @Autowired
    private INoticeService noticeService;
    @Autowired
    private RabbitSendService rabbitSendService;

    @RequiresPermissions("campusai:notice:view")
    @GetMapping()
    public String notice()
    {
        return prefix + "/notice";
    }

    /**
     * 查询公告栏列表
     */
    @RequiresPermissions("campusai:notice:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(Notice notice)
    {
        startPage();
        List<Notice> list = noticeService.selectNoticeList(notice);
        return getDataTable(list);
    }

    /**
     * 导出公告栏列表
     */
    @RequiresPermissions("campusai:notice:export")
    @Log(title = "公告栏", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(Notice notice)
    {
        List<Notice> list = noticeService.selectNoticeList(notice);
        ExcelUtil<Notice> util = new ExcelUtil<Notice>(Notice.class);
        return util.exportExcel(list, "公告栏数据");
    }

    /**
     * 新增公告栏
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存公告栏
     */
    @RequiresPermissions("campusai:notice:add")
    @Log(title = "公告栏", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(Notice notice)
    {
        int result = noticeService.insertNotice(notice);
        if(result>0){
            rabbitSendService.sendAddNotice(notice.getId());
        }
        return toAjax(result);
    }

    /**
     * 修改公告栏
     */
    @RequiresPermissions("campusai:notice:edit")
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") String id, ModelMap mmap)
    {
        Notice notice = noticeService.selectNoticeById(id);
        mmap.put("notice", notice);
        return prefix + "/edit";
    }

    /**
     * 修改保存公告栏
     */
    @RequiresPermissions("campusai:notice:edit")
    @Log(title = "公告栏", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(Notice notice)
    {
        int result = noticeService.updateNotice(notice);
        if(result>0){
            rabbitSendService.sendUpdateNotice(notice.getId());
        }
        return toAjax(result);
    }

    /**
     * 删除公告栏
     */
    @RequiresPermissions("campusai:notice:remove")
    @Log(title = "公告栏", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        int result = noticeService.deleteNoticeByIds(ids);
        if(result>0){
            rabbitSendService.sendDeleteNotice(ids);
        }
        return toAjax(result);
    }
}
