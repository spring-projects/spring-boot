/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.type;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;
import java.util.List;

import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;

import org.springframework.boot.buildpack.platform.json.MappedObject;
import org.springframework.util.Assert;

/**
 * A manifest as defined in {@code application/vnd.docker.distribution.manifest} or
 * {@code application/vnd.oci.image.manifest} files.
 *
 * @author Phillip Webb
 * @since 3.2.6
 * @see <a href="https://github.com/opencontainers/image-spec/blob/main/manifest.md">OCI
 * Image Manifest Specification</a>
 */
public class Manifest extends MappedObject {

	private final Integer schemaVersion;

	private final @Nullable String mediaType;

	private final List<BlobReference> layers;

	protected Manifest(JsonNode node) {
		super(node, MethodHandles.lookup());
		this.schemaVersion = extractSchemaVersion();
		this.mediaType = valueAt("/mediaType", String.class);
		this.layers = childrenAt("/layers", BlobReference::new);
	}

	private Integer extractSchemaVersion() {
		Integer result = valueAt("/schemaVersion", Integer.class);
		Assert.state(result != null, "'result' must not be null");
		return result;
	}

	public Integer getSchemaVersion() {
		return this.schemaVersion;
	}

	public @Nullable String getMediaType() {
		return this.mediaType;
	}

	public List<BlobReference> getLayers() {
		return this.layers;
	}

	/**
	 * Create a {@link Manifest} from the provided JSON input stream.
	 * @param content the JSON input stream
	 * @return a new {@link Manifest} instance
	 * @throws IOException on IO error
	 */
	public static Manifest of(InputStream content) throws IOException {
		return of(content, Manifest::new);
	}

}
