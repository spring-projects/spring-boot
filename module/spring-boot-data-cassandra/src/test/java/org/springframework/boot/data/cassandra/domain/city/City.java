/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.cassandra.domain.city;

import org.jspecify.annotations.Nullable;

import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.CassandraType.Name;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

@Table
public class City {

	@PrimaryKey
	@CassandraType(type = Name.BIGINT)
	private @Nullable Long id;

	@Column
	private @Nullable String name;

	@Column
	private @Nullable String state;

	@Column
	private @Nullable String country;

	@Column
	private @Nullable String map;

	public @Nullable Long getId() {
		return this.id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public @Nullable String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public @Nullable String getState() {
		return this.state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public @Nullable String getCountry() {
		return this.country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public @Nullable String getMap() {
		return this.map;
	}

	public void setMap(String map) {
		this.map = map;
	}

}
