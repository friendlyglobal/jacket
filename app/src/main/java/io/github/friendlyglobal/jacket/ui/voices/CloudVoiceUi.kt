package io.github.friendlyglobal.jacket.ui.voices

import android.content.Context
import android.content.Intent
import android.icu.text.NumberFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.ui.AdaptiveSheet
import io.github.friendlyglobal.jacket.ui.Haptics
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.asHeading
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.voice.CloudProblem
import io.github.friendlyglobal.jacket.voice.CloudVoices
import io.github.friendlyglobal.jacket.voice.VoiceGender
import io.github.friendlyglobal.jacket.voice.VoiceRef
import io.github.friendlyglobal.jacket.voices
import kotlinx.coroutines.launch
import java.util.Locale

/*
 * The cloud voice: Google's, with a key the listener makes for themselves.
 *
 * It is off until a key is given, and the sheet that takes the key says first what changes: what
 * is sent, to whom, and who pays. After that the same sheet has the voices to choose from, what
 * has been used of the month's free characters, and the way to be rid of it all.
 */

/** Where a key is made, in the listener's own Google account. */
private const val GOOGLE_KEYS = "https://console.cloud.google.com/apis/library/texttospeech.googleapis.com"

/** What went wrong with the cloud voice, in plain words and with what to do about it. */
internal fun CloudProblem.Kind.said(context: Context): String = context.getString(
    when (this) {
        CloudProblem.Kind.UNREACHABLE -> R.string.cloud_problem_unreachable
        CloudProblem.Kind.KEY -> R.string.cloud_problem_key
        CloudProblem.Kind.NOT_ALLOWED -> R.string.cloud_problem_not_allowed
        CloudProblem.Kind.QUOTA -> R.string.cloud_problem_quota
        CloudProblem.Kind.REFUSED -> R.string.cloud_problem_refused
        CloudProblem.Kind.LIMIT -> R.string.cloud_problem_limit
    },
)

@Composable
private fun number(value: Long): String {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.ROOT
    return remember(value, locale) { NumberFormat.getIntegerInstance(locale).format(value) }
}

/** The cloud voice, set up or chosen from. [chosen] is the one that has been picked for [language], if one has. */
@Composable
internal fun CloudVoiceSheet(
    language: String?,
    chosen: VoiceRef?,
    previewer: VoicePreviewer,
    haptics: Haptics,
    onChoose: (VoiceRef) -> Unit,
    /** The key has been removed: whatever was read by a cloud voice needs another. */
    onForget: () -> Unit,
    onGone: () -> Unit,
) {
    val voices = LocalContext.current.voices
    val cloud = voices.cloud
    val state by cloud.state.collectAsStateWithLifecycle()
    AdaptiveSheet(onGone, fullHeight = true) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp).navigationBarsPadding()) {
            Text(
                stringResource(R.string.cloud_voice), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp).asHeading(),
            )
            if (state.pack == null) SetUp(cloud, haptics) else {
                InUse(state, cloud, haptics)
                Choices(state, language, chosen, previewer, haptics, onChoose)
                TextButton(onClick = { haptics.confirm(); voices.forgetCloud(); onForget() }, modifier = Modifier.padding(top = 12.dp)) {
                    Icon(JacketIcons.Delete, null, Modifier.size(ButtonDefaults.IconSize))
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(R.string.cloud_remove_key))
                }
            }
        }
    }
}

/** What it is, what it sends and who pays; then the key. */
@Composable
private fun SetUp(cloud: CloudVoices, haptics: Haptics) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<CloudProblem.Kind?>(null) }
    val use = {
        if (key.isNotBlank() && !checking) {
            checking = true
            problem = null
            scope.launch {
                problem = cloud.use(key)
                checking = false
                if (problem == null) haptics.confirm() else haptics.reject()
            }
        }
    }
    Column(Modifier.padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.cloud_setup_body), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.cloud_setup_sends), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.cloud_setup_cost, number(CloudVoices.FREE_CHARACTERS)), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(R.string.cloud_setup_how), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { haptics.tick(); runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, GOOGLE_KEYS.toUri())) } },
            shapes = ButtonDefaults.shapes(),
        ) { Text(stringResource(R.string.cloud_open_google)) }
        OutlinedTextField(
            value = key,
            onValueChange = { key = it; problem = null },
            label = { Text(stringResource(R.string.cloud_key)) },
            singleLine = true,
            isError = problem != null,
            supportingText = { Text(problem?.said(context) ?: stringResource(R.string.cloud_key_stays)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { use() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = use, enabled = key.isNotBlank() && !checking, shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            if (checking) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            }
            Text(stringResource(if (checking) R.string.cloud_checking else R.string.cloud_use_key))
        }
    }
}

