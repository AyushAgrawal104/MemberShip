package com.example.demo.factory;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.demo.entity.BenefitType;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.strategy.BenefitHandler;

@Component
public class BenefitHandlerFactory {
	private final Map<BenefitType, BenefitHandler> handlers = new EnumMap<>(BenefitType.class);

	public BenefitHandlerFactory(List<BenefitHandler> handlers) {
		handlers.forEach(handler -> this.handlers.put(handler.supports(), handler));
	}

	public BenefitHandler get(BenefitType type) {
		BenefitHandler handler = handlers.get(type);
		if (handler == null) {
			throw new BusinessRuleException("No benefit handler found for " + type);
		}
		return handler;
	}
}
