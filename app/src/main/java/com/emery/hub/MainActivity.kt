package com.emery.hub

import android.app.ActivityOptions
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.LruCache
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    private var refresh by mutableIntStateOf(0)
    private var resumedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fundo e barras ja no tema guardado antes do primeiro quadro:
        // o tema padrao e claro e a janela nascia preta, piscando na
        // abertura.
        val storedTheme = getSharedPreferences("ehub", MODE_PRIVATE)
            .getString("theme", "LIGHT")
        val night = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val dark = storedTheme == "DARK" || (storedTheme == "SYSTEM" && night)
        val bg = if (dark) 0xFF0B0B0E.toInt() else 0xFFF5F5F7.toInt()
        window.setBackgroundDrawable(ColorDrawable(bg))
        window.statusBarColor = bg
        window.navigationBarColor = bg
        // A abertura do sistema nao pode interferir no efeito de imersao:
        // nenhuma animacao de janela ao abrir ou fechar o e. hub.
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        }
        setContent { HubApp(refresh) }
    }

    override fun onPause() {
        super.onPause()
        if (Build.VERSION.SDK_INT < 34) {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    override fun onResume() {
        super.onResume()
        if (resumedOnce) refresh++ else resumedOnce = true
    }
}

// ---------------------------------------------------------------- dados

private data class Game(
    val pkg: String,
    val name: String,
    val lastPlayed: Long,
    val installedAt: Long,
    val updatedAt: Long,
    val isGameCategory: Boolean,
    // Atividade de launcher resolvida: nome, icone e destino de abertura
    // vem dela, para nao mostrar um nome e abrir outra entrada do pacote.
    val component: String,
    val iconRes: Int,
    val isSystem: Boolean,
    // Nome sem acento e em minusculas, calculado uma vez na carga:
    // ordenacao alfabetica e busca nao chamam lowercase a cada comparacao
    // e acento nao joga o jogo para depois do Z.
    val nameNorm: String
)

private fun normalizeName(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale("pt", "BR"))

private enum class SortMode { ALPHA, PLAYED, INSTALLED, MANUAL }

private enum class ThemeMode { LIGHT, DARK, SYSTEM }

private class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("ehub", Context.MODE_PRIVATE)

    var theme: ThemeMode
        get() = runCatching { ThemeMode.valueOf(sp.getString("theme", "LIGHT")!!) }
            .getOrDefault(ThemeMode.LIGHT)
        set(v) = sp.edit().putString("theme", v.name).apply()

    var sort: SortMode
        get() = runCatching { SortMode.valueOf(sp.getString("sort", "PLAYED")!!) }
            .getOrDefault(SortMode.PLAYED)
        set(v) = sp.edit().putString("sort", v.name).apply()

    private fun set(key: String): MutableSet<String> =
        (sp.getStringSet(key, emptySet()) ?: emptySet()).toMutableSet()

    private fun saveSet(key: String, value: Set<String>) =
        sp.edit().putStringSet(key, value).apply()

    val pinned: MutableSet<String> get() = set("pinned")
    val hidden: MutableSet<String> get() = set("hidden")
    val added: MutableSet<String> get() = set("added")

    fun savePinned(v: Set<String>) = saveSet("pinned", v)
    fun saveHidden(v: Set<String>) = saveSet("hidden", v)
    fun saveAdded(v: Set<String>) = saveSet("added", v)

    // Ordem manual do arrastar para organizar. Nome de pacote nao leva
    // virgula, entao a lista inteira cabe numa unica preferencia.
    val manualOrder: List<String>
        get() = sp.getString("manualOrder", "")
            ?.split(',')
            ?.filter { it.isNotBlank() }
            ?.distinct()
            ?: emptyList()

    fun saveManualOrder(v: List<String>) =
        sp.edit().putString("manualOrder", v.distinct().joinToString(",")).apply()

    // Jogo desinstalado nao guarda estado para sempre: sem esta limpeza,
    // reinstalar meses depois ressuscitava removido, fixado, posicao
    // manual e ultima abertura antigos, e as chaves opened: cresciam
    // sem limite. So limpa com a lista carregada de verdade.
    fun pruneMissing(installed: Set<String>) {
        if (installed.isEmpty()) return
        val editor = sp.edit()
        var changed = false
        for (key in listOf("pinned", "hidden", "added")) {
            val current = set(key)
            val kept = current.intersect(installed)
            if (kept.size != current.size) {
                editor.putStringSet(key, kept)
                changed = true
            }
        }
        val order = manualOrder
        val keptOrder = order.filter { it in installed }
        if (keptOrder.size != order.size) {
            editor.putString("manualOrder", keptOrder.joinToString(","))
            changed = true
        }
        for (key in sp.all.keys) {
            if (key.startsWith("opened:") &&
                key.removePrefix("opened:") !in installed
            ) {
                editor.remove(key)
                changed = true
            }
        }
        if (changed) editor.apply()
    }

    fun openedAt(pkg: String): Long = sp.getLong("opened:$pkg", 0L)
    fun recordOpened(pkg: String) =
        sp.edit().putLong("opened:$pkg", System.currentTimeMillis()).apply()
}

// Jogo adicionado na mao entra como primeiro dos nao fixados, como no
// Gaming Hub: sai da posicao antiga na ordem manual, se tinha uma, e
// entra logo depois dos fixados que ja estao nela. Quem esta fixado nao
// sai do lugar: na grade ele forma o primeiro grupo em qualquer
// ordenacao, e a posicao do novo so e comparada com a dos nao fixados,
// entao fixado fora desta lista tambem continua na frente dele.
// Adicionar outro depois coloca esse outro na frente, o mais novo
// primeiro.
private fun manualOrderWithAddedFirst(
    order: List<String>,
    pinned: Set<String>,
    pkg: String
): List<String> {
    val rest = order.distinct().filter { it != pkg }
    val at = rest.indexOfFirst { it !in pinned }
    return if (at < 0) rest + pkg
    else rest.subList(0, at) + pkg + rest.subList(at, rest.size)
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (android.os.Build.VERSION.SDK_INT >= 29) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
        )
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun lastUsedByPackage(context: Context): Map<String, Long> {
    if (!hasUsageAccess(context)) return emptyMap()
    val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val end = System.currentTimeMillis()
    val begin = end - 3L * 365 * 24 * 60 * 60 * 1000
    return try {
        // Balde anual: poucos registros e o lastTimeUsed continua exato.
        manager.queryUsageStats(UsageStatsManager.INTERVAL_YEARLY, begin, end)
            .groupBy { it.packageName }
            .mapValues { (_, stats) -> stats.maxOf { it.lastTimeUsed } }
    } catch (e: Exception) {
        emptyMap()
    }
}

// Icones padronizados como no Game Hub da Samsung: as duas camadas do icone
// adaptativo (fundo e frente) recortadas no mesmo quadrado arredondado.
// O icone adaptativo tem 108 de area total e 72 visiveis; desenhar as camadas
// em 108/72 do tamanho e recortar o centro reproduz o recorte do sistema.
//
// Nada de fundo branco forcado: era ele que virava a moldura branca em volta
// dos jogos sem camada de fundo e dos icones legados. Onde a arte nao cobre
// a borda, o fundo sai da cor da propria borda da arte; onde a borda e
// transparente, o icone aparece sem moldura nenhuma.
//
// Encaixe na moldura: nem todo jogo entrega a arte preenchendo o quadro.
// Icone legado com margem transparente, camada de fundo recuada e frente
// sem fundo apareciam menores que os vizinhos, fora do padrao. Antes de
// desenhar no tamanho final, uma prova pequena mede onde a arte opaca
// realmente esta; se ela nao preenche o quadro, o desenho final amplia e
// centraliza essa area ate encostar na moldura, sem deformar (a escala e a
// mesma nos dois eixos) e desenhando a arte de novo no tamanho final, para
// nao perder qualidade ampliando bitmap pronto. Icone que ja preenche o
// quadro, o caso normal do adaptativo, sai intocado, no recorte do sistema.
private fun borderColor(bitmap: Bitmap, bounds: android.graphics.Rect): Int? {
    val buckets = HashMap<Int, IntArray>()
    var sampled = 0
    var opaque = 0
    fun sample(x: Int, y: Int) {
        sampled++
        val color = bitmap.getPixel(x, y)
        if (android.graphics.Color.alpha(color) < 200) return
        opaque++
        val r = android.graphics.Color.red(color)
        val g = android.graphics.Color.green(color)
        val b = android.graphics.Color.blue(color)
        val bucket = buckets.getOrPut(((r shr 5) shl 6) or ((g shr 5) shl 3) or (b shr 5)) {
            IntArray(4)
        }
        bucket[0]++
        bucket[1] += r
        bucket[2] += g
        bucket[3] += b
    }
    // Perimetro logo dentro da area da arte: e a cor que o proprio icone
    // mostra na borda, para preencher o que sobrar da moldura sem inventar
    // branco. Arte solta sobre transparente tem perimetro transparente e
    // nao ganha fundo nenhum.
    val left = minOf(bounds.left + 3, bounds.right - 1)
    val top = minOf(bounds.top + 3, bounds.bottom - 1)
    val right = maxOf(bounds.right - 4, left)
    val bottom = maxOf(bounds.bottom - 4, top)
    var x = left
    while (x <= right) {
        sample(x, top)
        sample(x, bottom)
        x += 3
    }
    var y = top
    while (y <= bottom) {
        sample(left, y)
        sample(right, y)
        y += 3
    }
    if (sampled == 0 || opaque < sampled * 0.35f) return null
    val best = buckets.values.maxByOrNull { it[0] } ?: return null
    return android.graphics.Color.rgb(best[1] / best[0], best[2] / best[0], best[3] / best[0])
}

// Onde a arte opaca realmente esta dentro do quadro, com a direita e a
// parte de baixo exclusivas. Sombra suave fica abaixo do limiar e nao
// segura o icone pequeno.
private fun contentBounds(bitmap: Bitmap): android.graphics.Rect? {
    var left = bitmap.width
    var top = bitmap.height
    var right = -1
    var bottom = -1
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            if (android.graphics.Color.alpha(bitmap.getPixel(x, y)) >= 160) {
                if (x < left) left = x
                if (x > right) right = x
                if (y < top) top = y
                if (y > bottom) bottom = y
            }
            x += 1
        }
        y += 1
    }
    if (right < 0) return null
    return android.graphics.Rect(
        maxOf(0, left - 2),
        maxOf(0, top - 2),
        minOf(bitmap.width, right + 3),
        minOf(bitmap.height, bottom + 3)
    )
}

private fun drawIconRaw(
    canvas: Canvas,
    drawable: android.graphics.drawable.Drawable,
    size: Int
) {
    if (drawable is AdaptiveIconDrawable) {
        val layer = size * 108 / 72
        val offset = (size - layer) / 2
        drawable.background?.let { background ->
            background.setBounds(offset, offset, offset + layer, offset + layer)
            background.draw(canvas)
        }
        drawable.foreground?.let { foreground ->
            foreground.setBounds(offset, offset, offset + layer, offset + layer)
            foreground.draw(canvas)
        }
    } else {
        // Jogo antigo, sem icone adaptativo: proporcao original respeitada,
        // arte nao quadrada entra inteira sem esticar.
        val intrinsicWidth = drawable.intrinsicWidth
        val intrinsicHeight = drawable.intrinsicHeight
        if (intrinsicWidth > 0 && intrinsicHeight > 0) {
            val scale = minOf(
                size / intrinsicWidth.toFloat(),
                size / intrinsicHeight.toFloat()
            )
            val width = (intrinsicWidth * scale).roundToInt().coerceAtLeast(1)
            val height = (intrinsicHeight * scale).roundToInt().coerceAtLeast(1)
            val left = (size - width) / 2
            val top = (size - height) / 2
            drawable.setBounds(left, top, left + width, top + height)
        } else {
            drawable.setBounds(0, 0, size, size)
        }
        drawable.draw(canvas)
    }
}

private fun renderIcon(drawable: android.graphics.drawable.Drawable): Bitmap {
    // 384 px para uma celula de uns 297 px fisicos no S21 FE: sobra
    // resolucao para a grade exibir a arte na qualidade dela, sem o custo
    // de guardar bitmap gigante de cada jogo.
    val size = 384
    val probeSize = 192
    val probe = Bitmap.createBitmap(probeSize, probeSize, Bitmap.Config.ARGB_8888)
    drawIconRaw(Canvas(probe), drawable, probeSize)
    val bounds = contentBounds(probe)
    val fill = bounds?.let { borderColor(probe, it) }
    probe.recycle()

    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val radius = size * 0.195f
    canvas.clipPath(Path().apply {
        addRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), radius, radius, Path.Direction.CW)
    })
    if (fill != null) canvas.drawColor(fill)
    if (bounds == null) {
        drawIconRaw(canvas, drawable, size)
        return bitmap
    }
    val widthFraction = bounds.width() / probeSize.toFloat()
    val heightFraction = bounds.height() / probeSize.toFloat()
    val fit = (1f / maxOf(widthFraction, heightFraction)).coerceIn(1f, 2.5f)
    if (fit <= 1.02f) {
        drawIconRaw(canvas, drawable, size)
    } else {
        val centerX = (bounds.left + bounds.width() / 2f) / probeSize
        val centerY = (bounds.top + bounds.height() / 2f) / probeSize
        canvas.save()
        canvas.translate(size / 2f, size / 2f)
        canvas.scale(fit, fit)
        canvas.translate(-centerX * size, -centerY * size)
        drawIconRaw(canvas, drawable, size)
        canvas.restore()
    }
    return bitmap
}

