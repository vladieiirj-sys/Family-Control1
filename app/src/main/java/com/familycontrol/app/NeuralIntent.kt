package com.familycontrol.app

import android.content.Context
import org.json.JSONObject
import java.util.Locale
import kotlin.math.exp

class NeuralIntent(context: Context) {
    private val data = JSONObject(context.assets.open("family_ai_weights.json").bufferedReader().use { it.readText() })
    private val vocab = data.getJSONArray("vocab")
    private val labels = data.getJSONArray("labels")
    private val weights = data.getJSONObject("weights")
    private val index = (0 until vocab.length()).associateBy { vocab.getString(it) }

    private fun layer(input: DoubleArray, name: String, relu: Boolean): DoubleArray {
        val matrix = weights.getJSONArray("$name.weight")
        val bias = weights.getJSONArray("$name.bias")
        return DoubleArray(matrix.length()) { i ->
            val row = matrix.getJSONArray(i)
            var value = bias.getDouble(i)
            for (j in input.indices) value += row.getDouble(j) * input[j]
            if (relu) value.coerceAtLeast(0.0) else value
        }
    }

    fun classify(question: String): String {
        val normalized = " " + question.lowercase(Locale.ROOT).replace('ё', 'е') + " "
        val input = DoubleArray(vocab.length())
        for (n in 2..3) {
            for (i in 0..(normalized.length - n)) {
                index[normalized.substring(i, i+n)]?.let { input[it] = 1.0 }
            }
        }
        if (input.count { it > 0 } < 3) return "unknown"
        val logits = layer(layer(input, "0", true), "2", false)
        val best = logits.indices.maxByOrNull { logits[it] } ?: return "unknown"
        val confidence = 1.0 / logits.sumOf { exp(it - logits[best]) }
        return if (confidence >= 0.85) labels.getString(best) else "unknown"
    }
}
