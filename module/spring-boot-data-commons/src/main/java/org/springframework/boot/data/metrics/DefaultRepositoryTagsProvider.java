/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.metrics;

import java.lang.reflect.Method;
import java.util.function.Function;

import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Tags;
import org.jspecify.annotations.Nullable;

import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener.RepositoryMethodInvocation;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener.RepositoryMethodInvocationResult;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener.RepositoryMethodInvocationResult.State;
import org.springframework.util.StringUtils;

/**
 * Default {@link RepositoryTagsProvider} implementation.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
public class DefaultRepositoryTagsProvider implements RepositoryTagsProvider {

	private static final Tag EXCEPTION_NONE = Tag.of("exception", "None");

	@Override
	public Iterable<Tag> repositoryTags(RepositoryMethodInvocation invocation) {
		Tags tags = Tags.empty();
		tags = and(tags, invocation.getRepositoryInterface(), "repository", this::getSimpleClassName);
		tags = and(tags, invocation.getMethod(), "method", Method::getName);
		RepositoryMethodInvocationResult result = invocation.getResult();
		if (result != null) {
			tags = and(tags, result.getState(), "state", State::name);
			tags = and(tags, result.getError(), "exception", this::getExceptionName, EXCEPTION_NONE);
		}
		return tags;
	}

	private <T> Tags and(Tags tags, @Nullable T instance, String key, Function<T, String> value) {
		return and(tags, instance, key, value, null);
	}

	private <T> Tags and(Tags tags, @Nullable T instance, String key, Function<T, String> value,
			@Nullable Tag fallback) {
		if (instance != null) {
			return tags.and(key, value.apply(instance));
		}
		return (fallback != null) ? tags.and(fallback) : tags;
	}

	private String getExceptionName(Throwable error) {
		return getSimpleClassName(error.getClass());
	}

	private String getSimpleClassName(Class<?> type) {
		String simpleName = type.getSimpleName();
		return (!StringUtils.hasText(simpleName)) ? type.getName() : simpleName;
	}

}
