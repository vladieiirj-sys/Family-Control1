package com.familycontrol.app

/** Local transcript format. Only explicit role-prefixed turns are sent to the gateway. */
internal object FamilyAiChatHistory {
    private const val SEPARATOR = "\n\n"
    private const val USER = "Вы: "
    private const val ASSISTANT = "Family AI: "

    fun turns(history: String, maxTurns: Int = 10): List<Pair<String, String>> =
        history.split(SEPARATOR).mapNotNull { item ->
            val turn = when {
                item.startsWith(USER) -> "user" to item.removePrefix(USER)
                item.startsWith(ASSISTANT) -> "assistant" to item.removePrefix(ASSISTANT)
                else -> return@mapNotNull null
            }
            turn.takeIf { it.second.isNotBlank() }
        }.takeLast(maxTurns.coerceIn(1, 10))

    /** A single request must fit the gateway's 12-message limit, including context and question. */
    fun requestTurns(history: String, question: String, context: String?): List<Pair<String, String>> {
        val budget = if (context.isNullOrBlank()) 11 else 10
        val past = turns(history, budget).map { (role, body) -> role to body.take(2000) }
        val state = context?.takeIf { it.isNotBlank() }?.let { listOf("user" to it.take(2000)) }
            ?: emptyList()
        return past + state + ("user" to question.take(2000))
    }

    fun append(history: String, question: String, answer: String): String {
        val user = question.replace("\n", " ").replace("\r", " ").take(500)
        val assistant = answer.replace("\r", " ").replace(SEPARATOR, "\n").take(6000)
        val previous = history.split(SEPARATOR).filter {
            it.startsWith(USER) || it.startsWith(ASSISTANT)
        }.takeLast(36)
        return (previous + (USER + user) + (ASSISTANT + assistant))
            .takeLast(40).joinToString(SEPARATOR).takeLast(12000)
    }
}
