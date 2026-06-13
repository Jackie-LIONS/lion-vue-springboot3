package com.lion.messagecenter.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.lion.messagecenter.domain.McCenterMessage;

/**
 * 站内消息 Mapper
 *
 * @author ruoyi
 */
public interface McCenterMessageMapper
{
    List<McCenterMessage> selectMessageList(@Param("message") McCenterMessage message, @Param("receiverId") Long receiverId);

    McCenterMessage selectMessageById(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);

    List<McCenterMessage> selectTopMessageList(@Param("receiverId") Long receiverId, @Param("limit") int limit);

    List<Map<String, Object>> selectUnreadCountByModule(@Param("receiverId") Long receiverId);

    int insertMessageBatch(@Param("list") List<McCenterMessage> list);

    int updateMessageReadFlag(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);

    int updateAllMessageReadFlag(@Param("receiverId") Long receiverId, @Param("moduleType") String moduleType);

    int updateMessageDeleteFlag(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);

    int deleteMessageByIds(@Param("messageIds") Long[] messageIds, @Param("receiverId") Long receiverId);
}
