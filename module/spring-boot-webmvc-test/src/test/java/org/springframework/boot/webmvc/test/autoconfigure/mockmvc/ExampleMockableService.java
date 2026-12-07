/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.stereotype.Service;

/**
 * Example mockable {@link Service @Service} used with {@link WebMvcTest @WebMvcTest}
 * tests.
 *
 * @author Phillip Webb
 */
@Service
public class ExampleMockableService {

	public ExampleMockableService() {
		throw new IllegalStateException("Should not be called");
	}

}