// Cache de icones na memoria e no disco: depois da primeira abertura, os
// icones vem do cache e a grade aparece na hora. A chave leva a data de
// atualizacao do jogo, entao icone novo de uma atualizacao substitui o velho.
private object IconCache {
    // Teto de memoria: cada icone de 384 px ocupa cerca de 0,56 MiB, e
    // sem limite os 57 jogos mais os candidatos de Adicionar jogos
    // passavam de 100 MiB residentes. 24 MiB guardam a grade inteira e
    // o resto volta do disco quando precisar.
    val memory = object : LruCache<String, ImageBitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int =
            value.width * value.height * 4 / 1024
    }
    val locks = ConcurrentHashMap<String, Any>()
    // v5: icone da atividade de launcher, nao so do aplicativo; a chave
    // leva o recurso para troca de icone por alias nao ficar velha.
    fun key(game: Game) = "v5-${game.pkg}-${game.updatedAt}-${game.iconRes}"
}

// A arte do icone na maior densidade que o jogo entrega, e nao na
// densidade da tela. Era isso que deixava os icones borrados, parecendo
// 360p: getApplicationIcon entrega o icone no tamanho da densidade do
// aparelho, uns 420 dpi no S21 FE, ou seja, camada de uns 283 px com so
// 189 px visiveis, e a celula da grade tem uns 297 px fisicos. A arte era
// ampliada mais de uma vez e meia para preencher a celula. Pedindo a
// densidade xxxhdpi, a maior que os jogos entregam, a camada vem com
// 432 px e 288 px visiveis, praticamente o tamanho da celula, e o
// desenho de 384 px exibido em 297 px preserva esse detalhe. E o mesmo
// pedido que um launcher faz, LauncherActivityInfo.getIcon(densidade),
// e a densidade chega nas duas camadas do icone adaptativo. Jogo sem
// recurso de icone ou qualquer falha cai para o caminho antigo.
private fun loadIconDrawable(
    context: Context,
    game: Game
): android.graphics.drawable.Drawable {
    val pm = context.packageManager
    try {
        val appInfo = pm.getApplicationInfo(game.pkg, 0)
        val iconRes = if (game.iconRes != 0) game.iconRes else appInfo.icon
        if (iconRes != 0) {
            pm.getResourcesForApplication(appInfo)
                .getDrawableForDensity(
                    iconRes, DisplayMetrics.DENSITY_XXXHIGH, null
                )
                ?.let { return it }
        }
    } catch (e: Exception) {
        // Cai para o icone na densidade da tela, como antes.
    }
    return pm.getApplicationIcon(game.pkg)
}

private fun loadIcon(context: Context, game: Game): ImageBitmap? {
    val key = IconCache.key(game)
    IconCache.memory.get(key)?.let { return it }
    val lock = IconCache.locks.getOrPut(key) { Any() }
    synchronized(lock) {
        IconCache.memory.get(key)?.let { return it }
        val dir = File(context.cacheDir, "icons")
        val file = File(dir, "$key.png")
        try {
            if (file.exists()) {
                val options = BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                    inScaled = false
                }
                BitmapFactory.decodeFile(file.absolutePath, options)?.let { cached ->
                    val image = cached.asImageBitmap()
                    IconCache.memory.put(key, image)
                    return image
                }
            }
            val drawable = loadIconDrawable(context, game)
            val bitmap = renderIcon(drawable)
            try {
                dir.mkdirs()
                // Escrita atomica: morrer no meio nao deixa PNG parcial
                // no lugar do icone bom.
                val tmp = File(dir, "$key.png.tmp")
                FileOutputStream(tmp).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                if (!tmp.renameTo(file)) tmp.delete()
            } catch (e: Exception) {
                // Sem cache no disco o icone continua valendo nesta sessao.
            }
            val image = bitmap.asImageBitmap()
            IconCache.memory.put(key, image)
            return image
        } catch (e: Throwable) {
            // Nem falta de memoria ao desenhar pode derrubar o hub:
            // o jogo fica com o espaco reservado e a inicial do nome.
            return null
        } finally {
            IconCache.locks.remove(key, lock)
        }
    }
}

private fun pruneIconCache(context: Context, games: List<Game>) {
    try {
        val keep = games.map { "${IconCache.key(it)}.png" }.toSet()
        File(context.cacheDir, "icons").listFiles()?.forEach { file ->
            if (file.name !in keep) file.delete()
        }
    } catch (e: Exception) {
        // Limpeza do cache nunca pode derrubar o app.
    }
}

@Composable
private fun rememberIcon(game: Game): ImageBitmap? {
    val context = LocalContext.current
    var icon by remember(game.pkg, game.updatedAt) {
        mutableStateOf(IconCache.memory.get(IconCache.key(game)))
    }
    LaunchedEffect(game.pkg, game.updatedAt) {
        if (icon == null) {
            icon = withContext(Dispatchers.IO) { loadIcon(context, game) }
        }
    }
    return icon
}

