package com.aspen.middleware.datasource.holder;


import com.aspen.middleware.datasource.enums.DbType;

import java.util.Deque;
import java.util.ArrayDeque;

public class DbContextHolder {

    private static final ThreadLocal<Deque<DbType>> CONTEXT =
            ThreadLocal.withInitial(ArrayDeque::new);

    public static DbType peek() {
        Deque<DbType> deque = CONTEXT.get();
        return deque.isEmpty() ? null : deque.peek();
    }

    public static void push(DbType dbType) {
        CONTEXT.get().push(dbType);
    }

    public static void pop() {
        Deque<DbType> deque = CONTEXT.get();
        if (!deque.isEmpty()) {
            deque.pop();
        }
        if (deque.isEmpty()) {
            CONTEXT.remove();
        }
    }

    /** 只在“非事务”或 TX afterCompletion 才允许 */
    public static void clear() {
        CONTEXT.remove();
    }
}



