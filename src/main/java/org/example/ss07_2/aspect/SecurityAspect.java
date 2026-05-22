package org.example.ss07_2.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.example.ss07_2.exception.AccessDeniedException;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SecurityAspect {

    private String currentUserRole = "VIP";

    @Before("execution(* org.example.ss07_2.service.ProductService.add*(..))")
    public void verifyUser(JoinPoint joinPoint) {
        if (!"ADMIN".equals(currentUserRole)) {
            throw new AccessDeniedException(
                    "!! TRUY CẬP BỊ TỪ CHỐI !! User với role '" + currentUserRole
                            + "' không có quyền gọi phương thức: "
                            + joinPoint.getSignature().toShortString());
        }
    }
}
