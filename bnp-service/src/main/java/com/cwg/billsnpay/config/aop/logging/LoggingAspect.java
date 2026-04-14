package com.cwg.billsnpay.config.aop.logging;

import com.cwg.billsnpay.domain.xtras.AppConstant;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;

import javax.inject.Inject;
import javax.validation.ConstraintViolationException;
import java.util.Arrays;

/**
 * Aspect for logging execution of service and repository Spring components.
 *
 * @author : Clement Nosariemen Ojo
 * @email *: clement.ojo@live.com, clement.ojo@cwlgroup.com
 * @date **: November 16, 2016  14:43 PM
 * -------------------------------------------------------------
 */
@Aspect
public class LoggingAspect {

	private final Logger log = LoggerFactory.getLogger(this.getClass());

	@Inject
	private Environment env;

	@Pointcut("within(com.cwg.billsnpay.repository..*) " +
			"|| within(com.cwg.billsnpay.service..*) ")
	public void loggingPointcut() {
	}

	@AfterThrowing(pointcut = "loggingPointcut()", throwing = "e")
	public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
		if (env.acceptsProfiles(AppConstant.SPRING_PROFILE_DEVELOPMENT)) {
			log.error("Exception in {}.{}() with cause = {} and exception {}", joinPoint.getSignature().getDeclaringTypeName(),
					joinPoint.getSignature().getName(), e.getCause(), e);
		} else {
			log.error("Exception in {}.{}() with cause = {}", joinPoint.getSignature().getDeclaringTypeName(),
					joinPoint.getSignature().getName(), e.getCause());
		}
	}

	@Around("loggingPointcut()")
	public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
		final Signature signature = joinPoint.getSignature();
		if (log.isDebugEnabled()) {
			log.debug("Enter: {}.{}() with argument[s] = {}", signature.getDeclaringTypeName(),
					signature.getName(), Arrays.toString(joinPoint.getArgs()));
		}
		try {
			Object result = joinPoint.proceed();
			if (log.isDebugEnabled()) {
				if (joinPoint != null) {
					if (signature != null) {
						if (signature.getDeclaringType() != null && signature.getName() != null && result != null) {
							log.debug("Exit: {}.{}() with result = {}", signature.getDeclaringTypeName(),
									signature.getName(), result);
						} else {
							if (signature.getDeclaringType() == null) {
								log.error("signature.getDeclaringType() == null");
							}
							if (signature.getName() == null) {
								log.error("signature.getName() == null");
							}
							if (result == null) {
								log.error("result == null");
							}
						}
					} else {
						log.error("signature == null");
					}
				} else {
					log.error("joinPoint == null");
				}

			}
			return result;
		} catch (IllegalArgumentException e) {
			log.error("Illegal argument: {} in {}.{}()", Arrays.toString(joinPoint.getArgs()),
					signature.getDeclaringTypeName(), signature.getName());

			throw e;
		} catch (ConstraintViolationException e) {
			log.error("ConstraintViolationException - : {} in {}.{}()", Arrays.toString(joinPoint.getArgs()),
					signature.getDeclaringTypeName(), signature.getName());

			throw e;
		}
	}
}
