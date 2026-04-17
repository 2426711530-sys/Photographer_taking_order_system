package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.ChatConversation;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ConversationMapper {

    @Select("select id, conversation_id as conversationId, user1, user2, create_time as createTime " +
            "from conversation where conversation_id = #{conversationId} limit 1")
    ChatConversation findByConversationId(String conversationId);

    @Select("select id, conversation_id as conversationId, user1, user2, create_time as createTime " +
            "from conversation where user1 = #{user1} and user2 = #{user2} limit 1")
    ChatConversation findByUsers(@Param("user1") Long user1, @Param("user2") Long user2);

    @Select("select id, conversation_id as conversationId, user1, user2, create_time as createTime " +
            "from conversation where user1 = #{userId} or user2 = #{userId} order by create_time desc")
    List<ChatConversation> listByUserId(Long userId);

    @Insert("insert into conversation (conversation_id, user1, user2, create_time) " +
            "values (#{conversationId}, #{user1}, #{user2}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatConversation conversation);
}
