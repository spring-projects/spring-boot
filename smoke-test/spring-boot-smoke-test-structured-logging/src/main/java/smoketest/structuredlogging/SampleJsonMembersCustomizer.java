/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.structuredlogging;

import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.json.JsonWriter.Members;
import org.springframework.boot.json.JsonWriter.ValueProcessor;
import org.springframework.boot.logging.structured.StructuredLoggingJsonMembersCustomizer;

public class SampleJsonMembersCustomizer implements StructuredLoggingJsonMembersCustomizer<Object> {

	@Override
	public void customize(Members<Object> members) {
		UnaryOperator<@Nullable String> formatted = "!!%s!!"::formatted;
		members.applyingValueProcessor(
				ValueProcessor.of(String.class, formatted).whenHasUnescapedPath("process.thread.name"));
	}

}
