/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.neo4j.domain.scan;

import org.springframework.data.annotation.Persistent;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;

@Persistent
public class TestPersistent {

	@Id
	@GeneratedValue
	@SuppressWarnings("NullAway.Init")
	private Long id;

}
