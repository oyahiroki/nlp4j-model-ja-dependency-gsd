/*
 * Copyright (C) 2026 Hiroki OYA
 *
 */
// SPDX-License-Identifier: Apache-2.0
package nlp4j.model.ja.dependency.gsd;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import opennlp.tools.depparse.DependencyModel;
import opennlp.tools.depparse.DependencyParser;
import opennlp.tools.depparse.DependencyParserME;
import opennlp.tools.depparse.FeedforwardDependencyModel;
import opennlp.tools.depparse.FeedforwardDependencyParser;

/**
 * Loads Japanese dependency parsers trained on UD Japanese-GSD. Supply one
 * sentence at a time as aligned token and Universal POS arrays. Each factory
 * reads one bundled resource. Reuse the returned parser across sentences to
 * avoid repeated model loading.
 *
 * @since 0.1.0.0
 */
public final class JapaneseGsdModel {
	private JapaneseGsdModel() {
	}

	/**
	 * Creates the default feedforward parser.
	 * 
	 * @return a new parser
	 * @throws IOException if the model cannot be read
	 */
	public static DependencyParser createParser() throws IOException {
		return createFeedforwardParser();
	}

	/**
	 * Loads the feedforward model from the classpath.
	 * 
	 * @return a new feedforward parser
	 * @throws IOException if the model cannot be read
	 */
	public static DependencyParser createFeedforwardParser() throws IOException {
		try (InputStream input = open("ja-depparse-gsd-ff.bin")) {
			return new FeedforwardDependencyParser(new FeedforwardDependencyModel(input));
		}
	}

	/**
	 * Loads the maximum entropy model from the classpath.
	 * 
	 * @return a new maximum entropy parser
	 * @throws IOException if the model cannot be read
	 */
	public static DependencyParser createMaximumEntropyParser() throws IOException {
		try (InputStream input = open("ja-depparse-gsd.bin")) {
			return new DependencyParserME(new DependencyModel(input));
		}
	}

	private static InputStream open(String name) throws IOException {
		InputStream input = JapaneseGsdModel.class.getResourceAsStream(name);
		if (input == null) {
			throw new FileNotFoundException("Missing Japanese GSD model resource: "
					+ JapaneseGsdModel.class.getPackageName().replace('.', '/') + "/" + name);
		}
		return input;
	}
}
