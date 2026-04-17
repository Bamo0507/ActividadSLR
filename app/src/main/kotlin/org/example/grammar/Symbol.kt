package org.example.grammar

sealed interface Symbol {
    data class Terminal(val value: String) : Symbol
    data class NonTerminal(val value: String) : Symbol
    object Epsilon : Symbol
}
