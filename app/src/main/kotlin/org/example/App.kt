package org.example

import org.example.grammar.Grammar
import org.example.grammar.GrammarConstants
import org.example.grammar.Production
import org.example.grammar.Symbol
import org.example.utils.parse
import kotlin.collections.get

fun main() {
    val initialGrammar = listOf<String>(
        "S'->S",
        "S->L",
        "L->aL",
        "L->a"
    )

    val testEntrys = listOf<String>(
        "S'->∙S",
        "S->∙L",
        "L->a∙L",
        "L->∙a"
    )

    val grammar = parse(initialGrammar)

    for(entry in testEntrys){
        val results = closure(grammar, entry)
        println("Closure($entry) =")
        for(result in results){
            println(result)
        }
        println()
    }
}

private fun closure(
    grammar: Grammar,
    entry: String
): Set<String> {
    val grammarNonTerminals = grammar.productions.keys.map { it.value }.toSet()

    val results = mutableSetOf<String>()

    val toProcess = mutableListOf<String>()

    results.add(entry)
    toProcess.add(entry)

    while (toProcess.isNotEmpty()) {
        val current = toProcess.removeFirst()

        val dotIndex = current.indexOf(GrammarConstants.CLOSURE_SYMBOL)

        val afterDot = current.substring(dotIndex + 1)

        val nextElement = grammarNonTerminals.firstOrNull { afterDot.startsWith(it) }
            ?: if (afterDot.isNotEmpty()) afterDot.substring(0, 1) else ""

        val isNonterminal = nextElement in grammarNonTerminals

        if (isNonterminal) {
            val nonTerminalProductions = grammar.productionsOf(Symbol.NonTerminal(nextElement))
            for (production in nonTerminalProductions) {
                val body = StringBuilder()
                for (element in production.body) {
                    when (element) {
                        Symbol.Epsilon -> body.append(GrammarConstants.EPSILON)
                        is Symbol.NonTerminal -> body.append(element.value)
                        is Symbol.Terminal -> body.append(element.value)
                    }
                }
                val answer = "$nextElement${GrammarConstants.ARROW}${GrammarConstants.CLOSURE_SYMBOL}$body"

                if (results.add(answer)) {
                    println("New item: $answer")
                    toProcess.add(answer)
                }
            }
        }
    }

    println()
    return results
}
