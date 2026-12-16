package com.example.ui.remote

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

/**
 * Server-driven presentation data. Only these allow-listed primitives are rendered;
 * remote data cannot execute code or introduce arbitrary native behavior.
 */
data class RemoteUiBlock(
    val type: String,
    val title: String = "",
    val body: String = "",
    val buttonLabel: String = "",
    val url: String = ""
)

data class RemoteUiConfig(
    val tabs: Map<String, String> = emptyMap(),
    val subtitles: Map<String, String> = emptyMap(),
    val sections: Map<String, List<RemoteUiBlock>> = emptyMap()
) {
    companion object {
        fun from(data: Map<String, Any>?): RemoteUiConfig {
            if (data == null) return RemoteUiConfig()
            fun stringMap(key: String): Map<String, String> =
                (data[key] as? Map<*, *>)?.entries
                    ?.mapNotNull { (k, v) ->
                        val name = k as? String ?: return@mapNotNull null
                        val value = (v as? String)?.take(80) ?: return@mapNotNull null
                        name to value
                    }?.toMap().orEmpty()

            val rawSections = data["sections"] as? Map<*, *> ?: emptyMap<Any, Any>()
            val sections = rawSections.entries.mapNotNull { (screenKey, rawList) ->
                val key = screenKey as? String ?: return@mapNotNull null
                val list = rawList as? List<*> ?: return@mapNotNull null
                val blocks = list.take(8).mapNotNull { raw ->
                    val map = raw as? Map<*, *> ?: return@mapNotNull null
                    val type = (map["type"] as? String)?.lowercase() ?: return@mapNotNull null
                    if (type !in setOf("notice", "text", "card", "link")) return@mapNotNull null
                    RemoteUiBlock(
                        type = type,
                        title = (map["title"] as? String).orEmpty().take(100),
                        body = (map["body"] as? String).orEmpty().take(500),
                        buttonLabel = (map["buttonLabel"] as? String).orEmpty().take(40),
                        url = (map["url"] as? String).orEmpty().take(500)
                    )
                }
                key to blocks
            }.toMap()
            return RemoteUiConfig(
                tabs = stringMap("tabs"),
                subtitles = stringMap("subtitles"),
                sections = sections
            )
        }
    }
}

class RemoteUiConfigRepository(context: Context) {
    private val databaseId = context.applicationContext.getString(
        com.example.R.string.firestore_database_id
    )
    private val firestore = FirebaseFirestore.getInstance(databaseId)

    fun listen(onChange: (RemoteUiConfig) -> Unit): ListenerRegistration =
        firestore.collection("appConfig").document("publicUi")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                if (!snapshot.exists()) {
                    onChange(RemoteUiConfig())
                    return@addSnapshotListener
                }
                onChange(RemoteUiConfig.from(snapshot.data))
            }
}

@Composable
fun rememberRemoteUiConfig(context: Context): RemoteUiConfig {
    var config by androidx.compose.runtime.remember { mutableStateOf(RemoteUiConfig()) }
    DisposableEffect(context) {
        val registration = RemoteUiConfigRepository(context).listen { config = it }
        onDispose { registration.remove() }
    }
    return config
}

@Composable
fun RemoteUiSections(screen: String, config: RemoteUiConfig, modifier: Modifier = Modifier) {
    val blocks = config.sections[screen].orEmpty()
    if (blocks.isEmpty()) return
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEach { block ->
            when (block.type) {
                "notice" -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (block.title.isNotBlank()) Text(block.title, style = MaterialTheme.typography.titleSmall)
                        if (block.body.isNotBlank()) Text(block.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                "text" -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (block.title.isNotBlank()) Text(block.title, style = MaterialTheme.typography.titleMedium)
                    if (block.body.isNotBlank()) Text(block.body, style = MaterialTheme.typography.bodyMedium)
                }
                "card", "link" -> Card(
                    modifier = Modifier.fillMaxWidth().then(
                        if (block.type == "link" && block.url.startsWith("https://")) {
                            Modifier.clickable { uriHandler.openUri(block.url) }
                        } else Modifier
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (block.title.isNotBlank()) Text(block.title, style = MaterialTheme.typography.titleSmall)
                        if (block.body.isNotBlank()) Text(block.body, style = MaterialTheme.typography.bodyMedium)
                        if (block.buttonLabel.isNotBlank() && block.url.startsWith("https://")) {
                            TextButton(onClick = { uriHandler.openUri(block.url) }) {
                                Text(block.buttonLabel)
                            }
                        }
                    }
                }
            }
        }
    }
}
