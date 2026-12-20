// SPDX-License-Identifier: Apache-2.0
package nlp4j.model.ja.dependency.gsd;

import java.io.IOException;

import opennlp.tools.depparse.DependencyArc;
import opennlp.tools.depparse.DependencyParser;
import opennlp.tools.depparse.DependencyTree;

public final class JapaneseGsdExample {
	public static void main(String[] args) throws IOException {
		DependencyParser parser = switch (args.length == 0 ? "ff" : args[0]) {
		case "ff" -> JapaneseGsdModel.createParser();
		case "me" -> JapaneseGsdModel.createMaximumEntropyParser();
		default -> throw new IllegalArgumentException("Expected ff or me");
		};
		String[] words = { "私", "は", "本", "を", "読み", "ます", "。" };
		String[] upos = { "PRON", "ADP", "NOUN", "ADP", "VERB", "AUX", "PUNCT" };
		DependencyTree tree = parser.parse(words, upos);
		// Convert zero-based OpenNLP heads to one-based CoNLL-U heads.
		for (int i = 0; i < tree.size(); i++) {
			int head = tree.headOf(i);
			int id = head == DependencyArc.ROOT_HEAD ? 0 : head + 1;
			System.out.printf("%d\t%s\t_\t%s\t_\t_\t%d\t%s\t_\t_%n", i + 1, words[i], upos[i], id, tree.relationOf(i));
		}
		System.out.println();
	}
}
