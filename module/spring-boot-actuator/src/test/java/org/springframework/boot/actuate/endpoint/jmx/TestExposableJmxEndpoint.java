/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.jmx;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.boot.actuate.endpoint.Access;
import org.springframework.boot.actuate.endpoint.EndpointId;

/**
 * Test {@link ExposableJmxEndpoint} implementation.
 *
 * @author Phillip Webb
 */
public class TestExposableJmxEndpoint implements ExposableJmxEndpoint {

	private final Collection<JmxOperation> operations;

	public TestExposableJmxEndpoint(JmxOperation... operations) {
		this(Arrays.asList(operations));
	}

	public TestExposableJmxEndpoint(Collection<JmxOperation> operations) {
		this.operations = operations;
	}

	@Override
	public EndpointId getEndpointId() {
		return EndpointId.of("test");
	}

	@Override
	public Collection<JmxOperation> getOperations() {
		return this.operations;
	}

	@Override
	public Access getDefaultAccess() {
		return Access.UNRESTRICTED;
	}

}
