package org.example.tliaswebmanagement.anno;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *  自定义注解，用于标识哪些方法需要记录日志
 *  @Target是原注解，修饰注解的注解。后面参数代表在方法上生效
 *  @Retention也是原注解，代表这个注解什么时候生效。后面参数代表是在运行是生效。
 *  注解内不需要定义任何属性，仅仅起到标识方法的作用
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
}
