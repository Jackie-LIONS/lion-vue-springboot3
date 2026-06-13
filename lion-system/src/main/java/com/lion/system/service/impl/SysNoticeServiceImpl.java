package com.lion.system.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lion.common.core.domain.entity.SysUser;
import com.lion.common.utils.StringUtils;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.service.MessageSendService;
import com.lion.system.domain.SysNotice;
import com.lion.system.mapper.SysNoticeMapper;
import com.lion.system.mapper.SysUserMapper;
import com.lion.system.service.ISysNoticeService;

/**
 * 公告 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class SysNoticeServiceImpl implements ISysNoticeService
{
    private static final String NOTICE_STATUS_NORMAL = "0";
    private static final String MODULE_TYPE = "notice";
    private static final String SUB_MODULE_TYPE = "publish";
    private static final String JUMP_URL = "/system/notice";
    private static final String NOTICE_TITLE = "公告发布提醒";

    private final SysNoticeMapper noticeMapper;

    private final SysUserMapper userMapper;

    private final MessageSendService messageSendService;

    public SysNoticeServiceImpl(SysNoticeMapper noticeMapper, SysUserMapper userMapper, MessageSendService messageSendService)
    {
        this.noticeMapper = noticeMapper;
        this.userMapper = userMapper;
        this.messageSendService = messageSendService;
    }

    /**
     * 查询公告信息
     * 
     * @param noticeId 公告ID
     * @return 公告信息
     */
    @Override
    public SysNotice selectNoticeById(Long noticeId)
    {
        return noticeMapper.selectNoticeById(noticeId);
    }

    /**
     * 查询公告列表
     * 
     * @param notice 公告信息
     * @return 公告集合
     */
    @Override
    public List<SysNotice> selectNoticeList(SysNotice notice)
    {
        return noticeMapper.selectNoticeList(notice);
    }

    /**
     * 新增公告
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNotice(SysNotice notice)
    {
        int rows = noticeMapper.insertNotice(notice);
        if (rows > 0 && shouldPublishAfterInsert(notice))
        {
            publishNoticeReleased(notice);
        }
        return rows;
    }

    /**
     * 修改公告
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNotice(SysNotice notice)
    {
        SysNotice original = noticeMapper.selectNoticeById(notice.getNoticeId());
        int rows = noticeMapper.updateNotice(notice);
        if (rows > 0 && shouldPublishAfterUpdate(original, notice))
        {
            publishNoticeReleased(notice);
        }
        return rows;
    }

    /**
     * 删除公告对象
     * 
     * @param noticeId 公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeById(Long noticeId)
    {
        return noticeMapper.deleteNoticeById(noticeId);
    }

    /**
     * 批量删除公告信息
     * 
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    @Override
    public int deleteNoticeByIds(Long[] noticeIds)
    {
        return noticeMapper.deleteNoticeByIds(noticeIds);
    }

    /**
     * 新增时只有“直接发布为正常状态”的公告才需要触发通知。
     * 如果新增就是关闭状态，则说明公告还没真正发布，不应打扰用户。
     */
    private boolean shouldPublishAfterInsert(SysNotice notice)
    {
        return notice != null && isNormalStatus(notice.getStatus());
    }

    /**
     * 修改时只有“从非正常状态切换到正常状态”才视为一次新的发布动作。
     * 这样可以避免编辑已发布公告时反复给全体用户推送重复提醒。
     */
    private boolean shouldPublishAfterUpdate(SysNotice original, SysNotice current)
    {
        return original != null
            && current != null
            && !isNormalStatus(original.getStatus())
            && isNormalStatus(current.getStatus());
    }

    private boolean isNormalStatus(String status)
    {
        return StringUtils.equals(NOTICE_STATUS_NORMAL, status);
    }

    /**
     * 统一消息写法直接收口在业务代码里。
     * 这样公告模块以后要推广到其他业务时，大家都可以按同一模式直接写：
     * 保存业务数据 -> 判断触发时机 -> messageSendService.builder().center(...).send()
     */
    private void publishNoticeReleased(SysNotice notice)
    {
        List<Long> receiverIds = selectActiveReceiverIds();
        if (receiverIds.isEmpty())
        {
            return;
        }

        String jumpParam = "{\"noticeId\":\"" + notice.getNoticeId() + "\"}";
        String content = buildContent(notice);

        messageSendService.builder()
            .center(CenterMessage.builder(MODULE_TYPE, SUB_MODULE_TYPE)
                .setReferenceId(String.valueOf(notice.getNoticeId()))
                .setParam(NOTICE_TITLE, content)
                .setJump("h5", JUMP_URL, jumpParam)
                .setReceiverIds(receiverIds.toArray(Long[]::new))
                .build())
            .send();
    }

    /**
     * 当前公告示例默认给全部启用且未删除的用户发站内提醒。
     * 后续如果要改成按角色、部门或指定用户发送，只需要替换这里的筛选逻辑。
     */
    private List<Long> selectActiveReceiverIds()
    {
        SysUser query = new SysUser();
        query.setStatus(NOTICE_STATUS_NORMAL);
        return userMapper.selectUserList(query).stream()
            .map(SysUser::getUserId)
            .filter(id -> id != null)
            .distinct()
            .collect(Collectors.toList());
    }

    private String buildContent(SysNotice notice)
    {
        String noticeTitle = StringUtils.defaultIfEmpty(notice.getNoticeTitle(), "新公告");
        return "系统发布了新公告【" + noticeTitle + "】，请及时查看。";
    }
}
