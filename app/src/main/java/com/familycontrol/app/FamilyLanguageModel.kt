package com.familycontrol.app

import android.content.Context
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.OnnxTensor
import org.json.JSONObject
import java.nio.LongBuffer
import kotlin.math.exp
import kotlin.random.Random

class FamilyLanguageModel(context: Context) : AutoCloseable {
    private val metadata = JSONObject(context.assets.open("family_lm.json").bufferedReader().use { it.readText() })
    private val length = metadata.getInt("context")
    private val vocab = metadata.getJSONArray("vocab").let { a -> List(a.length()) { a.getString(it) } }
    private val lookup = vocab.withIndex().associate { it.value to it.index }
    private val env = OrtEnvironment.getEnvironment()
    private val session = OrtSession.SessionOptions().use { options ->
        env.createSession(context.assets.open("family_lm.onnx").use { it.readBytes() }, options)
    }

    // Call on a worker thread. Fixed-length export uses causal attention,
    // so padding to the right cannot affect logits at the last real token.
    @Synchronized
    fun generate(prompt: String, count: Int = 64): String {
        val ids = prompt.mapNotNull { lookup[it.toString()] }.takeLast(length).toMutableList()
        require(ids.isNotEmpty()) { "No recognized characters" }
        val output = StringBuilder()
        repeat(count.coerceIn(1, 128)) {
            val window = ids.takeLast(length)
            val input = LongArray(length) { i -> window.getOrElse(i) { 0 }.toLong() }
            val next = OnnxTensor.createTensor(env, LongBuffer.wrap(input), longArrayOf(1, length.toLong())).use { tensor ->
                session.run(mapOf("tokens" to tensor)).use { result ->
                    @Suppress("UNCHECKED_CAST")
                    val logits = (result[0].value as Array<Array<FloatArray>>)[0][window.lastIndex]
                    val max = logits.maxOrNull() ?: error("Empty logits")
                    val probabilities = logits.map { exp((it - max).toDouble()) }
                    var draw = Random.nextDouble() * probabilities.sum()
                    probabilities.indices.firstOrNull { i -> draw -= probabilities[i]; draw <= 0 } ?: probabilities.lastIndex
                }
            }
            ids.add(next)
            output.append(vocab[next])
        }
        return output.toString()
    }

    override fun close() { session.close() }
}
