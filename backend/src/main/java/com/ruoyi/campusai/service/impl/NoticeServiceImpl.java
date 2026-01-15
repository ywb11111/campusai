package com.ruoyi.campusai.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.campusai.mapper.NoticeMapper;
import com.ruoyi.campusai.domain.Notice;
import com.ruoyi.campusai.service.INoticeService;
import com.ruoyi.common.core.text.Convert;

/**
 * 公告栏Service业务层处理
 * 
 * @author Shawn
 * @date 2025-11-19
 */
@Service
public class NoticeServiceImpl implements INoticeService 
{
    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 查询公告栏
     * 
     * @param id 公告栏主键
     * @return 公告栏
     */
    @Override
    public Notice selectNoticeById(String id)
    {
        return noticeMapper.selectNoticeById(id);
    }

    /**
     * 查询公告栏列表
     * 
     * @param notice 公告栏
     * @return 公告栏
     */
    @Override
    public List<Notice> selectNoticeList(Notice notice)
    {
        return noticeMapper.selectNoticeList(notice);
    }

    /**
     * 新增公告栏
     * 
     * @param notice 公告栏
     * @return 结果
     */
    @Override
    public int insertNotice(Notice notice)
    {
        notice.setCreateTime(DateUtils.getNowDate());
        return noticeMapper.insertNotice(notice);
    }

    /**
     * 修改公告栏
     * 
     * @param notice 公告栏
     * @return 结果
     */
    @Override
    public int updateNotice(Notice notice)
    {
        return noticeMapper.updateNotice(notice);
    }

    /**
     * 批量删除公告栏
     * 
     * @param ids 需要删除的公告栏主键
     * @return 结果
     */
    @Override
    public int deleteNoticeByIds(String ids)
    {
        return noticeMapper.deleteNoticeByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除公告栏信息
     * 
     * @param id 公告栏主键
     * @return 结果
     */
    @Override
    public int deleteNoticeById(String id)
    {
        return noticeMapper.deleteNoticeById(id);
    }
}
