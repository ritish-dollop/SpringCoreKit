package com.app.cache;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.Data;

@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.data.redis.core.RedisTemplate")
@ConditionalOnProperty(prefix = "common.cache", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(RedisCacheAutoConfiguration.CacheProperties.class)
@EnableCaching
public class RedisCacheAutoConfiguration {

	@Data
	@ConfigurationProperties(prefix = "common.cache")
	public static class CacheProperties {

		private boolean enabled = true;

		// TTL in seconds
		private long defaultTtl = 600;

		private Map<String, Long> ttlPerCache = new HashMap<>();
	}

	@Bean
	@Primary
	@ConditionalOnMissingBean(CacheManager.class)
	public CacheManager cacheManager(RedisConnectionFactory factory, CacheProperties props) {

		GenericJackson2JsonRedisSerializer json = new GenericJackson2JsonRedisSerializer(buildMapper());

		RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
				.entryTtl(Duration.ofSeconds(props.getDefaultTtl()))
				.serializeKeysWith(pair(new StringRedisSerializer())).serializeValuesWith(pair(json))
				.disableCachingNullValues();

		Map<String, RedisCacheConfiguration> overrides = new HashMap<>();

		props.getTtlPerCache().forEach((name, ttl) -> overrides.put(name, base.entryTtl(Duration.ofSeconds(ttl))));

		return RedisCacheManager.builder(RedisCacheWriter.nonLockingRedisCacheWriter(factory)).cacheDefaults(base)
				.withInitialCacheConfigurations(overrides).build();
	}

	@Bean(name = "commonRedisTemplate")
	@ConditionalOnMissingBean(name = "commonRedisTemplate")
	public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {

		GenericJackson2JsonRedisSerializer json = new GenericJackson2JsonRedisSerializer(buildMapper());

		StringRedisSerializer str = new StringRedisSerializer();

		RedisTemplate<String, Object> template = new RedisTemplate<>();

		template.setConnectionFactory(factory);

		template.setKeySerializer(str);
		template.setHashKeySerializer(str);

		template.setValueSerializer(json);
		template.setHashValueSerializer(json);

		template.afterPropertiesSet();

		return template;
	}

	private static <T> RedisSerializationContext.SerializationPair<T> pair(RedisSerializer<T> serializer) {

		return RedisSerializationContext.SerializationPair.fromSerializer(serializer);
	}

	private static ObjectMapper buildMapper() {

		ObjectMapper om = new ObjectMapper();

		om.registerModule(new JavaTimeModule());

		om.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

		om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL,
				JsonTypeInfo.As.PROPERTY);

		return om;
	}
}