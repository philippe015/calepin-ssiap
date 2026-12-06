package fr.philou.calepinssiap

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import java.io.File
import java.io.IOException
import java.util.concurrent.locks.ReentrantLock

/** Optional on-device engine. No server, tools, or automatic access to the notebook. */
object SsiapLocalEngine {
    private val lock = ReentrantLock()
    data class Result(val text: String, val backend: String, val elapsedMs: Long, val attempts: String)

    private fun reason(error: Throwable): String {
        val parts = mutableListOf<String>()
        var cause: Throwable? = error
        repeat(3) {
            val current = cause ?: return@repeat
            val message = current.message.orEmpty()
                .replace(Regex("[\\r\\n]+"), " ")
                .replace(Regex("/(?:data|storage)/[^\\s:]+"), "[fichier privé]")
                .take(240)
            val item = current.javaClass.simpleName + if (message.isBlank()) "" else ": " + message
            if (!parts.contains(item)) parts.add(item)
            cause = current.cause
        }
        return parts.joinToString(" / ").take(650)
    }

    @JvmStatic fun answer(context: Context, model: File, prompt: String, mode: String, name: String): Result {
        if (!model.isFile || model.length() < 1_000_000L) throw IOException("Importez un modèle LiteRT-LM compatible.")
        if (!lock.tryLock()) throw IOException("Un traitement IA est déjà en cours.")
        val started = android.os.SystemClock.elapsedRealtime()
        val diagnostics = mutableListOf<String>()
        try {
            for (backendName in AiBackendPolicy.order(mode,name,model.length())) {
                var ready: Engine? = null
                try {
                    val backend = if (backendName == "GPU") Backend.GPU() else Backend.CPU()
                    val candidate = Engine(EngineConfig(
                        modelPath = model.absolutePath,
                        backend = backend,
                        cacheDir = context.cacheDir.absolutePath,
                        maxNumTokens = 2048
                    ))
                    candidate.initialize()
                    ready = candidate
                } catch (e: Exception) {
                    diagnostics.add("$backendName initialisation : "+reason(e))
                }
                // Do not close a candidate whose initialization failed.
                if (ready == null) continue
                try {
                    val answer = ready.createConversation().use { conversation -> conversation.sendMessage(prompt).toString().trim() }
                    if (answer.isEmpty()) throw IOException("Aucun texte généré.")
                    return Result(SsiapTutor.clip(answer,6000),backendName,android.os.SystemClock.elapsedRealtime()-started,diagnostics.joinToString("\n"))
                } catch (e: Exception) {
                    // Distinguish prompt/inference failure from device initialization.
                    throw IOException("$backendName inférence : "+reason(e),e)
                } finally { try { ready.close() } catch (_: Exception) {} }
            }
            throw IOException("Initialisation LiteRT-LM impossible.\n"+diagnostics.joinToString("\n"))
        } catch (e: OutOfMemoryError) { throw IOException("Mémoire insuffisante. Choisissez un modèle plus petit.",e) }
          catch (e: LinkageError) { throw IOException("Bibliothèques natives LiteRT-LM : "+reason(e),e) }
        finally { lock.unlock() }
    }
}
