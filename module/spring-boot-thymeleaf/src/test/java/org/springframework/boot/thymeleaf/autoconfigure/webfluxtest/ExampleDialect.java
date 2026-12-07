/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.thymeleaf.autoconfigure.webfluxtest;

import org.thymeleaf.dialect.IDialect;

import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.stereotype.Component;

/**
 * {@link IDialect} used to test their inclusion in {@link WebFluxTest @WebFluxTest}s.
 *
 * @author Andy Wilkinson
 */
@Component
class ExampleDialect implements IDialect {

	@Override
	public String getName() {
		return "example";
	}

}
