/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.server.autoconfigure;

import io.grpc.Compressor;
import io.grpc.CompressorRegistry;
import io.grpc.Decompressor;
import io.grpc.DecompressorRegistry;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link GrpcServerCodecConfiguration}.
 *
 * @author Andrei Lisa
 */
class GrpcServerCodecConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(GrpcServerCodecConfiguration.class));

	@Test
	void compressorRegistryWhenHasUserDefinedRegistryDoesNotAutoConfigureBean() {
		CompressorRegistry customRegistry = mock();
		this.contextRunner.withBean("customCompressorRegistry", CompressorRegistry.class, () -> customRegistry)
			.run((context) -> assertThat(context).getBean(CompressorRegistry.class).isSameAs(customRegistry));
	}

	@Test
	void compressorRegistryWhenNoCompressorsAutoConfiguresDefaultInstance() {
		this.contextRunner.run((context) -> assertThat(context).getBean(CompressorRegistry.class)
			.isSameAs(CompressorRegistry.getDefaultInstance()));
	}

	@Test
	void compressorRegistryWhenHasCompressorsAutoConfiguresNewInstance() {
		Compressor compressor = mock();
		given(compressor.getMessageEncoding()).willReturn("foo");
		this.contextRunner.withBean(Compressor.class, () -> compressor).run((context) -> {
			assertThat(context).hasSingleBean(CompressorRegistry.class);
			CompressorRegistry registry = context.getBean(CompressorRegistry.class);
			assertThat(registry).isNotSameAs(CompressorRegistry.getDefaultInstance());
			assertThat(registry.lookupCompressor("foo")).isSameAs(compressor);
		});
	}

	@Test
	void decompressorRegistryWhenHasUserDefinedRegistryDoesNotAutoConfigureBean() {
		DecompressorRegistry customRegistry = mock();
		this.contextRunner.withBean("customDecompressorRegistry", DecompressorRegistry.class, () -> customRegistry)
			.run((context) -> assertThat(context).getBean(DecompressorRegistry.class).isSameAs(customRegistry));
	}

	@Test
	void decompressorRegistryWhenNoDecompressorsAutoConfiguresDefaultInstance() {
		this.contextRunner.run((context) -> assertThat(context).getBean(DecompressorRegistry.class)
			.isSameAs(DecompressorRegistry.getDefaultInstance()));
	}

	@Test
	void decompressorRegistryWhenHasDecompressorsAutoConfiguresNewInstance() {
		Decompressor decompressor = mock();
		given(decompressor.getMessageEncoding()).willReturn("foo");
		this.contextRunner.withBean(Decompressor.class, () -> decompressor).run((context) -> {
			assertThat(context).hasSingleBean(DecompressorRegistry.class);
			DecompressorRegistry registry = context.getBean(DecompressorRegistry.class);
			assertThat(registry).isNotSameAs(DecompressorRegistry.getDefaultInstance());
			assertThat(registry.lookupDecompressor("foo")).isSameAs(decompressor);
		});
	}

}
