package org.example.utils

import org.example.grammar.Grammar
import org.example.grammar.GrammarConstants
import org.example.grammar.Production
import org.example.grammar.Symbol

private val WHITESPACE = "\\s+".toRegex()

fun parse(lines: List<String>): Grammar {
    val nonTerminalNames = collectNonTerminals(lines)
    val productionMap = mutableMapOf<Symbol.NonTerminal, MutableList<Production>>()

    for (line in lines) {
        val parts = line.split(GrammarConstants.ARROW)
        val left = parts[0].trim()
        val right = parts[1].trim()

        val nonTerminal = Symbol.NonTerminal(left)
        val alternatives = right.split(GrammarConstants.ALTERNATIVE)

        val productions = alternatives.map { alt ->
            val tokens = alt.trim().split(WHITESPACE)
            val symbols = tokens.map { token ->
                classifySymbol(
                    token,
                    nonTerminalNames
                )
            }
            Production(symbols)
        }

        productionMap.getOrPut(nonTerminal) { mutableListOf() }.addAll(productions)
    }

    return Grammar(productionMap)
}

private fun classifySymbol(token: String, nonTerminalNames: Set<String>): Symbol {
    return when {
        token == GrammarConstants.EPSILON -> Symbol.Epsilon
        token in nonTerminalNames -> Symbol.NonTerminal(token)
        else -> Symbol.Terminal(token)
    }
}

private fun collectNonTerminals(lines: List<String>): Set<String> {
    return lines.mapNotNull { line ->
        val arrowIndex = line.indexOf(GrammarConstants.ARROW)
        if (arrowIndex >= 0) line.substring(0, arrowIndex).trim() else null
    }.toSet()
}