/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * The {@code 'list-layers'} tools command.
 *
 * @author Moritz Halbritter
 */
class ListLayersCommand extends Command {

	private final Context context;

	ListLayersCommand(Context context) {
		super("list-layers", "List layers from the jar that can be extracted", Options.none(), Parameters.none());
		this.context = context;
	}

	@Override
	void run(PrintStream out, Map<Option, @Nullable String> options, List<String> parameters) {
		Layers layers = Layers.get(this.context);
		printLayers(out, layers);
	}

	void printLayers(PrintStream out, Layers layers) {
		layers.forEach(out::println);
	}

}
