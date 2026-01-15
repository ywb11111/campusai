package com.ruoyi.campusai.service;

import java.util.List;
import com.ruoyi.campusai.domain.Notice;

/**
 * 公告栏Service接口
 * 
 * @author Shawn
 * @date 2025-11-19
 */
public interface INoticeService 
{
    /**
     * 查询公告栏
     * 
     * @param id 公告栏主键
     * @return 公告栏
     */
    public Notice selectNoticeById(String id);

    /**
     * 查询公告栏列表
     * 
     * @param notice 公告栏
     * @return 公告栏集合
     */
    public List<Notice> selectNoticeList(Notice notice);

    /**
     * 新增公告栏
     * 
     * @param notice 公告栏
     * @return 结果
     */
    public int insertNotice(Notice notice);

    /**
     * 修改公告栏
     * 
     * @param notice 公告栏
     * @return 结果
     */
    public int updateNotice(Notice notice);

    /**
     * 批量删除公告栏
     * 
     * @param ids 需要删除的公告栏主键集合
     * @return 结果
     */
    public int deleteNoticeByIds(String ids);

    /**
     * 删除公告栏信息
     * 
     * @param id 公告栏主键
     * @return 结果
     */
    public int deleteNoticeById(String id);
}