/** What has been used this month, whether to stop at the free limit, and what is wrong, if anything is. */
@Composable
private fun InUse(state: CloudVoices.State, cloud: CloudVoices, haptics: Haptics) {
    val context = LocalContext.current
    AnimatedVisibility(state.problem != null) {
        Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 12.dp)) {
            Text(state.problem?.said(context).orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            if (state.problem != CloudProblem.Kind.LIMIT) {
                TextButton(onClick = { haptics.tick(); cloud.tryAgain() }) { Text(stringResource(R.string.voice_download_again)) }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        SegmentedListItem(
            shapes = ListItemDefaults.segmentedShapes(0, 2),
            supportingContent = {
                Column {
                    Text(stringResource(R.string.cloud_used, number(state.used), number(CloudVoices.FREE_CHARACTERS)))
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.used.toFloat() / CloudVoices.FREE_CHARACTERS).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().decorative(),
                        color = if (state.overFree) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                }
            },
        ) { Text(stringResource(R.string.cloud_key_ending, state.keyEnd)) }
        SegmentedListItem(
            checked = state.stopAtFree,
            onCheckedChange = { on -> haptics.toggle(on); cloud.stopAtFree(on) },
            modifier = Modifier.semantics { role = Role.Switch },
            shapes = ListItemDefaults.segmentedShapes(1, 2),
            supportingContent = { Text(stringResource(R.string.cloud_stop_description)) },
            trailingContent = { Switch(checked = state.stopAtFree, onCheckedChange = null) },
        ) { Text(stringResource(R.string.cloud_stop_at_free)) }
    }
}

@Composable
private fun Choices(
    state: CloudVoices.State,
    language: String?,
    chosen: VoiceRef?,
    previewer: VoicePreviewer,
    haptics: Haptics,
    onChoose: (VoiceRef) -> Unit,
) {
    val pack = state.pack ?: return
    if (!pack.speaks(language)) {
        Text(
            stringResource(R.string.cloud_not_in_language, languageName(language)),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp),
        )
        return
    }
    Column(Modifier.padding(top = 16.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        pack.voices.forEachIndexed { index, voice ->
            val ref = VoiceRef(pack.id, voice.id)
            val hearing = previewer.playing == ref.toString()
            SegmentedListItem(
                selected = ref == chosen,
                onClick = { onChoose(ref) },
                shapes = ListItemDefaults.segmentedShapes(index, pack.voices.size),
                leadingContent = {
                    FilledTonalIconButton(onClick = { haptics.tick(); previewer.toggle(ref, language) }, enabled = state.up) {
                        Icon(
                            if (hearing) JacketIcons.Stop else JacketIcons.Play,
                            if (hearing) stringResource(R.string.voice_stop_sample) else stringResource(R.string.voice_hear, voice.name),
                        )
                    }
                },
                supportingContent = voice.gender?.let { gender ->
                    { Text(stringResource(if (gender == VoiceGender.FEMALE) R.string.cloud_voice_female else R.string.cloud_voice_male)) }
                },
                trailingContent = if (ref == chosen) {
                    { Icon(JacketIcons.Check, null) }
                } else null,
            ) { Text(voice.name) }
        }
    }
}

/** The cloud voice's row at the foot of the list of voices: the one that reads, or the way to one. */
@Composable
internal fun CloudVoiceRow(
    /** The cloud voice picked for this language, whether or not it can speak just now. */
    picked: VoiceRef?,
    /** It is the one reading. */
    reading: Boolean,
    index: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val state by context.voices.cloud.state.collectAsStateWithLifecycle()
    val name = picked?.let { state.pack?.voice(it.voice)?.name }
    val problem = state.problem?.takeIf { name != null }
    SegmentedListItem(
        selected = reading,
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        leadingContent = { Icon(JacketIcons.Cloud, null, Modifier.padding(horizontal = 8.dp)) },
        supportingContent = {
            when {
                problem != null -> Text(problem.said(context), color = MaterialTheme.colorScheme.error)
                name != null -> Text(stringResource(R.string.cloud_voice_tag))
                else -> Text(stringResource(R.string.cloud_voice_description))
            }
        },
        trailingContent = {
            Row {
                if (reading) Icon(JacketIcons.Check, null)
                Icon(JacketIcons.Next, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    ) { Text(name ?: stringResource(R.string.cloud_voice)) }
}
