package com.lion.messagecenter.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lion.common.utils.StringUtils;
import com.lion.messagecenter.domain.McCenterMessage;
import com.lion.messagecenter.mapper.McCenterMessageMapper;
import com.lion.messagecenter.model.CenterMessage;
import com.lion.messagecenter.service.McCenterMessageService;

/**
 * 站内消息服务实现
 *
 * @author ruoyi
 */
@Service
public class McCenterMessageServiceImpl implements McCenterMessageService
{
    private static final String FLAG_Y = "Y";

    private static final String FLAG_N = "N";

    private final McCenterMessageMapper centerMessageMapper;

    public McCenterMessageServiceImpl(McCenterMessageMapper centerMessageMapper)
    {
        this.centerMessageMapper = centerMessageMapper;
    }

    @Override
    public List<McCenterMessage> selectMessageList(McCenterMessage message, Long receiverId)
    {
        return centerMessageMapper.selectMessageList(message, receiverId);
    }

    @Override
    public McCenterMessage selectMessageById(Long messageId, Long receiverId)
    {
        return centerMessageMapper.selectMessageById(messageId, receiverId);
    }

    @Override
    public List<McCenterMessage> selectTopMessageList(Long receiverId, int limit)
    {
        return centerMessageMapper.selectTopMessageList(receiverId, limit);
    }

    @Override
    public Map<String, Long> selectUnreadCount(Long receiverId)
    {
        List<Map<String, Object>> rows = centerMessageMapper.selectUnreadCountByModule(receiverId);
        Map<String, Long> result = new LinkedHashMap<>();
        long total = 0L;
        for (Map<String, Object> row : rows)
        {
            String moduleType = String.valueOf(row.get("moduleType"));
            Long count = Long.valueOf(String.valueOf(row.get("count")));
            result.put(moduleType, count);
            total += count;
        }
        result.put("total", total);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int readMessage(Long messageId, Long receiverId)
    {
        return centerMessageMapper.updateMessageReadFlag(messageId, receiverId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int readAllMessage(Long receiverId, String moduleType)
    {
        return centerMessageMapper.updateAllMessageReadFlag(receiverId, moduleType);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int ignoreMessage(Long messageId, Long receiverId)
    {
        return centerMessageMapper.updateMessageDeleteFlag(messageId, receiverId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int deleteMessageByIds(Long[] messageIds, Long receiverId)
    {
        if (messageIds == null || messageIds.length == 0)
        {
            return 0;
        }
        return centerMessageMapper.deleteMessageByIds(messageIds, receiverId);
    }

    /**
     * 站内消息落库
     *
     * <p>这一层对应 qnyz 的“消息中心 handler 落库逻辑”：
     * 1. MQ 监听器收到中心消息模板；
     * 2. service 按接收人逐条展开成独立消息记录；
     * 3. 统一批量写入数据库，保证每个接收人都有自己独立的状态。</p>
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int saveCenterMessage(CenterMessage centerMessage)
    {
        if (centerMessage == null || centerMessage.getClientList() == null || centerMessage.getClientList().isEmpty())
        {
            return 0;
        }

        Date now = new Date();
        List<McCenterMessage> list = new ArrayList<>();
        for (String client : centerMessage.getClientList())
        {
            if (StringUtils.isEmpty(client))
            {
                continue;
            }
            McCenterMessage message = new McCenterMessage();
            message.setModuleType(centerMessage.getModuleType());
            message.setSubModuleType(centerMessage.getSubModuleType());
            message.setReferenceId(centerMessage.getReferenceId());
            message.setTitle(centerMessage.getTitle());
            message.setContent(centerMessage.getContent());
            message.setSenderId(centerMessage.getSenderId());
            message.setSenderName(centerMessage.getSenderName());
            message.setReceiverId(Long.valueOf(client));
            message.setJumpType(centerMessage.getJumpType());
            message.setJumpUrl(centerMessage.getJumpUrl());
            message.setJumpParam(centerMessage.getJumpParam());
            message.setSendTime(now);
            message.setReadFlag(FLAG_N);
            message.setDeleteFlag(FLAG_N);
            list.add(message);
        }
        if (list.isEmpty())
        {
            return 0;
        }
        return centerMessageMapper.insertMessageBatch(list);
    }
}