// So os dados dos aplicativos, sem icone: a grade aparece assim que isto
// termina, e cada icone entra pelo cache em paralelo. Antes, o icone de
// todos os aplicativos do aparelho era desenhado um por um antes de a
// tela mostrar qualquer jogo, e era isso que demorava.
private suspend fun loadApps(context: Context, prefs: Prefs): List<Game> = coroutineScope {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val usageDeferred = async(Dispatchers.IO) { lastUsedByPackage(context) }
    val seen = mutableSetOf<String>()
    val resolves = pm.queryIntentActivities(intent, 0).filter { resolve ->
        val pkg = resolve.activityInfo.applicationInfo.packageName
        pkg != context.packageName && seen.add(pkg)
    }
    val usage = usageDeferred.await()
    resolves.chunked(24).map { chunk ->
        async(Dispatchers.IO) {
            chunk.mapNotNull { resolve ->
                // Um aplicativo problematico nao derruba a lista inteira.
                try {
                    val appInfo = resolve.activityInfo.applicationInfo
                    val pkg = appInfo.packageName
                    val packageInfo = try {
                        pm.getPackageInfo(pkg, 0)
                    } catch (e: Exception) {
                        null
                    }
                    val name = resolve.loadLabel(pm).toString().ifBlank { pkg }
                    Game(
                        pkg = pkg,
                        name = name,
                        // Carimbo no futuro, relogio adiantado e depois
                        // corrigido, nao congela o jogo no topo.
                        lastPlayed = minOf(
                            maxOf(usage[pkg] ?: 0L, prefs.openedAt(pkg)),
                            System.currentTimeMillis()
                        ),
                        installedAt = packageInfo?.firstInstallTime ?: 0L,
                        updatedAt = packageInfo?.lastUpdateTime ?: 0L,
                        // Jogo antigo declara isGame sem appCategory:
                        // os dois sinais valem como jogo.
                        isGameCategory = appInfo.category ==
                            ApplicationInfo.CATEGORY_GAME ||
                            (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0,
                        component = resolve.activityInfo.name,
                        iconRes = resolve.activityInfo.iconResource,
                        isSystem = (appInfo.flags and
                            ApplicationInfo.FLAG_SYSTEM) != 0,
                        nameNorm = normalizeName(name)
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }
    }.awaitAll().flatten()
}

private fun formatLastPlayed(time: Long, usageGranted: Boolean = true): String {
    // Sem acesso ao uso, zero quer dizer nao sei, nao nunca jogado.
    if (time <= 0L) return if (usageGranted) "Ainda não jogado" else "Sem registro"
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = time }
    fun dayStart(c: Calendar) = Calendar.getInstance().apply {
        set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val days = ((dayStart(now) - dayStart(then)) / 86_400_000L).toInt()
    val hour = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(time)
    return when {
        days <= 0 -> "Hoje, $hour"
        days == 1 -> "Ontem, $hour"
        days < 7 -> "Há $days dias"
        days < 14 -> "Há 1 semana"
        days < 30 -> "Há ${days / 7} semanas"
        days < 60 -> "Há 1 mês"
        days < 365 -> "Há ${days / 30} meses"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(time)
    }
}

// ---------------------------------------------------------------- tema

@Immutable
private data class Palette(
    val bg: Color, val text: Color, val muted: Color, val faint: Color,
    val menuBg: Color, val menuLine: Color, val press: Color, val pillBg: Color
)

private val DarkPalette = Palette(
    bg = Color(0xFF0B0B0E), text = Color(0xFFF5F5F7), muted = Color(0xFF9B9BA4),
    faint = Color(0xFF6E6E78), menuBg = Color(0xFF1E1E24),
    menuLine = Color.White.copy(alpha = 0.10f), press = Color.White.copy(alpha = 0.08f),
    pillBg = Color(0xFF202026)
)

private val LightPalette = Palette(
    bg = Color(0xFFF5F5F7), text = Color(0xFF141419), muted = Color(0xFF62626C),
    faint = Color(0xFF8A8A94), menuBg = Color.White,
    menuLine = Color(0xFF141419).copy(alpha = 0.08f),
    press = Color(0xFF141419).copy(alpha = 0.06f), pillBg = Color.White
)

// Azul da identidade emery., o mesmo do ry no logo. Era dois azuis no
// app, o da identidade e um generico nos botoes e marcas; fica um so.
private val EmeryBlue = Color(0xFF0066FF)

// Inter Tight, a tipografia da identidade visual emery.,
// baixada uma vez pelo Google Fonts.
private val FontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
private val InterTight = GoogleFont("Inter Tight")
// So os pesos que cabecalho e marca usam: cada peso a mais era um
// download a mais do Google Fonts sem uso nenhum.
private val EmeryFont = FontFamily(
    Font(googleFont = InterTight, fontProvider = FontProvider, weight = FontWeight.Light),
    Font(googleFont = InterTight, fontProvider = FontProvider, weight = FontWeight.Medium)
)

// ------------------------------------------------------- efeito imersao
//
// Efeito aprovado pelo Emerson na previa: ao tocar num jogo, a grade vem
// na direcao do usuario a partir do icone tocado, os outros icones se
// soltam pelos lados com variacao natural, o tocado vem para a frente, o
// fundo escurece e o jogo abre direto no fim, sem tela de transicao e sem
// a animacao de abertura do Android por cima. Na volta ao e. hub, os
// icones convergem de volta para os lugares deles. Tempos e curvas sao os
// da previa aprovada: avanco de 460 ms, volta de 430 ms, curvas moldadas
// a mao, quase nada no comeco e acelerando conforme passa pelo usuario,
// opacidade segurando ate tarde. So transformacao e opacidade, sem
// desfoque nem sombra animada, para rodar leve.

// Gestos do sistema vencem sempre. Voltar nasce arrastando da margem
// lateral e inicio da margem inferior; o Android as vezes entrega o
// toque e a soltada para o aplicativo antes de tomar o gesto, e a
// soltada dentro da celula, antes do limiar de arrasto, virava clique
// e abria o jogo da borda ou de baixo. Toque nascido na faixa da
// margem nunca e da celula, e deslize curto para dentro ou para cima
// perto da margem tambem nao vira toque. Toque normal no icone, longe
// da margem ou sem deslize, continua abrindo igual.
internal fun startsInSystemGestureZone(
    down: Offset, root: IntSize,
    leftEdge: Float, rightEdge: Float, bottomEdge: Float
): Boolean =
    root.width > 0 && root.height > 0 && (
        down.x <= leftEdge ||
            down.x >= root.width - rightEdge ||
            down.y >= root.height - bottomEdge
        )

internal fun tapSurvivesSystemGesture(
    down: Offset, up: Offset, root: IntSize,
    leftEdge: Float, rightEdge: Float, bottomEdge: Float,
    touchSlop: Float
): Boolean {
    if (startsInSystemGestureZone(down, root, leftEdge, rightEdge, bottomEdge)) {
        return false
    }
    val dx = up.x - down.x
    val dy = up.y - down.y
    if (sqrt(dx * dx + dy * dy) > touchSlop) return false
    // Perto da margem, deslize de metade do limiar ja e gesto do
    // sistema comecando, nao toque: para dentro nas laterais e para
    // cima embaixo. Sem deslize, o toque perto da margem abre normal.
    val half = touchSlop / 2f
    val fromLeft = down.x <= leftEdge * 2f && dx > half
    val fromRight = down.x >= root.width - rightEdge * 2f && dx < -half
    val fromBottom = down.y >= root.height - bottomEdge * 2f && dy < -half
    return !(fromLeft || fromRight || fromBottom)
}

private data class Flight(
    val tx: Float, val ty: Float, val px: Float, val py: Float,
    val ry: Float, val rx: Float, val rz: Float, val scale: Float,
    val delayOut: Float, val durationOut: Float,
    val delayBack: Float, val durationBack: Float
)

private data class ImmersionCell(
    val game: Game, val rect: Rect, val flight: Flight, val tapped: Boolean
)

private data class Immersion(
    val tappedCenter: Offset,
    val cells: List<ImmersionCell>,
    val chrome: List<Flight>,
    val brand: Flight,
    // Fim real da volta: o maior atraso mais duracao entre icones,
    // cabecalho, marca, veu e zoom. Na previa a volta espera o voo mais
    // longo terminar; aqui a animacao era cortada nos 430 ms nominais
    // com icones ainda fora do lugar, e o desvanecer de 140 ms por cima
    // escondia o resto desenhando as duas grades ao mesmo tempo. Era a
    // caida travada e nada natural que o Emerson sentiu.
    val returnTotal: Float
)

// Curvas da previa com velocidade continua. A interpolacao reta entre
// os pontos moldados mudava a velocidade de repente em cada ponto, e a
// caida dos icones parecia travada, aos trancos. A cubica monotona
// passa pelos mesmos pontos, sem passar do valor vizinho, e a
// velocidade varia sem salto. Tangentes calculadas uma vez so.
private class SmoothCurve(
    private val offsets: FloatArray, private val values: FloatArray
) {
    private val tangents = FloatArray(values.size)

    init {
        val n = values.size
        val slopes = FloatArray(n - 1) { i ->
            (values[i + 1] - values[i]) / (offsets[i + 1] - offsets[i])
        }
        tangents[0] = slopes[0]
        tangents[n - 1] = slopes[n - 2]
        for (i in 1 until n - 1) {
            tangents[i] = if (slopes[i - 1] * slopes[i] <= 0f) {
                0f
            } else {
                val h0 = offsets[i] - offsets[i - 1]
                val h1 = offsets[i + 1] - offsets[i]
                val w1 = 2f * h1 + h0
                val w2 = h1 + 2f * h0
                (w1 + w2) / (w1 / slopes[i - 1] + w2 / slopes[i])
            }
        }
    }

    fun at(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        for (i in 1 until offsets.size) {
            if (clamped <= offsets[i]) {
                val h = offsets[i] - offsets[i - 1]
                val f = if (h <= 0f) 0f else (clamped - offsets[i - 1]) / h
                val f2 = f * f
                val f3 = f2 * f
                return (2f * f3 - 3f * f2 + 1f) * values[i - 1] +
                    (f3 - 2f * f2 + f) * h * tangents[i - 1] +
                    (-2f * f3 + 3f * f2) * values[i] +
                    (f3 - f2) * h * tangents[i]
            }
        }
        return values.last()
    }
}

private val OUT_OFF = floatArrayOf(0f, .18f, .38f, .58f, .78f, 1f)
private val OUT_TRAVEL = SmoothCurve(OUT_OFF, floatArrayOf(0f, .035f, .13f, .32f, .62f, 1f))
private val OUT_SCALE = SmoothCurve(OUT_OFF, floatArrayOf(0f, .02f, .09f, .26f, .58f, 1f))
private val OUT_OP = SmoothCurve(OUT_OFF, floatArrayOf(1f, 1f, .98f, .93f, .6f, 0f))
private val BACK_OFF = floatArrayOf(0f, .2f, .42f, .64f, .82f, .93f, 1f)
private val BACK_TRAVEL = SmoothCurve(BACK_OFF, floatArrayOf(1f, .66f, .38f, .17f, .045f, -.012f, 0f))
private val BACK_SCALE = SmoothCurve(BACK_OFF, floatArrayOf(1f, .7f, .42f, .18f, .04f, -.008f, 0f))
private val BACK_OP = SmoothCurve(BACK_OFF, floatArrayOf(0f, .3f, .68f, .93f, 1f, 1f, 1f))
private val TAP_OFF = floatArrayOf(0f, .22f, .45f, .68f, .86f, 1f)
private val TAP_TRAVEL = SmoothCurve(TAP_OFF, floatArrayOf(0f, .03f, .13f, .36f, .72f, 1.12f))
private val TAP_SCALE = SmoothCurve(TAP_OFF, floatArrayOf(0f, .03f, .14f, .4f, .75f, 1.14f))
private val TAP_OP = SmoothCurve(TAP_OFF, floatArrayOf(1f, 1f, 1f, 1f, .88f, 0f))
private val VEIL_OUT = SmoothCurve(
    floatArrayOf(0f, .32f, .62f, .86f, 1f), floatArrayOf(0f, .06f, .3f, .7f, 1f)
)
private val VEIL_BACK = SmoothCurve(
    floatArrayOf(0f, .3f, .62f, .86f, 1f), floatArrayOf(1f, .62f, .24f, .05f, 0f)
)
private val ZOOM_OUT = SmoothCurve(
    floatArrayOf(0f, .3f, .62f, .85f, 1f),
    floatArrayOf(1f, 1.012f, 1.045f, 1.085f, 1.12f)
)

// Variacao deterministica por icone: cada um se solta no seu ritmo, sem
// sincronia robotica e sem sorteio a cada toque.
private fun vary(seed: Int): Float {
    val x = sin(seed * 127.1 + 311.7) * 43758.5453
    return (x - kotlin.math.floor(x)).toFloat()
}

private fun interp(offsets: FloatArray, values: FloatArray, t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    for (i in 1 until offsets.size) {
        if (clamped <= offsets[i]) {
            val span = offsets[i] - offsets[i - 1]
            val f = if (span <= 0f) 0f else (clamped - offsets[i - 1]) / span
            return values[i - 1] + (values[i] - values[i - 1]) * f
        }
    }
    return values.last()
}

private fun androidx.compose.ui.graphics.GraphicsLayerScope.applyFlight(
    flight: Flight, progress: Float, returning: Boolean, tapped: Boolean,
    camera: Float, returnTotal: Float
) {
    val total = if (returning) returnTotal else 460f
    val delay = if (returning) flight.delayBack else flight.delayOut
    val duration = if (returning) flight.durationBack else flight.durationOut
    val t = ((progress * total - delay) / duration).coerceIn(0f, 1f)
    val travel: Float
    val scaleFrac: Float
    val opacity: Float
    when {
        returning -> {
            travel = BACK_TRAVEL.at(t)
            scaleFrac = BACK_SCALE.at(t)
            opacity = BACK_OP.at(t)
        }
        tapped -> {
            travel = TAP_TRAVEL.at(t)
            scaleFrac = TAP_SCALE.at(t)
            opacity = TAP_OP.at(t)
        }
        else -> {
            travel = OUT_TRAVEL.at(t)
            scaleFrac = OUT_SCALE.at(t)
            opacity = OUT_OP.at(t)
        }
    }
    translationX = flight.tx * travel + flight.px * travel * travel
    translationY = flight.ty * travel + flight.py * travel * travel
    rotationY = flight.ry * scaleFrac
    rotationX = flight.rx * scaleFrac
    rotationZ = flight.rz * travel
    val startScale = if (tapped && !returning) 0.965f else 1f
    val s = startScale + (flight.scale - startScale) * scaleFrac
    scaleX = s
    scaleY = s
    alpha = opacity
    cameraDistance = camera
}

private fun veilAlpha(progress: Float, returning: Boolean, returnTotal: Float): Float =
    if (returning) {
        val t = ((progress * returnTotal - 51.6f) / 430f).coerceIn(0f, 1f)
        VEIL_BACK.at(t)
    } else {
        VEIL_OUT.at(progress)
    }

private fun screenZoom(progress: Float, returning: Boolean, returnTotal: Float): Float =
    if (returning) {
        val t = ((progress * returnTotal - 43f) / 430f).coerceIn(0f, 1f)
        1f + 0.12f * BACK_SCALE.at(t)
    } else {
        ZOOM_OUT.at(progress)
    }

// ------------------------------------------------------- janelinha viva
//
// Animacao aprovada pelo Emerson na previa Viva: a janelinha cresce a
// partir da pontinha ancorada no icone, escala de 0,76 com respiro ate
// 1,025 e assenta, itens em cascata leve a partir do icone, fundo
// escurecendo suave e o icone pressionado respirando junto. Abrir leva
// 345 ms, fechar 240 ms pelo caminho inverso, com o respiro de saida.
// So transformacao e opacidade lidas dentro dos graphicsLayer, sem
// recompor a tela a cada quadro. Interromper no meio, arrastando ou
// segurando de novo, parte do quadro atual e mistura para o novo caminho
// em 90 ms, sem salto seco.

private data class SheetVisual(
    val scale: Float, val shiftDp: Float, val alpha: Float,
    val scrim: Float, val iconScale: Float
)

private data class SheetItemVisual(
    val scale: Float, val shiftDp: Float, val alpha: Float
)

private val SHEET_EASE_OUT = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val SHEET_EASE_IN = CubicBezierEasing(0.5f, 0f, 0.75f, 0f)

private val SHEET_OFF = floatArrayOf(0f, .38f, .68f, .86f, 1f)
private val SHEET_SCALE = floatArrayOf(.76f, .94f, 1.025f, .996f, 1f)
private val SHEET_SHIFT = floatArrayOf(24f, 8f, -2f, .5f, 0f)
private val SHEET_ALPHA = floatArrayOf(0f, .6f, .97f, 1f, 1f)
private val SHEET_SCRIM_OFF = floatArrayOf(0f, .45f, 1f)
private val SHEET_SCRIM = floatArrayOf(0f, .55f, 1f)
private val SHEET_ICON_OFF = floatArrayOf(0f, .55f, 1f)
private val SHEET_ICON = floatArrayOf(.93f, 1.045f, 1f)
private val SHEET_CLOSE_OFF = floatArrayOf(0f, 1f / 3f, 2f / 3f, 1f)
private val SHEET_CLOSE_SCALE = floatArrayOf(1f, 1.012f, .94f, .80f)
private val SHEET_CLOSE_SHIFT = floatArrayOf(0f, -2f, 10f, 20f)
private val SHEET_CLOSE_ALPHA = floatArrayOf(1f, 1f, .75f, 0f)
private val SHEET_CLOSE_SCRIM_OFF = floatArrayOf(0f, .55f, 1f)
private val SHEET_CLOSE_SCRIM = floatArrayOf(1f, .45f, 0f)
private val SHEET_ITEM_OFF = floatArrayOf(0f, .6f, 1f)
private val SHEET_ITEM_SCALE = floatArrayOf(.96f, .988f, 1f)
private val SHEET_ITEM_SHIFT = floatArrayOf(14f, 3.5f, 0f)
private val SHEET_ITEM_ALPHA = floatArrayOf(0f, .85f, 1f)

private fun sheetVisualAt(t: Float, closing: Boolean): SheetVisual =
    if (!closing) {
        val scrimT = (t * 345f / 300f).coerceIn(0f, 1f)
        SheetVisual(
            scale = interp(SHEET_OFF, SHEET_SCALE, t),
            shiftDp = interp(SHEET_OFF, SHEET_SHIFT, t),
            alpha = interp(SHEET_OFF, SHEET_ALPHA, t),
            scrim = .34f * interp(SHEET_SCRIM_OFF, SHEET_SCRIM, scrimT),
            iconScale = interp(
                SHEET_ICON_OFF, SHEET_ICON, SHEET_EASE_OUT.transform(t)
            )
        )
    } else {
        val q = 1f - t
        val scrimT = (q * 240f / 215f).coerceIn(0f, 1f)
        SheetVisual(
            scale = interp(SHEET_CLOSE_OFF, SHEET_CLOSE_SCALE, q),
            shiftDp = interp(SHEET_CLOSE_OFF, SHEET_CLOSE_SHIFT, q),
            alpha = interp(SHEET_CLOSE_OFF, SHEET_CLOSE_ALPHA, q),
            scrim = .34f * interp(
                SHEET_CLOSE_SCRIM_OFF, SHEET_CLOSE_SCRIM, scrimT
            ),
            iconScale = 1f
        )
    }

// Cinco grupos em cascata: nome, Fixar, Informacoes, Remover e a fileira
// de baixo. O mais perto do icone aparece primeiro; fechar desfaz a
// cascata, o mais longe some primeiro.
private fun sheetItemVisualAt(
    index: Int, t: Float, closing: Boolean, above: Boolean
): SheetItemVisual =
    if (!closing) {
        val order = if (above) 4 - index else index
        val local = ((t * 345f - order * 24f) / 245f).coerceIn(0f, 1f)
        val eased = SHEET_EASE_OUT.transform(local)
        SheetItemVisual(
            scale = interp(SHEET_ITEM_OFF, SHEET_ITEM_SCALE, eased),
            shiftDp = interp(SHEET_ITEM_OFF, SHEET_ITEM_SHIFT, eased),
            alpha = interp(SHEET_ITEM_OFF, SHEET_ITEM_ALPHA, eased)
        )
    } else {
        val q = 1f - t
        val order = if (above) index else 4 - index
        val local = ((q * 240f - order * 12f) / 165f).coerceIn(0f, 1f)
        val eased = SHEET_EASE_IN.transform(local)
        SheetItemVisual(
            scale = 1f - .02f * eased,
            shiftDp = 10f * eased,
            alpha = 1f - eased
        )
    }

private fun blendSheetVisual(
    from: SheetVisual?, to: SheetVisual, blend: Float
): SheetVisual {
    if (from == null || blend >= 1f) return to
    fun mix(a: Float, b: Float) = a + (b - a) * blend
    return SheetVisual(
        mix(from.scale, to.scale), mix(from.shiftDp, to.shiftDp),
        mix(from.alpha, to.alpha), mix(from.scrim, to.scrim),
        mix(from.iconScale, to.iconScale)
    )
}

private fun blendSheetItemVisual(
    from: SheetItemVisual?, to: SheetItemVisual, blend: Float
): SheetItemVisual {
    if (from == null || blend >= 1f) return to
    fun mix(a: Float, b: Float) = a + (b - a) * blend
    return SheetItemVisual(
        mix(from.scale, to.scale), mix(from.shiftDp, to.shiftDp),
        mix(from.alpha, to.alpha)
    )
}

// Acoes da celula num objeto estavel so: lambda nova a cada recomposicao
// fazia todas as celulas visiveis recomporem juntas a cada pilula, menu
// ou selecao. Os campos sao atualizados a cada composicao e lidos no
// gesto, entao o objeto e sempre o mesmo e a celula pode pular.
@Stable
private class CellCallbacks {
    var onClick: (Game) -> Unit = {}
    var onLongClick: (Game, Rect?) -> Unit = { _, _ -> }
    var onDragStart: (Game) -> Unit = {}
    var onDrag: (Game, Offset) -> Boolean = { _, _ -> false }
    var onDragEnd: (Game, Boolean, Boolean) -> Unit = { _, _, _ -> }
    var onPositioned: (String, Rect) -> Unit = { _, _ -> }
    var sheetIconScale: () -> Float = { 1f }
}

private class CoordHolder {
    var cell: LayoutCoordinates? = null
    var icon: LayoutCoordinates? = null
}

// ---------------------------------------------------------------- tela

@Composable
private fun HubApp(refresh: Int) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var theme by remember { mutableStateOf(prefs.theme) }
    val dark = when (theme) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    var sort by remember { mutableStateOf(prefs.sort) }
    val palette = if (dark) DarkPalette else LightPalette

    val view = LocalView.current
    LaunchedEffect(dark) {
        val window = (view.context as ComponentActivity).window
        val barColor = if (dark) 0xFF0B0B0E.toInt() else 0xFFF5F5F7.toInt()
        window.statusBarColor = barColor
        window.navigationBarColor = barColor
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }

    // A lista so recarrega fora do efeito de imersao. Antes, voltar do
    // jogo disparava a recarga no meio da convergencia: a grade
    // recomponha, reordenava pela ultima vez jogado e os icones eram
    // pre-carregados enquanto os icones voavam de volta, e era isso que
    // travava o fim da volta. A recarga espera o efeito terminar; a
    // reordenacao entao acontece com a grade parada, deslizando pelo
    // animateItem, sem salto seco.
    var appsRefresh by remember { mutableIntStateOf(refresh) }
    var loadFailed by remember { mutableStateOf(false) }
    var loadTick by remember { mutableIntStateOf(0) }
    val apps by produceState<List<Game>?>(null, appsRefresh, loadTick) {
        try {
            value = withContext(Dispatchers.IO) { loadApps(context, prefs) }
            loadFailed = false
        } catch (e: Exception) {
            // Falha da consulta nao vira tela de procurando para sempre.
            if (value == null) loadFailed = true
        }
    }
    val usageGranted = remember(refresh) { hasUsageAccess(context) }

    var pinned by remember { mutableStateOf<Set<String>>(prefs.pinned) }
    var hidden by remember { mutableStateOf<Set<String>>(prefs.hidden) }
    var added by remember { mutableStateOf<Set<String>>(prefs.added) }
    var manualOrder by remember { mutableStateOf(prefs.manualOrder) }
    val gridState = rememberLazyGridState()
    val density = LocalDensity.current
    var draggingPkg by remember { mutableStateOf<String?>(null) }
    // Lido so dentro do graphicsLayer da celula arrastada: mexer o dedo nao
    // recompoe a tela inteira, que era parte do travamento do arrasto.
    val dragOffset = remember { mutableStateOf(Offset.Zero) }
    var settling by remember { mutableStateOf(false) }
    var settleGeneration by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    var menuOpen by remember { mutableStateOf(false) }
    var sheetGame by remember { mutableStateOf<Game?>(null) }
    var sheetAnchor by remember { mutableStateOf<Rect?>(null) }
    // Verdadeiro enquanto o dedo que abriu a janela continua segurando o
    // icone: nesse tempo o fundo nao recebe toque, para nao roubar o gesto
    // nem fechar a janela no soltar. Soltou sem arrastar, o fundo volta a
    // fechar tocando fora.
    var sheetHolding by remember { mutableStateOf(false) }
    // Janelinha Viva: progresso da abertura lido so dentro dos
    // graphicsLayer. sheetGame manda abrir ou fechar; a janela continua
    // na tela durante o fechamento e some so no fim, sem corte seco.
    var sheetActive by remember { mutableStateOf(false) }
    var sheetClosing by remember { mutableStateOf(false) }
    var sheetAbove by remember { mutableStateOf(true) }
    var lastSheet by remember { mutableStateOf<Game?>(null) }
    var lastSheetAnchor by remember { mutableStateOf<Rect?>(null) }
    val sheetProgress = remember { Animatable(0f) }
    val sheetBlend = remember { Animatable(1f) }
    var sheetFrom by remember { mutableStateOf<SheetVisual?>(null) }
    var sheetItemsFrom by remember { mutableStateOf<List<SheetItemVisual>?>(null) }
    fun currentSheetVisual(): SheetVisual = blendSheetVisual(
        sheetFrom, sheetVisualAt(sheetProgress.value, sheetClosing),
        sheetBlend.value
    )
    fun currentSheetItemVisual(index: Int): SheetItemVisual =
        blendSheetItemVisual(
            sheetItemsFrom?.getOrNull(index),
            sheetItemVisualAt(index, sheetProgress.value, sheetClosing, sheetAbove),
            sheetBlend.value
        )
    LaunchedEffect(sheetGame) {
        if (sheetGame != null) {
            if (!sheetActive) {
                sheetActive = true
                sheetClosing = false
                sheetFrom = null
                sheetItemsFrom = null
                sheetProgress.snapTo(0f)
                sheetBlend.snapTo(1f)
            } else if (sheetClosing) {
                // Segurou de novo no meio do fechamento: parte do quadro
                // atual, como na previa, sem salto de volta ao inicio.
                sheetFrom = currentSheetVisual()
                sheetItemsFrom = (0..4).map { currentSheetItemVisual(it) }
                sheetClosing = false
                sheetBlend.snapTo(0f)
                scope.launch { sheetBlend.animateTo(1f, tween(90)) }
            }
            sheetProgress.animateTo(1f, tween(345, easing = LinearEasing))
        } else if (sheetActive) {
            sheetHolding = false
            sheetFrom = currentSheetVisual()
            sheetItemsFrom = (0..4).map { currentSheetItemVisual(it) }
            sheetClosing = true
            sheetBlend.snapTo(0f)
            scope.launch { sheetBlend.animateTo(1f, tween(90)) }
            sheetProgress.animateTo(0f, tween(240, easing = LinearEasing))
            sheetActive = false
            sheetClosing = false
            sheetFrom = null
            sheetItemsFrom = null
            lastSheet = null
            lastSheetAnchor = null
        }
    }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    var sheetSize by remember { mutableStateOf(IntSize.Zero) }
    var addOpen by remember { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable(
        stateSaver = listSaver<Set<String>, String>(
            save = { it.toList() }, restore = { it.toSet() }
        )
    ) { mutableStateOf<Set<String>>(emptySet()) }
    var pill by remember { mutableStateOf<String?>(null) }
    // Efeito de imersao ao abrir um jogo: posicoes reais das celulas na
    // tela, guardadas fora do estado para nao recompor a grade a cada
    // rolagem, e o progresso lido so dentro dos graphicsLayer, para o
    // movimento nao recompor a tela a cada quadro.
    val cellRects = remember { HashMap<String, Rect>() }
    var immersion by remember { mutableStateOf<Immersion?>(null) }
    // Sentido do efeito e espera da volta moram fora do objeto do
    // efeito: trocar o objeto no fim da abertura e no comeco da volta
    // recomponha a tela inteira bem no quadro final, e era parte da
    // travada. Lidos so dentro dos graphicsLayer, eles invalidam so a
    // camada, sem recompor grade nem icones voando.
    var immersionReturning by remember { mutableStateOf(false) }
    var immersionAwaiting by remember { mutableStateOf(false) }
    // Refresh do momento da abertura: a convergencia so roda quando o
    // refresh muda, ou seja, quando o e. hub volta para a frente. Sem
    // isso, armar a espera antes do efeito dispararia a volta na hora.
    var immersionAwaitingRefresh by remember { mutableIntStateOf(-1) }
    val immersionProgress = remember { Animatable(0f) }
    var overlayAlpha by remember { mutableFloatStateOf(1f) }
    var hubResumed by remember { mutableStateOf(true) }
    val lifecycleOwner = context as ComponentActivity
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> hubResumed = true
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> hubResumed = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var pillTick by remember { mutableIntStateOf(0) }
    fun showPill(text: String) {
        pill = text
        pillTick++
    }
    LaunchedEffect(pill, pillTick) {
        if (pill != null) {
            delay(1800)
            pill = null
        }
    }

    val all = apps ?: emptyList()
    val shown = remember(all, pinned, hidden, added, sort, manualOrder) {
        val manualIndex = manualOrder.withIndex().associate { it.value to it.index }
        all.filter { (it.isGameCategory || it.pkg in added) && it.pkg !in hidden }
        .sortedWith(
            compareByDescending<Game> { it.pkg in pinned }.thenComparator { a, b ->
                when (sort) {
                    SortMode.ALPHA -> a.nameNorm.compareTo(b.nameNorm)
                    SortMode.PLAYED -> b.lastPlayed.compareTo(a.lastPlayed)
                    SortMode.INSTALLED -> b.installedAt.compareTo(a.installedAt)
                    SortMode.MANUAL -> {
                        val aIndex = manualIndex[a.pkg] ?: Int.MAX_VALUE
                        val bIndex = manualIndex[b.pkg] ?: Int.MAX_VALUE
                        aIndex.compareTo(bIndex).takeIf { it != 0 }
                            ?: b.lastPlayed.compareTo(a.lastPlayed)
                    }
                }.takeIf { it != 0 }
                    ?: a.nameNorm.compareTo(b.nameNorm)
            }
        )
    }
    // Arrastar para organizar: a primeira troca de lugar nasce da ordem que
    // esta na tela e vira a ordem manual guardada. Fixado continua no topo,
    // entao o arrasto so troca de lugar dentro do mesmo grupo, fixados entre
    // si e os demais entre si.
    // Foto do estado no comeco do arrasto: cancelar restaura, e modo e
    // ordem so sao gravados juntos ao soltar.
    var dragStartOrder by remember { mutableStateOf<List<String>?>(null) }
    var dragStartSort by remember { mutableStateOf<SortMode?>(null) }
    var dragSwitchedSort by remember { mutableStateOf(false) }

    fun moveDraggedTo(targetPkg: String): Boolean {
        val dragPkg = draggingPkg ?: return false
        if (dragPkg == targetPkg) return false
        val dragGame = shown.firstOrNull { it.pkg == dragPkg } ?: return false
        val targetGame = shown.firstOrNull { it.pkg == targetPkg } ?: return false
        if ((dragGame.pkg in pinned) != (targetGame.pkg in pinned)) return false

        val visible = gridState.layoutInfo.visibleItemsInfo
        val dragInfo = visible.firstOrNull { it.key == dragPkg }
        val targetInfo = visible.firstOrNull { it.key == targetPkg }

        // Primeira troca vinda de outra ordenacao nasce da ordem que
        // esta na tela. Comecar da ordem manual antiga fazia a grade
        // inteira pular de surpresa ao arrastar um jogo so.
        val order = if (sort == SortMode.MANUAL) {
            val known = manualOrder.distinct().toMutableList()
            val knownSet = known.toSet()
            shown.forEach { if (it.pkg !in knownSet) known.add(it.pkg) }
            known
        } else {
            shown.map { it.pkg }.toMutableList()
        }
        val from = order.indexOf(dragPkg)
        val to = order.indexOf(targetPkg)
        if (from < 0 || to < 0 || from == to) return false
        order.add(to, order.removeAt(from))
        manualOrder = order
        if (sort != SortMode.MANUAL) {
            sort = SortMode.MANUAL
            dragSwitchedSort = true
        }
        // O item muda de casa na grade; compensar o deslocamento mantem o
        // icone parado debaixo do dedo, sem pulo.
        if (dragInfo != null && targetInfo != null) {
            dragOffset.value += Offset(
                (dragInfo.offset.x - targetInfo.offset.x).toFloat(),
                (dragInfo.offset.y - targetInfo.offset.y).toFloat()
            )
        }
        return true
    }

    fun updateDragTarget(): Boolean {
        val dragPkg = draggingPkg ?: return false
        val visible = gridState.layoutInfo.visibleItemsInfo
        val dragInfo = visible.firstOrNull { it.key == dragPkg } ?: return false
        val center = Offset(
            dragInfo.offset.x + dragInfo.size.width / 2f + dragOffset.value.x,
            dragInfo.offset.y + dragInfo.size.height / 2f + dragOffset.value.y
        )
        val target = visible.firstOrNull { item ->
            if (item.key !is String || item.key == dragPkg) return@firstOrNull false
            val shrinkX = item.size.width * 0.10f
            val shrinkY = item.size.height * 0.10f
            center.x >= item.offset.x + shrinkX &&
                center.x < item.offset.x + item.size.width - shrinkX &&
                center.y >= item.offset.y + shrinkY &&
                center.y < item.offset.y + item.size.height - shrinkY
        } ?: return false
        return moveDraggedTo(target.key as String)
    }

    // Segurar o jogo perto da borda rola a grade sozinho, para dar para
    // organizar tambem os jogos que estao fora da tela.
    LaunchedEffect(draggingPkg) {
        if (draggingPkg == null) return@LaunchedEffect
        val edge = with(density) { 88.dp.toPx() }
        var lastFrame = withFrameMillis { it }
        while (true) {
            val frame = withFrameMillis { it }
            // Velocidade por segundo: por quadro, 120 Hz rolava o dobro
            // de 60 Hz com o dedo no mesmo lugar.
            val dt = ((frame - lastFrame) / 1000f).coerceIn(0f, 0.05f)
            lastFrame = frame
            if (settling) break
            val dragPkg = draggingPkg ?: break
            val dragInfo = gridState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.key == dragPkg } ?: continue
            val centerY = dragInfo.offset.y + dragInfo.size.height / 2f + dragOffset.value.y
            val viewport = gridState.layoutInfo.viewportSize.height.toFloat()
            val speed = when {
                centerY < edge -> -((edge - centerY) / edge * 840f).coerceIn(120f, 840f)
                centerY > viewport - edge ->
                    ((centerY - (viewport - edge)) / edge * 840f).coerceIn(120f, 840f)
                else -> 0f
            }
            val delta = speed * dt
            if (delta != 0f) {
                val consumed = gridState.scrollBy(delta)
                if (consumed != 0f) {
                    dragOffset.value = dragOffset.value.copy(y = dragOffset.value.y + consumed)
                    updateDragTarget()
                }
            }
        }
    }

    LaunchedEffect(shown) {
        val shownPkgs = shown.map { it.pkg }.toSet()
        cellRects.keys.retainAll(shownPkgs)
    }
    LaunchedEffect(apps) {
        val currentApps = apps
        if (currentApps != null) {
            selected = selected.intersect(currentApps.map { it.pkg }.toSet())
            withContext(Dispatchers.IO) {
                prefs.pruneMissing(currentApps.map { it.pkg }.toSet())
            }
        }
    }
    // Disco guarda so icone de jogo mostrado; candidato de Adicionar
    // jogos nao fica gravado para sempre.
    var packageTick by remember { mutableIntStateOf(0) }
    var pendingReload by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                packageTick++
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        context.registerReceiver(receiver, filter)
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    LaunchedEffect(packageTick) {
        if (packageTick > 0) {
            if (immersion == null) appsRefresh++ else pendingReload = true
        }
    }
    LaunchedEffect(immersion) {
        if (immersion == null && pendingReload) {
            pendingReload = false
            appsRefresh++
        }
    }
    val shownKeys = remember(shown) { shown.map { IconCache.key(it) } }
    LaunchedEffect(shownKeys) {
        if (shown.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                pruneIconCache(context, shown)
                // Pre-carrega a primeira tela e uma margem; o resto a
                // celula pede ao aparecer, sem disputar com os visiveis.
                shown.take(18).chunked(6).map { chunk ->
                    async { chunk.forEach { loadIcon(context, it) } }
                }.awaitAll()
            }
        }
    }
    val candidates = remember(all, shown, hidden) {
        val shownPkgs = shown.map { it.pkg }.toSet()
        all.filter { it.pkg !in shownPkgs }
            // Removidos primeiro: e quem o dono procura para trazer de
            // volta, nao pode ficar enterrado entre centenas de apps.
            .sortedWith(
                compareByDescending<Game> { it.pkg in hidden }
                    .thenBy { it.nameNorm }
            )
    }

    fun launchUninstall(pkg: String): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")))
        true
    } catch (e: Exception) {
        false
    }

    // Desinstalar varios: o Android confirma um por vez, entao a fila anda
    // sozinha a cada volta para o e. hub, como no Gaming Hub.
    var uninstallQueue by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var uninstallAwaiting by rememberSaveable { mutableStateOf(false) }
    var uninstallCurrent by rememberSaveable { mutableStateOf<String?>(null) }
    fun isInstalled(pkg: String): Boolean = try {
        context.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: Exception) {
        false
    }
    LaunchedEffect(refresh) {
        if (uninstallAwaiting) {
            val previous = uninstallCurrent
            uninstallCurrent = null
            if (previous != null && isInstalled(previous)) {
                // Cancelou a confirmacao: a fila para, nao abre o
                // proximo desinstalar de surpresa.
                uninstallQueue = emptyList()
                uninstallAwaiting = false
                showPill("Desinstalação cancelada")
            } else if (uninstallQueue.isEmpty()) {
                uninstallAwaiting = false
            } else {
                val next = uninstallQueue.first()
                uninstallQueue = uninstallQueue.drop(1)
                uninstallCurrent = next
                if (!launchUninstall(next)) {
                    uninstallQueue = emptyList()
                    uninstallAwaiting = false
                    uninstallCurrent = null
                    showPill("Não deu para desinstalar")
                }
            }
        }
    }

    // Volta do efeito: os icones convergem para os lugares deles e a
    // grade real reaparece num desvanecer curto, para uma eventual
    // reordenacao pela ultima vez jogado nao dar salto seco.
    fun returnFromImmersion() {
        val current = immersion
        if (current == null || immersionReturning) return
        immersionReturning = true
        immersionAwaiting = false
        scope.launch {
            immersionProgress.snapTo(0f)
            // A volta dura ate o voo mais longo assentar, como na
            // previa. Cortar nos 430 ms nominais deixava icones fora do
            // lugar e o desvanecer seguinte desenhava a grade real e os
            // icones voando ao mesmo tempo: era a travada da caida. No
            // fim os icones estao exatamente sobre a grade, entao o
            // efeito sai direto, sem desvanecer e sem salto.
            immersionProgress.animateTo(
                1f, tween(current.returnTotal.roundToInt(), easing = LinearEasing)
            )
            immersion = null
            immersionReturning = false
            overlayAlpha = 1f
        }
    }

    // Ao voltar para o e. hub depois do jogo, a convergencia roda. A
    // recarga da lista espera o efeito acabar, para nao competir com a
    // convergencia; fora do efeito, recarrega na hora como antes.
    LaunchedEffect(refresh, immersion) {
        if (immersionAwaiting && refresh != immersionAwaitingRefresh) {
            returnFromImmersion()
        } else if (immersion == null) {
            appsRefresh = refresh
        }
    }

    fun launch(game: Game) {
        if (immersion != null) return
        // Abre a mesma entrada que deu nome e icone ao jogo, nao outra
        // atividade de launcher que o sistema escolheria pelo pacote.
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(game.pkg, game.component))
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            )
        // Sem a animacao de abertura do Android por cima do efeito.
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
        val options = ActivityOptions.makeCustomAnimation(context, 0, 0).toBundle()
        val tappedRect = cellRects[game.pkg]
        if (tappedRect == null || rootSize.width == 0) {
            try {
                context.startActivity(intent, options)
                prefs.recordOpened(game.pkg)
            } catch (e: Exception) {
                showPill("Não deu para abrir ${game.name}")
            }
            return
        }
        val tappedCenter = tappedRect.center
        val densityValue = density.density
        val travelBase = with(density) { 70.dp.toPx() }
        val visibleKeys = gridState.layoutInfo.visibleItemsInfo
            .mapNotNull { it.key as? String }.toSet()
        val cells = shown.withIndex()
            .filter { it.value.pkg in visibleKeys && cellRects.containsKey(it.value.pkg) }
            .map { (index, cellGame) ->
                val rect = cellRects.getValue(cellGame.pkg)
                val tapped = cellGame.pkg == game.pkg
                val flight = if (tapped) {
                    val v = vary(index + 61)
                    Flight(
                        tx = (rootSize.width / 2f - tappedCenter.x) * 0.5f,
                        ty = (rootSize.height / 2f - tappedCenter.y) * 0.5f,
                        px = 0f, py = 0f, ry = 0f, rx = 0f, rz = 0f,
                        scale = 2.6f,
                        // Na previa o tocado terminava depois dos 460 ms,
                        // fundindo com a tela do jogo que entrava por
                        // cima. Aqui nao ha tela no meio: se ele ainda
                        // esta visivel quando o jogo e chamado, o
                        // quadro congelado enquanto o jogo carrega e
                        // o icone grande parado, a travadinha que o
                        // Emerson sentiu. Ele apaga dentro dos 460 ms
                        // e o quadro de espera fica so o fundo escuro.
                        delayOut = 0f, durationOut = 460f,
                        delayBack = 43f + (v - 0.5f) * 14f,
                        durationBack = 430f * (0.94f + v * 0.1f)
                    )
                } else {
                    val dx = rect.center.x - tappedCenter.x
                    val dy = rect.center.y - tappedCenter.y
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                    val ux = dx / dist
                    val uy = dy / dist
                    val v = vary(index + 1)
                    val v2 = vary(index + 21)
                    val v3 = vary(index + 37)
                    val distCss = dist / densityValue
                    val travel = (travelBase + dist * 0.95f) * (0.94f + v * 0.12f)
                    val drift = (v3 - 0.5f) * with(density) { 30.dp.toPx() }
                    val delay = (distCss * 0.13f * (0.7f + v * 0.6f) +
                        (v2 - 0.5f) * 16f).coerceIn(0f, 460f * 0.24f)
                    val vBack = vary(index + 61)
                    Flight(
                        tx = ux * travel, ty = uy * travel,
                        px = -uy * drift, py = ux * drift,
                        ry = ux * 42f * (0.85f + v3 * 0.3f),
                        rx = -uy * 42f * 0.72f * (0.85f + v2 * 0.3f),
                        rz = (v2 - 0.5f) * 5f,
                        scale = 2.25f * (1f + min(distCss / 900f, 0.35f)) *
                            (0.96f + v2 * 0.08f),
                        delayOut = delay,
                        // Todo voo termina dentro dos 460 ms, pelo
                        // mesmo motivo do tocado: nada visivel no
                        // quadro congelado enquanto o jogo carrega.
                        durationOut = min(
                            (460f - delay * 0.45f) * (0.97f + v3 * 0.06f),
                            460f - delay
                        ),
                        delayBack = 43f + delay * 0.5f + (vBack - 0.5f) * 14f,
                        durationBack = 430f * (0.94f + vBack * 0.1f)
                    )
                }
                ImmersionCell(cellGame, rect, flight, tapped)
            }
        fun chromeFlight(k: Int, directionY: Float): Flight {
            val v = vary(41 + k * 7)
            val vDelay = vary(53 + k * 7)
            val vBack = vary(71 + k * 7)
            return Flight(
                tx = 0f,
                ty = directionY * with(density) { 104.dp.toPx() } *
                    (0.94f + v * 0.12f),
                px = (v - 0.5f) * with(density) { 18.dp.toPx() }, py = 0f,
                ry = 0f, rx = -directionY * 9f * (0.8f + v * 0.4f),
                rz = (v - 0.5f) * 2.4f,
                scale = 1f + 1.25f * 0.45f * (0.95f + v * 0.1f),
                delayOut = k * 16f + vDelay * 18f,
                durationOut = 460f * (0.78f + vDelay * 0.1f),
                delayBack = 430f * 0.16f + k * 16f + vBack * 16f,
                durationBack = 430f * (0.82f + vBack * 0.1f)
            )
        }
        pill = null
        overlayAlpha = 1f
        immersionReturning = false
        // Armar a espera antes do efeito: no quadro final sobra so o
        // startActivity. O registro da abertura vai depois dele dar
        // certo, para jogo que falhou nao virar jogado hoje.
        immersionAwaiting = true
        immersionAwaitingRefresh = refresh
        val chromeFlights = listOf(
            chromeFlight(0, -1f), chromeFlight(1, -1f), chromeFlight(2, -1f)
        )
        val brandFlight = chromeFlight(2, 1f)
        immersion = Immersion(
            tappedCenter = tappedCenter,
            cells = cells,
            chrome = chromeFlights,
            brand = brandFlight,
            returnTotal = maxOf(
                cells.maxOfOrNull { it.flight.delayBack + it.flight.durationBack }
                    ?: 430f,
                chromeFlights.maxOf { it.delayBack + it.durationBack },
                brandFlight.delayBack + brandFlight.durationBack,
                51.6f + 430f,
                43f + 430f
            )
        )
        scope.launch {
            immersionProgress.snapTo(0f)
            immersionProgress.animateTo(1f, tween(460, easing = LinearEasing))
            // Um quadro para o fundo escuro final ser desenhado antes de
            // chamar o jogo: sem isso o ultimo quadro visivel ainda tem
            // o icone grande apagando, congelado enquanto o jogo carrega.
            withFrameMillis { }
            try {
                context.startActivity(intent, options)
                prefs.recordOpened(game.pkg)
                // Seguranca: se o jogo nao chegou a abrir e o e. hub
                // continuou na frente, converge de volta em vez de ficar
                // preso no fundo escuro.
                delay(1500)
                if (immersionAwaiting && hubResumed) {
                    returnFromImmersion()
                }
            } catch (e: Exception) {
                showPill("Não deu para abrir ${game.name}")
                returnFromImmersion()
            }
        }
    }

    BackHandler(
        enabled = immersion != null || menuOpen || sheetGame != null ||
            sheetActive || addOpen || selecting || draggingPkg != null ||
            settling
    ) {
        when {
            immersion != null -> {}
            draggingPkg != null || settling -> {}
            addOpen -> addOpen = false
            sheetGame != null -> sheetGame = null
            // Fechamento da janelinha em andamento: voltar nao fecha o
            // aplicativo no meio da animacao.
            sheetActive -> {}
            menuOpen -> menuOpen = false
            selecting -> {
                selecting = false
                selected = emptySet()
            }
        }
    }

    val cellCallbacks = remember { CellCallbacks() }
    SideEffect {
        cellCallbacks.onClick = { game ->
            if (addOpen || menuOpen || sheetGame != null || immersion != null) {
                // Camada por cima: toque nao atravessa para a grade.
            } else if (selecting) {
                selected = if (game.pkg in selected) {
                    selected - game.pkg
                } else {
                    selected + game.pkg
                }
            } else {
                launch(game)
            }
        }
        cellCallbacks.onLongClick = { game, anchor ->
            // Como no Gaming Hub: segurar abre a janela na hora, sobre o
            // aplicativo, com o dedo ainda no icone.
            if (!selecting && !addOpen && !menuOpen && sheetGame == null &&
                draggingPkg == null && immersion == null
            ) {
                sheetAnchor = anchor
                sheetGame = game
                sheetHolding = true
            }
        }
        cellCallbacks.onDragStart = { game ->
            settleGeneration++
            settling = false
            dragStartOrder = manualOrder
            dragStartSort = sort
            dragSwitchedSort = false
            draggingPkg = game.pkg
            dragOffset.value = Offset.Zero
        }
        cellCallbacks.onDrag = { game, delta ->
            // So depois que arrasta e que a janela some e o arrasto
            // organiza.
            if (sheetGame?.pkg == game.pkg) {
                sheetGame = null
                sheetHolding = false
            }
            dragOffset.value += delta
            updateDragTarget()
        }
        cellCallbacks.onDragEnd = { game, moved, canceled ->
            sheetHolding = false
            if (canceled && !moved && sheetGame?.pkg == game.pkg) {
                sheetGame = null
            }
            if (moved && canceled) {
                // Cancelamento do sistema desfaz a reorganizacao parcial.
                dragStartOrder?.let { manualOrder = it }
                dragStartSort?.let { sort = it }
            } else if (moved) {
                // Modo e ordem gravados juntos, so ao soltar.
                prefs.saveManualOrder(manualOrder)
                if (dragSwitchedSort) {
                    prefs.sort = SortMode.MANUAL
                    showPill("Ordenado pela minha ordem")
                }
            }
            dragStartOrder = null
            dragStartSort = null
            dragSwitchedSort = false
            if (!moved || dragOffset.value == Offset.Zero) {
                draggingPkg = null
                dragOffset.value = Offset.Zero
            } else {
                // Assenta na celula deslizando, sem salto seco. A geracao
                // impede o assentamento antigo de limpar um arrasto novo.
                val generation = ++settleGeneration
                settling = true
                scope.launch {
                    val start = dragOffset.value
                    val startTime = withFrameMillis { it }
                    var t = 0f
                    while (t < 1f && generation == settleGeneration) {
                        withFrameMillis { frame ->
                            t = ((frame - startTime) / 170f).coerceIn(0f, 1f)
                        }
                        if (generation != settleGeneration) break
                        val eased = 1f - (1f - t) * (1f - t)
                        dragOffset.value = start * (1f - eased)
                    }
                    if (generation == settleGeneration) {
                        dragOffset.value = Offset.Zero
                        draggingPkg = null
                        settling = false
                    }
                }
            }
        }
        cellCallbacks.onPositioned = { pkg, rect -> cellRects[pkg] = rect }
        cellCallbacks.sheetIconScale = { currentSheetVisual().iconScale }
    }

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = palette.bg) {
            Box(modifier = Modifier.fillMaxSize().onSizeChanged { rootSize = it }) {
                // Veu escuro do efeito, atras da tela: o fundo escurece no
                // mesmo ritmo do avanco, como na previa. Fora do efeito
                // nem compoe, era uma camada de tela cheia a toa.
                if (immersion != null) {
                    Box(
                        Modifier.fillMaxSize()
                            .graphicsLayer {
                                val current = immersion
                                alpha = if (current == null) 0f else
                                    veilAlpha(immersionProgress.value, immersionReturning, current.returnTotal) *
                                        overlayAlpha
                            }
                            .background(Color(0xFF0B0B10))
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val current = immersion
                            if (current != null && rootSize.width > 0) {
                                val zoom = screenZoom(
                                    immersionProgress.value, immersionReturning,
                                    current.returnTotal
                                )
                                scaleX = zoom
                                scaleY = zoom
                                transformOrigin = TransformOrigin(
                                    current.tappedCenter.x / rootSize.width,
                                    current.tappedCenter.y / rootSize.height
                                )
                            }
                        }
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp)
                ) {
                    Spacer(Modifier.height(30.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            val current = immersion
                            if (current != null) {
                                applyFlight(
                                    current.chrome[0], immersionProgress.value,
                                    immersionReturning, tapped = false,
                                    camera = rootSize.width * 2.19f,
                                    returnTotal = current.returnTotal
                                )
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Cabecalho igual ao do e. music: e na cor do
                        // texto com o ponto azul da identidade, hub
                        // apagado e leve, na Inter Tight da identidade.
                        Text(
                            buildAnnotatedString {
                                withStyle(SpanStyle(color = palette.text, fontWeight = FontWeight.Medium)) { append("e") }
                                withStyle(SpanStyle(color = EmeryBlue, fontWeight = FontWeight.Medium)) { append(".") }
                                withStyle(SpanStyle(color = palette.muted, fontWeight = FontWeight.Light, fontSize = 21.sp)) { append(" hub") }
                            },
                            fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.91).sp, fontFamily = EmeryFont
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { menuOpen = !menuOpen },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.MoreVert, contentDescription = "Mais opções",
                                tint = palette.text, modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (!usageGranted) {
                        Spacer(Modifier.height(22.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val current = immersion
                                    if (current != null) {
                                        applyFlight(
                                            current.chrome[1],
                                            immersionProgress.value,
                                            immersionReturning, tapped = false,
                                            camera = rootSize.width * 2.19f,
                                            returnTotal = current.returnTotal
                                        )
                                    }
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.menuBg)
                                .border(1.dp, palette.menuLine, RoundedCornerShape(18.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Permita o acesso ao uso para ver a última vez que cada jogo foi jogado.",
                                color = palette.muted, fontSize = 13.5.sp, lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(EmeryBlue)
                                    .clickable {
                                        try {
                                            context.startActivity(
                                                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                            )
                                        } catch (e: Exception) {
                                            showPill("Não deu para abrir as configurações")
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            ) {
                                Text("Permitir", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight(650))
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            val current = immersion
                            if (current != null) {
                                applyFlight(
                                    current.chrome[if (usageGranted) 2 else 1],
                                    immersionProgress.value,
                                    immersionReturning, tapped = false,
                                    camera = rootSize.width * 2.19f,
                                    returnTotal = current.returnTotal
                                )
                            }
                        },
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (selecting) {
                            Text(
                                if (selected.size == 1) {
                                    "1 selecionado"
                                } else {
                                    "${selected.size} selecionados"
                                },
                                color = palette.text, fontSize = 18.sp,
                                fontWeight = FontWeight(600)
                            )
                            Text(
                                "Cancelar", color = EmeryBlue, fontSize = 15.sp,
                                fontWeight = FontWeight(600),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable {
                                        selecting = false
                                        selected = emptySet()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        } else {
                            Text("Meus jogos", color = palette.text, fontSize = 18.sp, fontWeight = FontWeight(600))
                            if (apps != null) {
                                Text("${shown.size}", color = palette.faint, fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))

                    if (apps == null && loadFailed) {
                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 60.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Não deu para procurar os jogos.",
                                color = palette.text, fontSize = 16.sp,
                                fontWeight = FontWeight(550)
                            )
                            Spacer(Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.menuBg)
                                    .border(1.dp, palette.menuLine, RoundedCornerShape(999.dp))
                                    .clickable { loadTick++ }
                                    .padding(horizontal = 20.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    "Tentar de novo", color = palette.text,
                                    fontSize = 14.sp, fontWeight = FontWeight(600)
                                )
                            }
                        }
                    } else if (apps == null) {
                        Box(Modifier.fillMaxWidth().weight(1f).padding(top = 60.dp), Alignment.TopCenter) {
                            Text("Procurando jogos…", color = palette.muted, fontSize = 15.sp)
                        }
                    } else if (shown.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 60.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Nenhum jogo por aqui ainda.", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight(550))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Adicione jogos pelo menu de três pontinhos.",
                                color = palette.muted, fontSize = 14.sp, textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.menuBg)
                                    .border(1.dp, palette.menuLine, RoundedCornerShape(999.dp))
                                    .clickable { addOpen = true }
                                    .padding(horizontal = 20.dp, vertical = 11.dp)
                            ) {
                                Text(
                                    "Adicionar jogos", color = palette.text,
                                    fontSize = 14.sp, fontWeight = FontWeight(600)
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            state = gridState,
                            // Retrato continua 3 colunas; paisagem e
                            // janela larga ganham colunas em vez de
                            // icones gigantes.
                            columns = GridCells.Adaptive(110.dp),
                            userScrollEnabled = !addOpen && !menuOpen &&
                                sheetGame == null && immersion == null,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalArrangement = Arrangement.spacedBy(32.dp),
                            contentPadding = PaddingValues(bottom = if (selecting) 104.dp else 28.dp),
                            modifier = Modifier.weight(1f).graphicsLayer {
                                alpha = if (immersion == null) 1f else 0f
                            }
                        ) {
                            items(shown, key = { it.pkg }) { game ->
                                val dragging = game.pkg == draggingPkg
                                GameCell(
                                    game = game,
                                    palette = palette,
                                    pinned = game.pkg in pinned,
                                    selected = game.pkg in selected,
                                    selecting = selecting,
                                    dragging = dragging,
                                    usageGranted = usageGranted,
                                    sheetScaleActive = sheetActive &&
                                        draggingPkg == null &&
                                        lastSheet?.pkg == game.pkg,
                                    rootSize = rootSize,
                                    callbacks = cellCallbacks,
                                    modifier = if (dragging) {
                                        Modifier
                                            .zIndex(2f)
                                            .graphicsLayer {
                                                translationX = dragOffset.value.x
                                                translationY = dragOffset.value.y
                                            }
                                    } else {
                                        Modifier.animateItem(placementSpec = tween(200))
                                    }
                                )
                            }
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .graphicsLayer {
                                            val current = immersion
                                            if (current != null) {
                                                applyFlight(
                                                    current.brand,
                                                    immersionProgress.value,
                                                    immersionReturning,
                                                    tapped = false,
                                                    camera = rootSize.width * 2.19f,
                                                    returnTotal = current.returnTotal
                                                )
                                            }
                                        }
                                        .navigationBarsPadding()
                                        .padding(top = 10.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    var cursorVisible by remember { mutableStateOf(true) }
                                    LaunchedEffect(hubResumed) {
                                        if (!hubResumed) return@LaunchedEffect
                                        while (true) {
                                            delay(400)
                                            cursorVisible = !cursorVisible
                                        }
                                    }
                                    // Marca emery.| no desenho da identidade,
                                    // igual a secao Sobre do e. music: eme
                                    // leve, ry azul #0066FF, ponto preto no
                                    // tema claro e branco no escuro, nunca
                                    // azul, e o cursor cinza #999, leve e um
                                    // pouco menor, depois de um espaco fino
                                    // proporcional, piscando no ciclo de 0,8 s
                                    // da identidade.
                                    Text(
                                        buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = palette.text,
                                                    fontWeight = FontWeight.Light
                                                )
                                            ) { append("eme") }
                                            withStyle(
                                                SpanStyle(
                                                    color = EmeryBlue,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            ) { append("ry") }
                                            withStyle(
                                                SpanStyle(
                                                    color = if (dark) Color.White else Color.Black,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            ) { append(".") }
                                            withStyle(
                                                SpanStyle(
                                                    color = Color(0xFF999999).copy(
                                                        alpha = if (cursorVisible) 1f else 0f
                                                    ),
                                                    fontWeight = FontWeight.Light,
                                                    fontSize = 17.14.sp
                                                )
                                            ) { append("\u2009|") }
                                        },
                                        fontSize = 20.sp,
                                        letterSpacing = (-0.7).sp,
                                        fontFamily = EmeryFont
                                    )
                                }
                            }
                        }
                    }
                }

                // Icones voando do efeito, por cima da tela e do veu, nas
                // posicoes reais das celulas. Sem tela de transicao: no
                // fim do avanco o jogo abre direto.
                val currentImmersion = immersion
                if (currentImmersion != null && rootSize.width > 0) {
                    Box(
                        Modifier.fillMaxSize()
                            .graphicsLayer {
                                val zoom = screenZoom(
                                    immersionProgress.value,
                                    immersionReturning,
                                    currentImmersion.returnTotal
                                )
                                scaleX = zoom
                                scaleY = zoom
                                alpha = overlayAlpha
                                transformOrigin = TransformOrigin(
                                    currentImmersion.tappedCenter.x / rootSize.width,
                                    currentImmersion.tappedCenter.y / rootSize.height
                                )
                            }
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        awaitPointerEvent().changes
                                            .forEach { it.consume() }
                                    }
                                }
                            }
                    ) {
                        currentImmersion.cells.forEach { cell ->
                            Box(
                                Modifier
                                    .offset {
                                        IntOffset(
                                            cell.rect.left.roundToInt(),
                                            cell.rect.top.roundToInt()
                                        )
                                    }
                                    .width(with(density) { cell.rect.width.toDp() })
                                    .zIndex(if (cell.tapped) 4f else 1f)
                                    .graphicsLayer {
                                        applyFlight(
                                            cell.flight,
                                            immersionProgress.value,
                                            immersionReturning,
                                            tapped = cell.tapped,
                                            camera = rootSize.width * 2.19f,
                                            returnTotal = currentImmersion.returnTotal
                                        )
                                    }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth().aspectRatio(1f)
                                    ) {
                                        val icon = rememberIcon(cell.game)
                                        if (icon == null) {
                                            Box(
                                                Modifier.fillMaxSize()
                                                    .clip(RoundedCornerShape(22.dp))
                                                    .background(palette.press),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    cell.game.name.take(1).uppercase(),
                                                    color = palette.faint,
                                                    fontSize = 34.sp,
                                                    fontWeight = FontWeight(650)
                                                )
                                            }
                                        } else {
                                            Image(
                                                icon,
                                                contentDescription = cell.game.name,
                                                contentScale = ContentScale.Crop,
                                                // Em voo, filtro baixo:
                                                // em movimento nao se
                                                // percebe, e nao gera
                                                // mipmaps da arte grande
                                                // bem quando os icones
                                                // estao maiores e a GPU
                                                // mais carregada. Parado
                                                // na grade continua alto.
                                                filterQuality = FilterQuality.Low,
                                                modifier = Modifier.fillMaxSize()
                                                    .clip(RoundedCornerShape(22.dp))
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (cell.game.pkg in pinned) {
                                            Box(
                                                Modifier.size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeryBlue)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Text(
                                            cell.game.name, color = palette.text,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight(550),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        remember(cell.game.lastPlayed, usageGranted) {
                                            formatLastPlayed(cell.game.lastPlayed, usageGranted)
                                        },
                                        color = palette.muted, fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Fecha o menu tocando fora.
                if (menuOpen) {
                    Box(
                        Modifier.fillMaxSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { menuOpen = false }
                    )
                }

                // Menu de três pontinhos.
                AnimatedVisibility(
                    visible = menuOpen,
                    enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.96f),
                    exit = fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.96f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 84.dp, end = 18.dp)
                ) {
                    HubMenu(
                        palette = palette,
                        sort = sort,
                        theme = theme,
                        enabled = menuOpen,
                        onAdd = {
                            menuOpen = false
                            addOpen = true
                        },
                        onSort = {
                            sort = it
                            prefs.sort = it
                            menuOpen = false
                            showPill(when (it) {
                                SortMode.ALPHA -> "Ordenado por ordem alfabética"
                                SortMode.PLAYED -> "Ordenado por jogados recentemente"
                                SortMode.INSTALLED -> "Ordenado por instalados recentemente"
                                SortMode.MANUAL -> "Ordenado pela minha ordem"
                            })
                        },
                        onTheme = {
                            theme = it
                            prefs.theme = it
                            menuOpen = false
                            showPill(when (it) {
                                ThemeMode.LIGHT -> "Tema claro"
                                ThemeMode.DARK -> "Tema escuro"
                                ThemeMode.SYSTEM -> "Tema do sistema"
                            })
                        }
                    )
                }

                // Janela ao pressionar e segurar: sobre o aplicativo, ancorada
                // no icone pressionado, como no Gaming Hub. Abre acima do
                // icone quando cabe e abaixo quando nao cabe, com a pontinha
                // apontando para ele, crescendo da pontinha com o respiro
                // da previa Viva.
                LaunchedEffect(sheetGame, sheetAnchor) {
                    if (sheetGame != null) {
                        lastSheet = sheetGame
                        lastSheetAnchor = sheetAnchor
                    }
                }
                val sheet = lastSheet
                val anchor = lastSheetAnchor
                val sheetWidthPx = minOf(
                    with(density) { 288.dp.toPx() },
                    (rootSize.width - with(density) { 24.dp.toPx() })
                        .coerceAtLeast(with(density) { 200.dp.toPx() })
                )
                val sheetHeightPx = if (sheetSize.height > 0) {
                    sheetSize.height.toFloat()
                } else {
                    with(density) { 242.dp.toPx() }
                }
                val marginPx = with(density) { 12.dp.toPx() }
                val gapPx = with(density) { 12.dp.toPx() }
                val topMinPx = with(density) { 48.dp.toPx() }
                val sheetX: Float
                val sheetY: Float
                val tipAbove: Boolean
                if (anchor == null || rootSize.width == 0) {
                    sheetX = (rootSize.width - sheetWidthPx) / 2f
                    sheetY = (rootSize.height - sheetHeightPx) / 2f
                    tipAbove = true
                } else {
                    sheetX = (anchor.center.x - sheetWidthPx / 2f).coerceIn(
                        marginPx,
                        (rootSize.width - marginPx - sheetWidthPx).coerceAtLeast(marginPx)
                    )
                    val aboveY = anchor.top - gapPx - sheetHeightPx
                    tipAbove = aboveY >= topMinPx
                    sheetY = if (tipAbove) {
                        aboveY
                    } else {
                        (anchor.bottom + gapPx).coerceAtMost(
                            (rootSize.height - marginPx - sheetHeightPx)
                                .coerceAtLeast(topMinPx)
                        )
                    }
                }
                val tipXPx = if (anchor == null) {
                    sheetWidthPx / 2f
                } else {
                    (anchor.center.x - sheetX).coerceIn(
                        with(density) { 28.dp.toPx() },
                        sheetWidthPx - with(density) { 28.dp.toPx() }
                    )
                }
                LaunchedEffect(tipAbove, sheetGame) {
                    if (sheetGame != null) sheetAbove = tipAbove
                }
                if (sheetActive && sheet != null) {
                    // Fundo escurecendo suave junto da abertura. Enquanto o
                    // dedo segura o icone, o fundo nao entra no gesto: a
                    // janela fica aberta e o arrasto continua com a celula.
                    // Soltou sem arrastar, tocar fora fecha. Durante o
                    // fechamento ele so segura o toque, para nada abrir
                    // por baixo no meio da animacao.
                    Box(
                        Modifier.fillMaxSize()
                            .graphicsLayer { alpha = currentSheetVisual().scrim }
                            .background(Color.Black)
                            .then(
                                if (sheetHolding) {
                                    Modifier
                                } else {
                                    Modifier.clickable(
                                        interactionSource = remember {
                                            MutableInteractionSource()
                                        },
                                        indication = null
                                    ) { if (sheetGame != null) sheetGame = null }
                                }
                            )
                    )
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(sheetX.roundToInt(), sheetY.roundToInt()) }
                            .onSizeChanged { sheetSize = it }
                            .graphicsLayer {
                                val visual = currentSheetVisual()
                                scaleX = visual.scale
                                scaleY = visual.scale
                                alpha = visual.alpha
                                translationY = (if (tipAbove) 1f else -1f) *
                                    visual.shiftDp.dp.toPx()
                                transformOrigin = TransformOrigin(
                                    tipXPx / sheetWidthPx,
                                    if (tipAbove) 1f else 0f
                                )
                            }
                    ) {
                        Box {
                            GameSheet(
                                widthDp = with(density) { sheetWidthPx.toDp() },
                                game = sheet,
                                palette = palette,
                                pinned = sheet.pkg in pinned,
                                enabled = sheetGame != null,
                                itemVisual = { currentSheetItemVisual(it) },
                                above = tipAbove,
                                onPin = {
                                    pinned = if (sheet.pkg in pinned) pinned - sheet.pkg else pinned + sheet.pkg
                                    prefs.savePinned(pinned)
                                    showPill(if (sheet.pkg in pinned) {
                                        "${sheet.name} fixado no topo"
                                    } else {
                                        "${sheet.name} desafixado"
                                    })
                                    sheetGame = null
                                },
                                onInfo = {
                                    sheetGame = null
                                    try {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.parse("package:${sheet.pkg}")
                                            )
                                        )
                                    } catch (e: Exception) {
                                        showPill("Não deu para abrir as informações")
                                    }
                                },
                                onRemove = {
                                    hidden = hidden + sheet.pkg
                                    added = added - sheet.pkg
                                    pinned = pinned - sheet.pkg
                                    prefs.saveHidden(hidden)
                                    prefs.saveAdded(added)
                                    prefs.savePinned(pinned)
                                    showPill("${sheet.name} removido do e. hub")
                                    sheetGame = null
                                },
                                onSelect = {
                                    selecting = true
                                    selected = setOf(sheet.pkg)
                                    sheetGame = null
                                },
                                onUninstall = {
                                    sheetGame = null
                                    if (sheet.isSystem) {
                                        showPill(
                                            "Aplicativo do sistema não desinstala"
                                        )
                                    } else if (!launchUninstall(sheet.pkg)) {
                                        showPill("Não deu para desinstalar ${sheet.name}")
                                    }
                                }
                            )
                            // Pontinha apontando para o icone pressionado.
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (tipXPx - with(density) { 7.dp.toPx() }).roundToInt(),
                                            if (tipAbove) {
                                                (sheetHeightPx - with(density) { 7.dp.toPx() })
                                                    .roundToInt()
                                            } else {
                                                (-with(density) { 7.dp.toPx() }).roundToInt()
                                            }
                                        )
                                    }
                                    .size(14.dp)
                                    .rotate(45f)
                                    .background(palette.menuBg)
                            )
                        }
                    }
                }

                // Barra do modo selecionar, como no Gaming Hub: Desinstalar e
                // Remover do e. hub embaixo, valendo para os selecionados.
                AnimatedVisibility(
                    visible = selecting,
                    enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 },
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .padding(bottom = 22.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 330.dp)
                            .fillMaxWidth(0.92f)
                            .shadow(16.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.pillBg)
                            .border(1.dp, palette.menuLine, RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val enabled = selected.isNotEmpty()
                        Column(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(enabled = enabled) {
                                    // Ordem da grade, nao do conjunto, e
                                    // aplicativo do sistema nao entra:
                                    // o Android nao desinstala.
                                    val chosen = shown.filter { it.pkg in selected }
                                    val pkgs = chosen.filter { !it.isSystem }
                                        .map { it.pkg }
                                    val systemCount = chosen.size - pkgs.size
                                    selecting = false
                                    selected = emptySet()
                                    if (pkgs.isEmpty()) {
                                        showPill(
                                            "Aplicativo do sistema não desinstala"
                                        )
                                    } else {
                                        if (pkgs.size > 1) {
                                            uninstallQueue = pkgs.drop(1)
                                            uninstallAwaiting = true
                                            showPill(
                                                "Desinstalando ${pkgs.size} jogos, um por vez"
                                            )
                                        } else if (systemCount > 0) {
                                            showPill(
                                                "Aplicativo do sistema ficou de fora"
                                            )
                                        }
                                        uninstallCurrent = pkgs.first()
                                        if (!launchUninstall(pkgs.first())) {
                                            uninstallQueue = emptyList()
                                            uninstallAwaiting = false
                                            uninstallCurrent = null
                                            showPill("Não deu para desinstalar")
                                        }
                                    }
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.RemoveCircleOutline, contentDescription = null,
                                tint = if (enabled) palette.text else palette.faint,
                                modifier = Modifier.size(23.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Desinstalar",
                                color = if (enabled) palette.text else palette.faint,
                                fontSize = 12.5.sp, fontWeight = FontWeight(550)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(enabled = enabled) {
                                    val count = selected.size
                                    hidden = hidden + selected
                                    added = added - selected
                                    pinned = pinned - selected
                                    prefs.saveHidden(hidden)
                                    prefs.saveAdded(added)
                                    prefs.savePinned(pinned)
                                    selecting = false
                                    selected = emptySet()
                                    showPill(
                                        if (count == 1) {
                                            "1 jogo removido do e. hub"
                                        } else {
                                            "$count jogos removidos do e. hub"
                                        }
                                    )
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.Delete, contentDescription = null,
                                tint = if (enabled) palette.text else palette.faint,
                                modifier = Modifier.size(23.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "Remover do e. hub",
                                color = if (enabled) palette.text else palette.faint,
                                fontSize = 12.5.sp, fontWeight = FontWeight(550)
                            )
                        }
                    }
                }

                // Adicionar jogos.
                AnimatedVisibility(
                    visible = addOpen,
                    enter = fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 6 },
                    exit = fadeOut(tween(180)) + slideOutVertically(tween(220)) { it / 6 }
                ) {
                    AddGamesScreen(
                        enabled = addOpen,
                        palette = palette,
                        candidates = candidates,
                        hidden = hidden,
                        loading = apps == null,
                        onClose = { addOpen = false },
                        onAdd = { game ->
                            added = added + game.pkg
                            hidden = hidden - game.pkg
                            // Primeiro dos nao fixados na ordem manual,
                            // inclusive jogo removido voltando, que nao
                            // guarda a posicao antiga. Nas ordenacoes
                            // automaticas quem manda continua sendo o
                            // criterio escolhido, alfabetica, jogados ou
                            // instalados recentemente, sem a grade
                            // reorganizar de surpresa; a posicao nova
                            // fica guardada na ordem manual.
                            manualOrder = manualOrderWithAddedFirst(
                                manualOrder, pinned, game.pkg
                            )
                            prefs.saveAdded(added)
                            prefs.saveHidden(hidden)
                            prefs.saveManualOrder(manualOrder)
                            showPill("${game.name} adicionado")
                        }
                    )
                }

                // Pílula de aviso.
                var lastPill by remember { mutableStateOf("") }
                LaunchedEffect(pill) {
                    if (pill != null) lastPill = pill!!
                }
                AnimatedVisibility(
                    visible = pill != null,
                    enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 },
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(bottom = if (selecting) 104.dp else 26.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 340.dp)
                            .shadow(12.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.pillBg)
                            .border(1.dp, palette.menuLine, RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null
                            ) { pill = null }
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                    ) {
                        Text(
                            lastPill, color = palette.text, fontSize = 14.sp,
                            fontWeight = FontWeight(550), maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCell(
    game: Game,
    palette: Palette,
    pinned: Boolean,
    selected: Boolean,
    selecting: Boolean,
    dragging: Boolean,
    usageGranted: Boolean,
    sheetScaleActive: Boolean,
    rootSize: IntSize,
    callbacks: CellCallbacks,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        when {
            dragging -> 1.06f
            pressed -> 0.93f
            else -> 1f
        },
        tween(160), label = "press"
    )
    // Coordenadas fora de estado: escrever estado a cada rolagem
    // recomponha a celula sem ninguem ler o valor na composicao.
    val coords = remember { CoordHolder() }
    val currentDragging by rememberUpdatedState(dragging)
    val currentSelecting by rememberUpdatedState(selecting)
    // Faixas dos gestos do sistema, voltar nas laterais e inicio
    // embaixo, com piso de 32 dp: a sensibilidade do gesto pode ser
    // maior que o inset relatado, e a grade comeca a 18 dp da borda,
    // entao a faixa morde so a beirinha do icone da ponta.
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val gestureInsets = WindowInsets.systemGestures
    val edgeFloor = with(density) { 32.dp.toPx() }
    val leftEdge = maxOf(
        gestureInsets.getLeft(density, layoutDirection).toFloat(), edgeFloor
    )
    val rightEdge = maxOf(
        gestureInsets.getRight(density, layoutDirection).toFloat(), edgeFloor
    )
    val bottomEdge = maxOf(
        gestureInsets.getBottom(density).toFloat(), edgeFloor
    )
    val currentRootSize by rememberUpdatedState(rootSize)
    val currentLeftEdge by rememberUpdatedState(leftEdge)
    val currentRightEdge by rememberUpdatedState(rightEdge)
    val currentBottomEdge by rememberUpdatedState(bottomEdge)
    DisposableEffect(game.pkg) {
        onDispose { if (currentDragging) callbacks.onDragEnd(game, true, true) }
    }
    val lastPlayedText = remember(game.lastPlayed, usageGranted) {
        formatLastPlayed(game.lastPlayed, usageGranted)
    }
    Column(
        modifier = modifier
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = "${game.name}, $lastPlayedText"
                onClick {
                    callbacks.onClick(game)
                    true
                }
                if (!currentSelecting) {
                    onLongClick {
                        callbacks.onLongClick(
                            game,
                            coords.icon?.let { icon ->
                                Rect(
                                    icon.positionInRoot(),
                                    Size(
                                        icon.size.width.toFloat(),
                                        icon.size.height.toFloat()
                                    )
                                )
                            }
                        )
                        true
                    }
                }
            }
            .onGloballyPositioned {
                coords.cell = it
                callbacks.onPositioned(
                    game.pkg,
                    Rect(
                        it.positionInRoot(),
                        Size(it.size.width.toFloat(), it.size.height.toFloat())
                    )
                )
            }
            .pointerInput(game.pkg) {
            // Um gesto so para tocar, segurar e arrastar: toque curto abre,
            // segurar abre a janela na hora e soltar sem arrastar mantem
            // ela aberta, segurar e arrastar fecha a janela e organiza.
            // Antes de segurar, nada e consumido e a grade rola normal.
            // Cancelamento do sistema, gesto de voltar ou inicio
            // tomando o dedo, cancela esta corrotina: o finally apaga o
            // apertado para o icone nao ficar encolhido preso.
            try {
            awaitPointerEventScope {
                while (true) {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    fun rootPosition(position: Offset): Offset =
                        coords.cell?.localToRoot(position) ?: position
                    val downRoot = rootPosition(down.position)
                    // Nasceu na faixa do gesto do sistema: nao e toque,
                    // nao segura, nao arrasta. O sistema vence e a
                    // celula nem acende. Sem consumir nada, para nao
                    // atrapalhar o voltar nem o inicio.
                    if (startsInSystemGestureZone(
                            downRoot, currentRootSize,
                            currentLeftEdge, currentRightEdge, currentBottomEdge
                        )
                    ) {
                        continue
                    }
                    pressed = true
                    var lastRoot = downRoot
                    val beforeLongPress = withTimeoutOrNull(
                        viewConfiguration.longPressTimeoutMillis
                    ) {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: return@withTimeoutOrNull "cancel"
                            // Soltou ou cancelou: pressed vira falso nos
                            // dois casos. changedToUpOrCanceled nao existe
                            // na API publica do Compose e quebrou o build.
                            if (!change.pressed) {
                                // Soltar fora da celula nao abre o jogo.
                                val inside = coords.cell?.let { cell ->
                                    change.position.x >= -24f &&
                                        change.position.y >= -24f &&
                                        change.position.x <= cell.size.width + 24f &&
                                        change.position.y <= cell.size.height + 24f
                                } ?: true
                                // Soltada que e comeco de gesto do
                                // sistema, deslize curto para dentro ou
                                // para cima perto da margem, nao abre.
                                val survives = tapSurvivesSystemGesture(
                                    downRoot, rootPosition(change.position),
                                    currentRootSize,
                                    currentLeftEdge, currentRightEdge,
                                    currentBottomEdge,
                                    viewConfiguration.touchSlop
                                )
                                return@withTimeoutOrNull if (
                                    event.type == PointerEventType.Release &&
                                    inside && survives
                                ) {
                                    "tap"
                                } else {
                                    "cancel"
                                }
                            }
                            val position = rootPosition(change.position)
                            if ((position - downRoot).getDistance() >
                                viewConfiguration.touchSlop
                            ) {
                                return@withTimeoutOrNull "scroll"
                            }
                            lastRoot = position
                        }
                    }
                    when (beforeLongPress) {
                        "tap" -> {
                            pressed = false
                            callbacks.onClick(game)
                            continue
                        }
                        "scroll", "cancel" -> {
                            pressed = false
                            continue
                        }
                    }
                    val currentChange = currentEvent.changes
                        .firstOrNull { it.id == down.id }
                    if (currentChange == null || !currentChange.pressed) {
                        pressed = false
                        continue
                    }
                    if (currentSelecting) {
                        // No modo selecionar, segurar nao arrasta nem abre a
                        // janela: so espera soltar.
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                                ?: break
                            change.consume()
                            if (!change.pressed) break
                        }
                        pressed = false
                        continue
                    }
                    // Segurou: a janela abre na hora, sobre o aplicativo,
                    // como no Gaming Hub, com o dedo ainda no icone. Daqui
                    // em diante o toque e desta celula, a grade nao rola
                    // por baixo do dedo. So depois que arrasta e que a
                    // janela some e o arrasto organiza; soltar sem arrastar
                    // mantem a janela aberta para escolher.
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    callbacks.onLongClick(
                        game,
                        coords.icon?.let { icon ->
                            Rect(
                                icon.positionInRoot(),
                                Size(
                                    icon.size.width.toFloat(),
                                    icon.size.height.toFloat()
                                )
                            )
                        }
                    )
                    var total = Offset.Zero
                    var moved = false
                    var canceled = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            canceled = true
                            break
                        }
                        change.consume()
                        if (!change.pressed) {
                            canceled = event.type != PointerEventType.Release
                            break
                        }
                        val position = rootPosition(change.position)
                        val delta = position - lastRoot
                        lastRoot = position
                        total += delta
                        val dragDelta = if (!moved) {
                            val distance = total.getDistance()
                            if (distance > viewConfiguration.touchSlop) {
                                moved = true
                                // O arrasto comeca aqui: levanta o icone e
                                // a janela some no primeiro onDrag. O
                                // acumulado ate o limiar nao entra de uma
                                // vez, era o pulinho do icone.
                                callbacks.onDragStart(game)
                                total * ((distance - viewConfiguration.touchSlop) / distance)
                            } else {
                                Offset.Zero
                            }
                        } else {
                            delta
                        }
                        if (moved && callbacks.onDrag(game, dragDelta)) {
                            haptics.performHapticFeedback(
                                HapticFeedbackType.TextHandleMove
                            )
                        }
                    }
                    pressed = false
                    callbacks.onDragEnd(game, moved, canceled)
                }
            }
            } finally {
                pressed = false
                // Sistema tomou o dedo no meio do arrasto: encerra como
                // cancelado, desfazendo a reorganizacao parcial, igual
                // ao onDispose. Sem isso o arrasto ficava preso.
                if (currentDragging) callbacks.onDragEnd(game, true, true)
            }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                .onGloballyPositioned { coords.icon = it }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Com a janelinha aberta o icone respira junto,
                        // como na previa; arrastando, vale o levantamento
                        // do arrasto.
                        val iconScale = if (sheetScaleActive) callbacks.sheetIconScale() else scale
                        scaleX = iconScale
                        scaleY = iconScale
                    },
                contentAlignment = Alignment.Center
            ) {
                val icon = rememberIcon(game)
                if (icon == null) {
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))
                            .background(palette.press),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            game.name.take(1).uppercase(), color = palette.faint,
                            fontSize = 34.sp, fontWeight = FontWeight(650)
                        )
                    }
                } else {
                    Image(
                        icon, contentDescription = game.name,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                }
            }
            if (selecting) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 8.dp, y = 8.dp)
                        .size(27.dp)
                        .clip(CircleShape)
                        .background(
                            // Seletor no azul da identidade emery., nao
                            // mais branco.
                            if (selected) EmeryBlue else Color.Black.copy(alpha = 0.28f)
                        )
                        .border(
                            2.dp,
                            if (selected) EmeryBlue else Color.White,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            Icons.Filled.Check, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (pinned) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(EmeryBlue))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                game.name, color = palette.text, fontSize = 15.sp, fontWeight = FontWeight(550),
                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            lastPlayedText,
            color = palette.muted, fontSize = 12.5.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HubMenu(
    palette: Palette,
    sort: SortMode,
    theme: ThemeMode,
    enabled: Boolean = true,
    onAdd: () -> Unit,
    onSort: (SortMode) -> Unit,
    onTheme: (ThemeMode) -> Unit
) {
    var sortOpen by remember { mutableStateOf(false) }
    var themeOpen by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .width(272.dp)
            .heightIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .shadow(20.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(palette.menuBg)
            .border(1.dp, palette.menuLine, RoundedCornerShape(20.dp))
            .padding(8.dp)
    ) {
        MenuItem("Adicionar jogos", palette, enabled = enabled) { onAdd() }
        MenuItem("Ordenar", palette, chevron = true, expanded = sortOpen, enabled = enabled) { sortOpen = !sortOpen }
        AnimatedVisibility(
            visible = sortOpen,
            enter = expandVertically(tween(240)) + fadeIn(tween(240)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
        ) {
            Column {
                SubMenuItem("Alfabética", palette, sort == SortMode.ALPHA, enabled) { onSort(SortMode.ALPHA) }
                SubMenuItem("Jogados recentemente", palette, sort == SortMode.PLAYED, enabled) { onSort(SortMode.PLAYED) }
                SubMenuItem("Instalados recentemente", palette, sort == SortMode.INSTALLED, enabled) { onSort(SortMode.INSTALLED) }
                // Minha ordem saiu do menu a pedido do Emerson. A ordem
                // manual guardada continua valendo para quem ja arrastou, e
                // arrastar de novo volta para ela.
            }
        }
        MenuItem("Tema", palette, chevron = true, expanded = themeOpen, enabled = enabled) { themeOpen = !themeOpen }
        AnimatedVisibility(
            visible = themeOpen,
            enter = expandVertically(tween(240)) + fadeIn(tween(240)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
        ) {
            Column {
                SubMenuItem("Claro", palette, theme == ThemeMode.LIGHT, enabled) { onTheme(ThemeMode.LIGHT) }
                SubMenuItem("Escuro", palette, theme == ThemeMode.DARK, enabled) { onTheme(ThemeMode.DARK) }
                SubMenuItem("Sistema", palette, theme == ThemeMode.SYSTEM, enabled) { onTheme(ThemeMode.SYSTEM) }
            }
        }
    }
}

@Composable
private fun MenuItem(
    label: String,
    palette: Palette,
    chevron: Boolean = false,
    expanded: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(if (expanded) 90f else 0f, tween(200), label = "chevron")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.text, fontSize = 16.sp, fontWeight = FontWeight(550))
        if (chevron) {
            Text(
                "›", color = palette.muted, fontSize = 22.sp,
                modifier = Modifier.graphicsLayer { rotationZ = rotation }
            )
        }
    }
}

