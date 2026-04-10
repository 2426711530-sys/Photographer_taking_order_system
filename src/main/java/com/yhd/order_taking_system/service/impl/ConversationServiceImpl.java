package com.yhd.order_taking_system.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.vo.ConversationVo;
import com.yhd.order_taking_system.service.ConversationService;
import com.yhd.order_taking_system.utils.StaticUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
public class ConversationServiceImpl implements ConversationService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private UserMapper userMapper;

    @Override
    public String createConversation(Long userId, Long photographerId, String orderNo) {
        String convId = UUID.randomUUID().toString();
        Map<String, Object> conv = new HashMap<>();
        conv.put("conversationId", convId);
        conv.put("userId", userId);
        conv.put("photographerId", photographerId);
        conv.put("orderNo", orderNo);

        String value;
        try {
            value = objectMapper.writeValueAsString(conv);
        } catch (Exception e) {
            value = conv.toString();
        }
        //在双方第一次产生聊天关系时创建对话，并将该对话加入双方的聊天列表
        //如果要查询就直接进行set 里存的id 检索value值
        String userKey = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + userId;
        String photographerKey = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + photographerId;
        stringRedisTemplate.opsForSet().add(userKey, value);
        stringRedisTemplate.opsForSet().add(photographerKey, value);

        return convId;
    }

    @Override
    public List<ConversationVo> list(Long userId) {
        String key = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + userId; //拿到当前用户redis中的roomList{"userIdA":6,"conversationId":"pair_6_6","userIdB":6}
        Set<String> members = stringRedisTemplate.opsForSet().members(key);//拿到这些聊天室的标记方便去redis中查找这个聊天室

        ArrayList<ConversationVo> result = new ArrayList<>();
        if (members == null || members.isEmpty()) {
            return null;//查出来为空
        }
        for (String m : members) {//遍历该用户的聊天室
            try {
                if (m == null) {
                    continue;
                }
                ConversationVo conversationVo = new ConversationVo();
                Map conv = objectMapper.readValue(m, Map.class);//将之前塞进去的map解析出来
                String convId = (String) conv.get("conversationId");
                conversationVo.setConversationId(convId);
                String[] parts = convId.split("_");
                Long firstUserId = Long.parseLong(parts[1]);
                Long secondUserId = Long.parseLong(parts[2]);
                Long targetUserId = firstUserId.equals(userId) ? secondUserId : firstUserId;

                conversationVo.setNickName(userMapper.getNickNameById(targetUserId));//将对方的微信昵称返回显示到前端
                conversationVo.setPartnerUserId(targetUserId);
                conversationVo.setAvatar(userMapper.getWxAvatar(targetUserId));
                //拿到最后一条消息从conversationId做成的map里
                String lastMessageString = stringRedisTemplate.opsForList()
                        .index(StaticUtil.CHAT_MESSAGES_KEY_PREFIX + convId, -1);

                Map<String, Object> msg = objectMapper.readValue(lastMessageString, Map.class);

                Number timestampNum = (Number) msg.get("timestamp");
                long timestampMillis = timestampNum.longValue();

                LocalDateTime lastTime = Instant.ofEpochMilli(timestampMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                String content = (String) msg.get("content");
                //判断消息的类型，如果是图片消息就说成是图片，图片消息都是这样：content":"https://yhd-big-event.oss-cn-beijing.aliyuncs.com/chatd2cc0ac3183549509437e1e2f7fde55e.jpg"
                if (content.startsWith("https://yhd-big-event.oss-cn-beijing.aliyuncs.com/")){
                    conversationVo.setLastMessage("[图片]");
                }else{
                    if(content.length() > 17){
                        conversationVo.setLastMessage(content.substring(0, 17) + "...");
                    }else{
                        conversationVo.setLastMessage(content);
                    }
                }
                conversationVo.setLastTime(lastTime);
                result.add(conversationVo);
            } catch (Exception e) {
                // 尝试解析失败时返回原字符串
                Map<String, Object> conv = new HashMap<>();
                conv.put("raw", m);
                result.add(new ConversationVo());
            }
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getMessages(String conversationId, int limit) {
        String key = StaticUtil.CHAT_MESSAGES_KEY_PREFIX + conversationId;
        long size = stringRedisTemplate.opsForList().size(key) == null ? 0 : stringRedisTemplate.opsForList().size(key);
        long start = Math.max(0, size - limit);
        List<String> items = stringRedisTemplate.opsForList().range(key, start, size - 1);
        ArrayList<Map<String, Object>> result = new ArrayList<>();
        if (items == null) {
            return result;
        }
        for (String s : items) {
            try {
                Map<String, Object> msg = objectMapper.readValue(s, Map.class);
                result.add(msg);

            } catch (Exception e) {
                Map<String, Object> msg = new HashMap<>();
                msg.put("raw", s);
                result.add(msg);
            }
        }
        return result;
    }

    @Override
    public String getOrCreateConversation(Long userA, Long userB) {
        Long min = Math.min(userA, userB);
        Long max = Math.max(userA, userB);
        String convId = "pair_" + min + "_" + max;//拼写set的value
        Map<String, Object> conv = new HashMap<>();
        conv.put("conversationId", convId);
        conv.put("userIdA", min);
        conv.put("userIdB", max);
        String value;
        try {
            value = objectMapper.writeValueAsString(conv);
        } catch (Exception e) {
            value = conv.toString();
        }
        String keyA = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + userA;
        String keyB = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + userB;
        //放入set集合
        Long add = stringRedisTemplate.opsForSet().add(keyA, value);
        Long add1 = stringRedisTemplate.opsForSet().add(keyB, value);//将两人的会话记录放入redis方便查询
        if(add > 0 && add1 > 0){
            //说明添加成功也就是还不存在这个value
            stringRedisTemplate.opsForList().leftPush(StaticUtil.CHAT_MESSAGES_KEY_PREFIX+convId, "新建会话");//从左边塞进去第一条数据
        }
        return convId;
    }

    @Override
    public void appendMessage(String conversationId, Map<String, Object> message) {
        String key = StaticUtil.CHAT_MESSAGES_KEY_PREFIX + conversationId;
        String value;
        try {
            value = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            value = message.toString();
        }
        stringRedisTemplate.opsForList().rightPush(key, value);
    }
}