/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jooq.autoconfigure;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.diagnostics.FailureAnalyzer;

/**
 * {@link FailureAnalyzer} for {@link JaxbNotAvailableException}.
 *
 * @author Moritz Halbritter
 */
class JaxbNotAvailableExceptionFailureAnalyzer extends AbstractFailureAnalyzer<JaxbNotAvailableException> {

	@Override
	protected FailureAnalysis analyze(Throwable rootFailure, JaxbNotAvailableException cause) {
		return new FailureAnalysis("Unable to unmarshal jOOQ settings because JAXB is not available.",
				"Add JAXB to the classpath or remove the spring.jooq.config property.", cause);
	}

}
