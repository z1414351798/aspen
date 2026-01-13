package com.aspen.middleware.datasource.aspect;


import com.aspen.middleware.datasource.config.ForceMaster;
import com.aspen.middleware.datasource.enums.DbType;
import com.aspen.middleware.datasource.holder.DbContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Aspect
@Order(-10)
public class ForceMasterAspect {

    private static final ThreadLocal<Integer> FORCE_MASTER_DEPTH =
            ThreadLocal.withInitial(() -> 0);

    @Around("forceMasterMethods()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {

        FORCE_MASTER_DEPTH.set(FORCE_MASTER_DEPTH.get() + 1);

        try {
            return pjp.proceed();
        } finally {
            int depth = FORCE_MASTER_DEPTH.get() - 1;
            if (depth <= 0) {
                FORCE_MASTER_DEPTH.remove();
            } else {
                FORCE_MASTER_DEPTH.set(depth);
            }
        }
    }

    public static boolean isForceMaster() {
        return FORCE_MASTER_DEPTH.get() > 0;
    }

    @Pointcut("@annotation(com.aspen.middleware.datasource.config.ForceMaster) || " +
            "@within(com.aspen.middleware.datasource.config.ForceMaster)")
    public void forceMasterMethods() {}
}

