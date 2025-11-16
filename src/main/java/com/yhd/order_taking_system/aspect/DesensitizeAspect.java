package com.yhd.order_taking_system.aspect;

import com.yhd.order_taking_system.annotation.Sensitive;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.utils.DesensitizationUtil;
import com.yhd.order_taking_system.utils.DesensitizeType;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.List;

@Component
@Aspect
public class DesensitizeAspect {
    //1.拿到切点也就是上面携带了这个注解的就是需要加密的目标
    @Around("@annotation(com.yhd.order_taking_system.annotation.Desensitize)")
    public Object doDesensitize(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();//只要这个注解方法使用就会触发拿到这个方法的结果进行处理
        return processResult(result);//将原来的return处理以后再返回
    }
    //拿到注解标记的方法以后执行方法得到返回值object类
    private Object processResult(Object result) {
        if (result == null) return null;

        if (result instanceof List<?> list) {
            list.forEach(this::processObject);
        } else if (result instanceof PageResult<?> pageResult) {
            List<?> list = pageResult.getList();//list中会带有uservo进行processobject操作
            list.forEach(this::processObject);
        } else {
            processObject(result);
        }

        return result;
    }
    private void processObject(Object obj) {
        if (obj == null) return;

        for (Field field : obj.getClass().getDeclaredFields()) {//使用反射拿到userVo所有修饰的元素
            Sensitive annotation = field.getAnnotation(Sensitive.class);//判断注解是否是想要的类
            if (annotation == null) continue;

            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                if (value instanceof String str) {
                    String masked = applyMask(annotation.value(), str);
                    field.set(obj, masked);
                }
            } catch (Exception ignored) {}
        }
    }

    private String applyMask(DesensitizeType type, String value) {
        return switch (type) {
            case PHONE -> DesensitizationUtil.maskPhone(value);
            case ID_CARD -> DesensitizationUtil.maskIdCard(value);
            case OPENID -> DesensitizationUtil.maskOpenid(value);
            case UNIONID -> DesensitizationUtil.maskUnionid(value);
            case REAL_NAME -> DesensitizationUtil.maskRealName(value);
            default -> value;
        };
    }
}
