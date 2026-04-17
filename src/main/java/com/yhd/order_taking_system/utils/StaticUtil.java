package com.yhd.order_taking_system.utils;
//此类用于存放枚举静态变量1.帖子，2.评论，3.套餐图片，4.审核图片 , 5.套餐封面图片
//审核状态：0=待审核，1=通过，2=拒绝（同步到帖子和所有图片）
//状态：0=草稿，1=上架，2=下架
//* 订单状态：0=待支付，1=已支付，2=服务中，3=已完成，4=已取消，5=退款中，6=已退款
//帖子状态：0=草稿，1=待审核，2=已发布，3=已下架

public class  StaticUtil {
        public static final int RELATED_STYLE_POST = 1;
        public static final int RELATED_STYLE_COMMENT = 2;
        public static final int RELATED_STYLE_PACKAGE = 3;
        public static final int RELATED_STYLE_AUDIT = 4;
        public static final int RELATED_STYLE_PACKAGE_COVER = 5;
        public static final int AUDIT_STATUS_WAIT = 0;
        public static final int AUDIT_STATUS_PASS = 1;
        public static final int AUDIT_STATUS_REJECT = 2;
        public static final int PACKAGE_STATUS_DRAFT = 0;
        public static final int PACKAGE_STATUS_ONLINE = 1;
        public static final int PACKAGE_STATUS_OFFLINE = 2;

        public static final byte IMAGE_STATUS_WAIT = 0 ;
        public static final byte IMAGE_STATUS_PASS = 1 ;
        public static final byte IMAGE_STATUS_REJECT = 2 ;

        public static final int ORDER_STATUS_WAIT_PAY = 0;
        public static final int ORDER_STATUS_PAID = 1;
        public static final int ORDER_STATUS_SERVICE = 2;
        public static final int ORDER_STATUS_FINISHED = 3;
        public static final int ORDER_STATUS_CANCELED = 4;
        public static final int ORDER_STATUS_REFUNDING = 5;
        public static final int ORDER_STATUS_REFUNDED = 6;
        public static final int POST_STATUS_DRAFT = 0;
        public static final int POST_STATUS_WAIT_AUDIT = 1;
        public static final int POST_STATUS_PUBLISHED = 2;
        public static final int POST_STATUS_OFFLINE = 3;
        //图片来源类型（1.帖子，2.评论，3.套餐图片，4.审核图片 , 5.套餐封面图片,6.帖子封面图片）
        public static final int IMAGE_RELATED_STYLE_POST = 1;
        public static final int IMAGE_RELATED_STYLE_COMMENT = 2;
        public static final int IMAGE_RELATED_STYLE_PACKAGE = 3;
        public static final int IMAGE_RELATED_STYLE_AUDIT = 4;
        public static final int IMAGE_RELATED_STYLE_PACKAGE_COVER = 5;
        public static final int IMAGE_RELATED_STYLE_POST_COVER = 6;
        //redis key命名
        //token key
        public static final String CLIENT_REDIS_KET_REFRESH_TOKEN = "client:refreshToken:userId:";//客户端redis refreshToken
        public static final String CLIENT_REDIS_KEY_ACCESS_TOKEN = "client:accessToken:userId:";//客户端redis accessToken
        public static final String SYSTEM_REDIS_KET_REFRESH_TOKEN = "system:refreshToken:systemId:";//管理端redis refreshToken
        public static final String SYSTEM_REDIS_KEY_ACCESS_TOKEN = "system:accessToken:systemId:";//管理端redis accessToken
        public static final String CLIENT_REDIS_KEY_HASH_DEVICE_INFO = "client:deviceInfo:userId:";
        //业务key
        //获取客户端的帖子缓存，缓存需要知道优先级，和帖子粗略内容，使用list吧，
        public static final String CLIENT_USER_LOCATION_KEY = "geo:user:location";

        public static final String CHAT_CONVERSATION_KEY_PREFIX = "chat:roomList:user:id";
        public static final String CHAT_MESSAGES_KEY_PREFIX = "chat:room:id:";
        public static final String CHAT_CONV_SUMMARY_KEY_PREFIX = "chat:conv:summary:";
        public static final String CHAT_CONV_LAST_KEY_PREFIX = "chat:conv:last:";
        public static final String CHAT_CONV_RECENT_KEY_PREFIX = "chat:conv:recent:";
        public static final String CHAT_UNREAD_KEY_PREFIX = "chat:unread:";
}
