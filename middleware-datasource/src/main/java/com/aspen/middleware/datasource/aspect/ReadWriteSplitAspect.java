package com.aspen.middleware.datasource.aspect;


import com.aspen.middleware.datasource.enums.DbType;
import com.aspen.middleware.datasource.holder.DbContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Method;

@Aspect
@Order(-1) // ⚠️ 一定要在事务切面之前
public class ReadWriteSplitAspect {


    @Around("transactionalMethods()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {

        Transactional tx = resolveTransactional(pjp);

        // 🔒 有 forceMaster，事务层不参与路由
        if (ForceMasterAspect.isForceMaster()) {
            return pjp.proceed();
        }

        DbContextHolder.push(tx.readOnly() ? DbType.READ : DbType.WRITE);


        try {
            return pjp.proceed();
        } finally {
            DbContextHolder.pop();
        }
    }


    @Pointcut("@annotation(org.springframework.transaction.annotation.Transactional) || " +
            "@within(org.springframework.transaction.annotation.Transactional)")
    public void transactionalMethods() {}

    private Transactional resolveTransactional(ProceedingJoinPoint pjp) {
        MethodSignature ms = (MethodSignature) pjp.getSignature();
        Method method = ms.getMethod();

        // 1️⃣ 方法上的注解
        Transactional tx = AnnotationUtils.findAnnotation(method, Transactional.class);
        if (tx != null) {
            return tx;
        }

        // 2️⃣ 类上的注解
        Class<?> targetClass = pjp.getTarget().getClass();
        return AnnotationUtils.findAnnotation(targetClass, Transactional.class);
    }

}
