package org.example.grammar

data class Grammar(
    val productions: Map<Symbol.NonTerminal, List<Production>>
) {
    fun productionsOf(nonTerminal: Symbol.NonTerminal): List<Production> =
        productions[nonTerminal] ?: emptyList()
}
