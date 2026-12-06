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
    @JvmStatic fun answer(context: Context, model: File, prompt: String, gpu: Boolean): String {
        if (!model.isFile || model.length() < 1_000_000L) throw IOException("Importez un modèle LiteRT-LM compatible.")
        if (!lock.tryLock()) throw IOException("Un traitement IA est déjà en cours.")
        try {
            var engine: Engine? = null
            var failure: Exception? = null
            val backends = if (gpu) listOf(Backend.GPU(), Backend.CPU()) else listOf(Backend.CPU())
            for (backend in backends) {
                try {
                    val candidate = Engine(EngineConfig(
                        modelPath = model.absolutePath,
                        backend = backend,
                        cacheDir = context.cacheDir.absolutePath,
                        maxNumTokens = 2048
                    ))
                    candidate.initialize()
                    engine = candidate
                    break
                } catch (e: Exception) { failure = e }
            }
            val ready = engine ?: throw IOException("Initialisation impossible : modèle, mémoire ou pilote incompatible.", failure)
            try {
                val answer = ready.createConversation().use { conversation -> conversation.sendMessage(prompt).toString().trim() }
                if (answer.isEmpty()) throw IOException("Aucun texte généré.")
                return SsiapTutor.clip(answer, 6000)
            } finally { try { ready.close() } catch (_: Exception) {} }
        } catch (e: OutOfMemoryError) { throw IOException("Mémoire insuffisante. Choisissez un modèle plus petit.",e) }
          catch (e: LinkageError) { throw IOException("Moteur natif indisponible sur cet appareil.",e) }
        finally { lock.unlock() }
    }
}