@Composable
private fun SubMenuItem(label: String, palette: Palette, checked: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(start = 28.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            color = if (checked) palette.text else palette.muted,
            fontSize = 15.sp,
            fontWeight = if (checked) FontWeight(600) else FontWeight(500)
        )
        if (checked) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = EmeryBlue, modifier = Modifier.size(18.dp))
        }
    }
}

// Um grupo da cascata da janelinha: so transformacao e opacidade,
// lidas dentro do graphicsLayer a cada quadro.
@Composable
private fun SheetCascade(
    index: Int,
    above: Boolean,
    itemVisual: (Int) -> SheetItemVisual,
    content: @Composable () -> Unit
) {
    Box(
        Modifier.graphicsLayer {
            val visual = itemVisual(index)
            scaleX = visual.scale
            scaleY = visual.scale
            alpha = visual.alpha
            translationY = (if (above) 1f else -1f) * visual.shiftDp.dp.toPx()
        }
    ) { content() }
}

@Composable
private fun GameSheet(
    widthDp: androidx.compose.ui.unit.Dp,
    game: Game,
    palette: Palette,
    pinned: Boolean,
    enabled: Boolean,
    itemVisual: (Int) -> SheetItemVisual,
    above: Boolean,
    onPin: () -> Unit,
    onInfo: () -> Unit,
    onRemove: () -> Unit,
    onSelect: () -> Unit,
    onUninstall: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(widthDp)
            .shadow(20.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(palette.menuBg)
            .border(1.dp, palette.menuLine, RoundedCornerShape(24.dp))
            .padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 8.dp)
    ) {
        SheetCascade(0, above, itemVisual) {
            Text(
                game.name, color = palette.text, fontSize = 17.5.sp, fontWeight = FontWeight(650),
                textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        SheetCascade(1, above, itemVisual) {
            SheetItem(
                if (pinned) "Desafixar do topo" else "Fixar no topo",
                Icons.Filled.PushPin, palette, enabled, onPin
            )
        }
        SheetCascade(2, above, itemVisual) {
            SheetItem("Informações", Icons.Filled.Info, palette, enabled, onInfo)
        }
        SheetCascade(3, above, itemVisual) {
            SheetItem("Remover do e. hub", Icons.Filled.Delete, palette, enabled, onRemove)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.menuLine))
        SheetCascade(4, above, itemVisual) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                SheetFoot("Selecionar", Icons.Filled.CheckCircle, palette, Modifier.weight(1f), enabled, onSelect)
                SheetFoot("Desinstalar", Icons.Filled.RemoveCircleOutline, palette, Modifier.weight(1f), enabled, onUninstall)
            }
        }
    }
}

