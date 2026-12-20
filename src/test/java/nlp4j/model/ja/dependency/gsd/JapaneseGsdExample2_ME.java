// SPDX-License-Identifier: Apache-2.0
package nlp4j.model.ja.dependency.gsd;

import java.io.IOException;

import opennlp.tools.depparse.DependencyArc;
import opennlp.tools.depparse.DependencyParser;
import opennlp.tools.depparse.DependencyTree;

/**
 * Maximum entropy dependency parser
 */
public final class JapaneseGsdExample2_ME {
	public static void main(String[] args) throws IOException {
		// me: Maximum Entropy
		DependencyParser parser = JapaneseGsdModel.createMaximumEntropyParser();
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
//1	私	_	PRON	_	_	3	nmod	_	_
//2	は	_	ADP	_	_	1	case	_	_
//3	本	_	NOUN	_	_	5	obj	_	_
//4	を	_	ADP	_	_	3	case	_	_
//5	読み	_	VERB	_	_	0	root	_	_
//6	ます	_	AUX	_	_	5	aux	_	_
//7	。	_	PUNCT	_	_	5	punct	_	_