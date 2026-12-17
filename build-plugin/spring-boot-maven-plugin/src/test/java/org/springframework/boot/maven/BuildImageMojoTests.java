/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.maven;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarOutputStream;

import org.apache.maven.artifact.Artifact;
import org.apache.maven.artifact.handler.ArtifactHandler;
import org.apache.maven.project.MavenProject;
import org.apache.maven.project.MavenProjectHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.buildpack.platform.docker.type.Binding;
import org.springframework.boot.loader.tools.Libraries;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link BuildImageMojo}.
 */
class BuildImageMojoTests {

	private BuildImageMojo mojo;

	@BeforeEach
	void setUp(@TempDir Path temp) throws Exception {
		String finalName = "sample";
		createJar(temp.resolve(finalName + ".jar"));
		this.mojo = new BuildImageNoForkMojo(mock(MavenProjectHelper.class));
		this.mojo.project = new MavenProject();
		Artifact artifact = mock(Artifact.class);
		given(artifact.getArtifactId()).willReturn(finalName);
		given(artifact.getVersion()).willReturn("1.0.0");
		ArtifactHandler artifactHandler = mock(ArtifactHandler.class);
		given(artifactHandler.getExtension()).willReturn("jar");
		given(artifact.getArtifactHandler()).willReturn(artifactHandler);
		this.mojo.project.setArtifact(artifact);
		setParameter("sourceDirectory", temp.toFile());
		setParameter("finalName", finalName);
		Image image = new Image();
		image.bindings = List.of("pom-volume:/pom:ro");
		setParameter("image", image);
	}

	@Test
	void whenBindingsPropertyIsAbsentUsesImageBindings() {
		assertThat(this.mojo.getBuildRequest(Libraries.NONE).getBindings())
			.containsExactly(Binding.of("pom-volume:/pom:ro"));
	}

	@Test
	void whenBindingsPropertyIsInjectedAsEmptyArrayUsesImageBindings() {
		this.mojo.bindings = new String[0];
		assertThat(this.mojo.getBuildRequest(Libraries.NONE).getBindings())
			.containsExactly(Binding.of("pom-volume:/pom:ro"));
	}

	@Test
	void whenBindingsPropertyIsSetReplacesImageBindings() {
		this.mojo.bindings = new String[] { "cli-volume:/cli:ro", "other-volume:/other:rw" };
		assertThat(this.mojo.getBuildRequest(Libraries.NONE).getBindings())
			.containsExactly(Binding.of("cli-volume:/cli:ro"), Binding.of("other-volume:/other:rw"));
	}

	private void setParameter(String name, Object value) throws Exception {
		Field field = BuildImageMojo.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(this.mojo, value);
	}

	private void createJar(Path archive) throws IOException {
		try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(archive))) {
			jar.finish();
		}
	}

}
