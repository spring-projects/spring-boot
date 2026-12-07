/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.test.autoconfigure.server;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.classreading.SimpleMetadataReaderFactory;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.ws.server.endpoint.annotation.Endpoint;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link WebServiceServerTypeExcludeFilter}.
 *
 * @author Daniil Razorenov
 */
class WebServiceServerTypeExcludeFilterTests {

	private final MetadataReaderFactory metadataReaderFactory = new SimpleMetadataReaderFactory();

	@Test
	void matchWhenHasNoEndpoints() throws IOException {
		WebServiceServerTypeExcludeFilter filter = new WebServiceServerTypeExcludeFilter(WithNoEndpoints.class);
		assertThat(exclude(filter, WebService1.class)).isFalse();
		assertThat(exclude(filter, WebService2.class)).isFalse();
		assertThat(exclude(filter, ExampleService.class)).isTrue();
		assertThat(exclude(filter, ExampleRepository.class)).isTrue();
	}

	@Test
	void matchWhenHasEndpoint() throws IOException {
		WebServiceServerTypeExcludeFilter filter = new WebServiceServerTypeExcludeFilter(WithEndpoint.class);
		assertThat(exclude(filter, WebService1.class)).isFalse();
		assertThat(exclude(filter, WebService2.class)).isTrue();
		assertThat(exclude(filter, ExampleService.class)).isTrue();
		assertThat(exclude(filter, ExampleRepository.class)).isTrue();
	}

	@Test
	void matchNotUsingDefaultFilters() throws IOException {
		WebServiceServerTypeExcludeFilter filter = new WebServiceServerTypeExcludeFilter(NotUsingDefaultFilters.class);
		assertThat(exclude(filter, WebService1.class)).isTrue();
		assertThat(exclude(filter, WebService2.class)).isTrue();
		assertThat(exclude(filter, ExampleService.class)).isTrue();
		assertThat(exclude(filter, ExampleRepository.class)).isTrue();
	}

	@Test
	void matchWithIncludeFilter() throws IOException {
		WebServiceServerTypeExcludeFilter filter = new WebServiceServerTypeExcludeFilter(WithIncludeFilter.class);
		assertThat(exclude(filter, WebService1.class)).isFalse();
		assertThat(exclude(filter, WebService2.class)).isFalse();
		assertThat(exclude(filter, ExampleService.class)).isTrue();
		assertThat(exclude(filter, ExampleRepository.class)).isFalse();
	}

	@Test
	void matchWithExcludeFilter() throws IOException {
		WebServiceServerTypeExcludeFilter filter = new WebServiceServerTypeExcludeFilter(WithExcludeFilter.class);
		assertThat(exclude(filter, WebService1.class)).isTrue();
		assertThat(exclude(filter, WebService2.class)).isFalse();
		assertThat(exclude(filter, ExampleService.class)).isTrue();
		assertThat(exclude(filter, ExampleRepository.class)).isTrue();
	}

	private boolean exclude(WebServiceServerTypeExcludeFilter filter, Class<?> type) throws IOException {
		MetadataReader metadataReader = this.metadataReaderFactory.getMetadataReader(type.getName());
		return filter.match(metadataReader, this.metadataReaderFactory);
	}

	@WebServiceServerTest
	static class WithNoEndpoints {

	}

	@WebServiceServerTest(WebService1.class)
	static class WithEndpoint {

	}

	@WebServiceServerTest(useDefaultFilters = false)
	static class NotUsingDefaultFilters {

	}

	@WebServiceServerTest(includeFilters = @Filter(Repository.class))
	static class WithIncludeFilter {

	}

	@WebServiceServerTest(excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = WebService1.class))
	static class WithExcludeFilter {

	}

	@Endpoint
	static class WebService1 {

	}

	@Endpoint
	static class WebService2 {

	}

	@Service
	static class ExampleService {

	}

	@Repository
	static class ExampleRepository {

	}

}
