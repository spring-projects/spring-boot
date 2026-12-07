/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.type;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.buildpack.platform.docker.type.Image.Descriptor;
import org.springframework.boot.buildpack.platform.json.AbstractJsonTests;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Tests for {@link Image}.
 *
 * @author Phillip Webb
 */
class ImageTests extends AbstractJsonTests {

	@Test
	void getConfigEnvContainsParsedValues() throws Exception {
		Image image = getImage();
		Map<String, @Nullable String> env = image.getConfig().getEnv();
		assertThat(env).contains(entry("PATH", "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"),
				entry("CNB_USER_ID", "2000"), entry("CNB_GROUP_ID", "2000"),
				entry("CNB_STACK_ID", "org.cloudfoundry.stacks.cflinuxfs3"));
	}

	@Test
	void getConfigLabelsReturnsLabels() throws Exception {
		Image image = getImage();
		Map<String, String> labels = image.getConfig().getLabels();
		assertThat(labels).contains(entry("io.buildpacks.stack.id", "org.cloudfoundry.stacks.cflinuxfs3"));
	}

	@Test
	void getLayersReturnsImageLayers() throws Exception {
		Image image = getImage();
		List<LayerId> layers = image.getLayers();
		assertThat(layers).hasSize(46);
		assertThat(layers.get(0))
			.hasToString("sha256:733a8e5ce32984099ef675fce04730f6e2a6dcfdf5bd292fea01a8f936265342");
		assertThat(layers.get(45))
			.hasToString("sha256:5f70bf18a086007016e948b04aed3b82103a36bea41755b6cddfaf10ace3c6ef");
	}

	@Test
	void getOsReturnsOs() throws Exception {
		Image image = getImage();
		assertThat(image.getOs()).isEqualTo("linux");
	}

	@Test
	void getOsWhenOsIsNotDefaultOsReturnsOs() throws Exception {
		Image image = Image.of(getContent("image-non-default-os.json"));
		assertThat(image.getOs()).isEqualTo("windows");
	}

	@Test
	void getOsWhenOsIsEmptyReturnsDefaultOs() throws Exception {
		Image image = Image.of(getContent("image-empty-os.json"));
		assertThat(image.getOs()).isEqualTo("linux");
	}

	@Test
	void getArchitectureReturnsArchitecture() throws Exception {
		Image image = getImage();
		assertThat(image.getArchitecture()).isEqualTo("amd64");
	}

	@Test
	void getVariantReturnsVariant() throws Exception {
		Image image = getImage();
		assertThat(image.getVariant()).isEqualTo("v1");
	}

	@Test
	void getCreatedReturnsDate() throws Exception {
		Image image = getImage();
		assertThat(image.getCreated()).isEqualTo("2019-10-30T19:34:56.296666503Z");
	}

	@Test
	void getDescriptorReturnsDescriptor() throws Exception {
		Image image = getImage();
		Descriptor descriptor = image.getDescriptor();
		assertThat(descriptor).isNotNull();
		assertThat(descriptor.getDigest())
			.isEqualTo("sha256:c0537ff6a5218ef531ece93d4984efc99bbf3f7497c0a7726c88e2bb7584dc96");
	}

	@Test
	void getPrimaryDigestWhenHasDescriptor() throws Exception {
		Image image = getImage();
		assertThat(image.getPrimaryDigest())
			.isEqualTo("sha256:c0537ff6a5218ef531ece93d4984efc99bbf3f7497c0a7726c88e2bb7584dc96");
	}

	@Test
	void getPrimaryDigestWhenNoDescriptor() throws Exception {
		Image image = Image.of(getContent("image-no-descriptor.json"));
		assertThat(image.getPrimaryDigest())
			.isEqualTo("sha256:21635a6b4880772f3fabbf8b660907fa38636558cf787cc26f1779fc4b4e2cba");
	}

	@Test
	void getPrimaryDigestWhenNoDigest() throws Exception {
		Image image = Image.of(getContent("image-no-digest.json"));
		assertThat(image.getPrimaryDigest()).isNull();
	}

	private Image getImage() throws IOException {
		return Image.of(getContent("image.json"));
	}

}