@Composable
private fun SheetItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: Palette,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.text, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = palette.text, fontSize = 15.sp, fontWeight = FontWeight(500))
    }
}

@Composable
private fun SheetFoot(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: Palette,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = palette.text, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = palette.text, fontSize = 12.5.sp, fontWeight = FontWeight(550))
    }
}

@Composable
private fun AddGamesScreen(
    enabled: Boolean,
    palette: Palette,
    candidates: List<Game>,
    hidden: Set<String>,
    loading: Boolean,
    onClose: () -> Unit,
    onAdd: (Game) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        // Abriu para adicionar: busca focada e teclado na tela, sem
        // segundo toque. Pequena espera para a entrada assentar.
        delay(280)
        runCatching { focusRequester.requestFocus() }
        keyboard?.show()
    }
    val queryNorm = remember(query) { normalizeName(query.trim()) }
    val filtered = remember(candidates, queryNorm) {
        candidates.filter {
            queryNorm.isBlank() || it.nameNorm.contains(queryNorm)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(30.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Adicionar jogos", color = palette.text, fontSize = 26.sp, fontWeight = FontWeight(650))
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape)
                    .clickable(enabled = enabled) { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = palette.text, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.menuBg)
                .border(1.dp, palette.menuLine, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = palette.faint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("Buscar aplicativo", color = palette.faint, fontSize = 15.sp)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = palette.text, fontSize = 15.sp),
                    cursorBrush = SolidColor(EmeryBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { keyboard?.hide() }
                    ),
                    modifier = Modifier.fillMaxWidth()
                        .focusRequester(focusRequester)
                        .clearAndSetSemantics {
                            contentDescription = "Buscar aplicativo"
                        }
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape)
                        .clickable(enabled = enabled) { query = "" },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Close, contentDescription = "Limpar busca",
                        tint = palette.muted, modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(top = 50.dp), Alignment.Center) {
                Text(
                    when {
                        loading -> "Procurando aplicativos…"
                        candidates.isEmpty() -> "Todos os jogos já estão no e. hub."
                        else -> "Nada com esse nome."
                    },
                    color = palette.muted, fontSize = 15.sp, textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.pkg }) { game ->
                    Row(
                        modifier = Modifier
                            .animateItem(placementSpec = tween(220))
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled) { onAdd(game) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val icon = rememberIcon(game)
                            if (icon == null) {
                                Box(
                                    Modifier.fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.press),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        game.name.take(1).uppercase(),
                                        color = palette.faint, fontSize = 20.sp,
                                        fontWeight = FontWeight(650)
                                    )
                                }
                            } else {
                                Image(
                                    icon, contentDescription = game.name,
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.Medium,
                                    modifier = Modifier.fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                game.name, color = palette.text, fontSize = 16.sp,
                                fontWeight = FontWeight(550), maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                when {
                                    game.pkg in hidden -> "Removido do e. hub"
                                    game.isGameCategory -> "Jogo"
                                    game.isSystem -> "Aplicativo do sistema"
                                    else -> "Aplicativo"
                                },
                                color = palette.muted, fontSize = 13.sp
                            )
                        }
                        Icon(Icons.Filled.Add, contentDescription = "Adicionar ${game.name}", tint = EmeryBlue, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}
