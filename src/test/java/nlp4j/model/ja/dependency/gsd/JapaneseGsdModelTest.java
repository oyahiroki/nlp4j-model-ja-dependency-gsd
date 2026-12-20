// SPDX-License-Identifier: Apache-2.0
package nlp4j.model.ja.dependency.gsd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import opennlp.tools.depparse.DependencyArc;
import opennlp.tools.depparse.DependencyParser;
import opennlp.tools.depparse.DependencyParserME;
import opennlp.tools.depparse.DependencyTree;
import opennlp.tools.depparse.FeedforwardDependencyParser;

class JapaneseGsdModelTest {
	private static DependencyTree parse(DependencyParser parser) {
		return parser.parse(new String[] { "私", "は", "本", "を", "読み", "ます", "。" },
				new String[] { "PRON", "ADP", "NOUN", "ADP", "VERB", "AUX", "PUNCT" });
	}

	@Test
	void defaultUsesFeedforward() throws IOException {
		var parser = JapaneseGsdModel.createParser();
		assertInstanceOf(FeedforwardDependencyParser.class, parser);
		var tree = parse(parser);
		assertEquals(tree, parse(JapaneseGsdModel.createFeedforwardParser()));
		assertEquals(4, tree.headOf(0));
		assertEquals("nsubj", tree.relationOf(0));
		verifyTree(tree);
	}

	@Test
	void maximumEntropyIsReusable() throws IOException {
		var parser = JapaneseGsdModel.createMaximumEntropyParser();
		assertInstanceOf(DependencyParserME.class, parser);
		var tree = parse(parser);
		verifyTree(tree);
		assertEquals(tree, parse(parser));
	}

	private static void verifyTree(DependencyTree tree) {
		assertEquals(7, tree.size());
		assertEquals(4, tree.root());
		assertEquals(DependencyArc.ROOT_HEAD, tree.headOf(4));
		assertEquals("root", tree.relationOf(4));
		assertEquals(4, tree.headOf(2));
		assertEquals("obj", tree.relationOf(2));
		assertEquals(1, tree.arcs().stream().filter(a -> a.head() == DependencyArc.ROOT_HEAD).count());
	}
}
