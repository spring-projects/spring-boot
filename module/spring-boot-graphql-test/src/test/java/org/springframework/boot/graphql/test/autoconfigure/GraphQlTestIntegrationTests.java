/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.graphql.test.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;

/**
 * Integration test for {@link GraphQlTest @GraphQlTest} annotated tests.
 *
 * @author Brian Clozel
 */
@GraphQlTest(BookController.class)
class GraphQlTestIntegrationTests {

	@Autowired
	private GraphQlTester graphQlTester;

	@Test
	void getBookdByIdShouldReturnTestBook() {
		String query = "{ bookById(id: \"book-1\"){ id name pageCount author } }";
		this.graphQlTester.document(query).execute().path("data.bookById.id").entity(String.class).isEqualTo("42");
	}

}
