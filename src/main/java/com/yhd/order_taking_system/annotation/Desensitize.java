package com.yhd.order_taking_system.annotation;


import java.lang.annotation.*;

/**
 * 标记方法返回值需要脱敏
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Desensitize {
}
