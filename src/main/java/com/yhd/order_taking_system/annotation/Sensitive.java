package com.yhd.order_taking_system.annotation;

import com.yhd.order_taking_system.utils.DesensitizeType;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sensitive {
    DesensitizeType value() default DesensitizeType.DEFAULT;
}
