/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.autoconfigure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;

import javax.sql.DataSource;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.AnnotatedGenericBeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;

/**
 * Base class for tests for {@link DevToolsDataSourceAutoConfiguration}.
 *
 * @author Andy Wilkinson
 */
abstract class AbstractDevToolsDataSourceAutoConfigurationTests extends AbstractDevToolsAutoConfigurationTests {

	@Test
	void singleManuallyConfiguredDataSourceIsNotClosed() throws Exception {
		try (ConfigurableApplicationContext context = getContext(
				() -> createContext(SingleDataSourceConfiguration.class))) {
			DataSource dataSource = context.getBean(DataSource.class);
			Statement statement = configureDataSourceBehavior(dataSource);
			then(statement).should(never()).execute("SHUTDOWN");
		}
	}

	@Test
	void multipleDataSourcesAreIgnored() throws Exception {
		try (ConfigurableApplicationContext context = getContext(
				() -> createContext(MultipleDataSourcesConfiguration.class))) {
			Collection<DataSource> dataSources = context.getBeansOfType(DataSource.class).values();
			for (DataSource dataSource : dataSources) {
				Statement statement = configureDataSourceBehavior(dataSource);
				then(statement).should(never()).execute("SHUTDOWN");
			}
		}
	}

	@Test
	void emptyFactoryMethodMetadataIgnored() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			DataSource dataSource = mock(DataSource.class);
			AnnotatedGenericBeanDefinition beanDefinition = new AnnotatedGenericBeanDefinition(dataSource.getClass());
			context.registerBeanDefinition("dataSource", beanDefinition);
			context.register(DevToolsDataSourceAutoConfiguration.class);
			context.refresh();
		}
	}

	protected final Statement configureDataSourceBehavior(DataSource dataSource) throws SQLException {
		Connection connection = mock(Connection.class);
		Statement statement = mock(Statement.class);
		willReturn(connection).given(dataSource).getConnection();
		given(connection.createStatement()).willReturn(statement);
		return statement;
	}

	protected final ConfigurableApplicationContext createContext(Class<?>... classes) {
		return createContext(null, classes);
	}

	protected final ConfigurableApplicationContext createContext(@Nullable String driverClassName,
			Class<?>... classes) {
		return createContext(driverClassName, null, classes);
	}

	protected final ConfigurableApplicationContext createContext(@Nullable String driverClassName, @Nullable String url,
			Class<?>... classes) {
		AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.register(classes);
		context.register(DevToolsDataSourceAutoConfiguration.class);
		if (driverClassName != null) {
			TestPropertyValues.of("spring.datasource.driver-class-name:" + driverClassName).applyTo(context);
		}
		if (url != null) {
			TestPropertyValues.of("spring.datasource.url:" + url).applyTo(context);
		}
		context.refresh();
		return context;
	}

	@Configuration(proxyBeanMethods = false)
	static class SingleDataSourceConfiguration {

		@Bean
		DataSource dataSource() {
			return mock(DataSource.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class MultipleDataSourcesConfiguration {

		@Bean
		DataSource dataSourceOne() {
			return mock(DataSource.class);
		}

		@Bean
		DataSource dataSourceTwo() {
			return mock(DataSource.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class DataSourceSpyConfiguration {

		@Bean
		static DataSourceSpyBeanPostProcessor dataSourceSpyBeanPostProcessor() {
			return new DataSourceSpyBeanPostProcessor();
		}

	}

	static class DataSourceSpyBeanPostProcessor implements BeanPostProcessor, Ordered {

		@Override
		public @Nullable Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
			if (bean instanceof DataSource) {
				bean = spy(bean);
			}
			return bean;
		}

		@Override
		public int getOrder() {
			return Ordered.LOWEST_PRECEDENCE;
		}

	}

}
