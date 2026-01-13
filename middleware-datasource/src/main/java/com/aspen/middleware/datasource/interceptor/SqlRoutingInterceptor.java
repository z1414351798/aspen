package com.aspen.middleware.datasource.interceptor;


import com.aspen.middleware.datasource.aspect.ForceMasterAspect;
import com.aspen.middleware.datasource.enums.DbType;
import com.aspen.middleware.datasource.holder.DbContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Properties;

@Slf4j
@Intercepts({
    @Signature(
        type = Executor.class,
        method = "query",
        args = {MappedStatement.class, Object.class, org.apache.ibatis.session.RowBounds.class, org.apache.ibatis.session.ResultHandler.class}
    ),
    @Signature(
        type = Executor.class,
        method = "update",
        args = {MappedStatement.class, Object.class}
    )
})
public class SqlRoutingInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {

        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        SqlCommandType sqlType = ms.getSqlCommandType();

        boolean inTx = TransactionSynchronizationManager.isActualTransactionActive();
        boolean readOnlyTx =
                inTx && TransactionSynchronizationManager.isCurrentTransactionReadOnly();

        // 🚨 readOnly 事务里禁止写
        if (readOnlyTx && sqlType != SqlCommandType.SELECT) {
            throw new IllegalStateException(
                    "Write SQL in read-only transaction is forbidden"
            );
        }

        boolean pushed = false;

        try {
            if (!ForceMasterAspect.isForceMaster()
                    && DbContextHolder.peek() == null) {
                if (sqlType == SqlCommandType.SELECT) {
                    Object parameterObject = invocation.getArgs()[1];
                    BoundSql boundSql = ms.getSqlSource().getBoundSql(parameterObject);
                    String sql = boundSql.getSql()
                            .replaceAll("\\s+", " ")
                            .toLowerCase();
                    if (sql.contains(" for update")) {
                        DbContextHolder.push(DbType.WRITE);
                    } else {
                        DbContextHolder.push(DbType.READ);
                    }
                } else {
                    DbContextHolder.push(DbType.WRITE);
                }
                pushed = true;
            }

            return invocation.proceed();

        } finally {
            // ⚠️ 只有【非事务】场景，Interceptor 才自己清
            if (pushed && !inTx) {
                DbContextHolder.pop();
            }
        }
    }


    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {}
}
