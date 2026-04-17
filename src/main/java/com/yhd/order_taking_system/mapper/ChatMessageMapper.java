package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.ChatMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    @Insert("insert into chat_message (conversation_id, sender_id, receiver_id, message_type, content, timestamp) " +
            "values (#{conversationId}, #{senderId}, #{receiverId}, #{messageType}, #{content}, #{timestamp})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMessage message);

    @Select("select id, conversation_id as conversationId, sender_id as senderId, receiver_id as receiverId, " +
            "message_type as messageType, content, timestamp from chat_message " +
            "where conversation_id = #{conversationId} order by timestamp desc limit #{limit}")
    List<ChatMessage> findRecentByConversationId(@Param("conversationId") String conversationId, @Param("limit") int limit);

    @Select("select id, conversation_id as conversationId, sender_id as senderId, receiver_id as receiverId, " +
            "message_type as messageType, content, timestamp from chat_message " +
            "where conversation_id = #{conversationId} order by timestamp desc limit 1")
    ChatMessage findLastByConversationId(String conversationId);
}
