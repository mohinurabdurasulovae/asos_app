/*
 * ReplyComposer.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * Bottom composer: "Javobingizni yozing…" field (48 dp, 16 dp corners) with the blue send button,
 * "Anonim javob berish" switch, and a "… ga javob ×" line when answering a comment.
 * Guests get a sign-in prompt instead.
 */
package uz.asos.feature.community.post.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.component.AsosButton
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.feature.community.R
import uz.asos.feature.community.post.ReplyDraft

@Composable
internal fun ReplyComposer(
    draft: ReplyDraft,
    isSignedIn: Boolean,
    focusRequester: FocusRequester,
    onTextChange: (String) -> Unit,
    onAnonymousChange: (Boolean) -> Unit,
    onCancelReply: () -> Unit,
    onSend: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AsosColors.Surface)
            .imePadding()
            .navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(AsosColors.Divider))
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isSignedIn) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.community_reply_signin),
                        style = AsosTextStyles.BodySmall,
                        color = AsosColors.Text3,
                        modifier = Modifier.weight(1f),
                    )
                    AsosButton(text = stringResource(R.string.community_signin_action), onClick = onSignIn, height = 44.dp)
                }
            } else {
                SignedInComposer(
                    draft = draft,
                    focusRequester = focusRequester,
                    onTextChange = onTextChange,
                    onAnonymousChange = onAnonymousChange,
                    onCancelReply = onCancelReply,
                    onSend = onSend,
                )
            }
        }
    }
}

@Composable
private fun SignedInComposer(
    draft: ReplyDraft,
    focusRequester: FocusRequester,
    onTextChange: (String) -> Unit,
    onAnonymousChange: (Boolean) -> Unit,
    onCancelReply: () -> Unit,
    onSend: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        draft.parentName?.let { name ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.community_reply_to, UzbekFormatters.display(name)),
                    style = AsosTextStyles.Meta.copy(fontWeight = FontWeight.Bold),
                    color = AsosColors.Brand600,
                    modifier = Modifier.weight(1f),
                )
                val cancel = stringResource(R.string.community_cancel_reply)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(AsosShapes.Circle)
                        .clickable(role = Role.Button, onClickLabel = cancel, onClick = onCancelReply),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(AsosIcons.Close, contentDescription = cancel, tint = AsosColors.Text2, modifier = Modifier.size(14.dp))
                }
            }
        }

        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val placeholder = stringResource(R.string.community_reply_placeholder)
            BasicTextField(
                value = draft.text,
                onValueChange = onTextChange,
                enabled = !draft.isSending,
                maxLines = 5,
                textStyle = AsosTextStyles.BodySmall.copy(fontSize = 15.sp, color = AsosColors.Navy),
                cursorBrush = SolidColor(AsosColors.Brand500),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Default),
                keyboardActions = KeyboardActions.Default,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .semantics { contentDescription = placeholder },
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .background(AsosColors.Background, AsosShapes.R16)
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (draft.text.isEmpty()) {
                            Text(text = placeholder, style = AsosTextStyles.BodySmall.copy(fontSize = 15.sp), color = AsosColors.SoftGray)
                        }
                        inner()
                    }
                },
            )
            val sendLabel = stringResource(R.string.community_send)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(AsosShapes.R16)
                    .background(if (draft.canSend) AsosColors.Brand600 else AsosColors.Brand200)
                    .clickable(enabled = draft.canSend, role = Role.Button, onClickLabel = sendLabel, onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                if (draft.isSending) {
                    CircularProgressIndicator(color = AsosColors.Surface, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(AsosIcons.Send, contentDescription = sendLabel, tint = AsosColors.Surface, modifier = Modifier.size(20.dp))
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Switch(
                checked = draft.isAnonymous,
                onCheckedChange = onAnonymousChange,
                modifier = Modifier.scale(0.7f),
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AsosColors.Brand600,
                    checkedThumbColor = AsosColors.Surface,
                    uncheckedTrackColor = AsosColors.Track,
                    uncheckedThumbColor = AsosColors.Surface,
                    uncheckedBorderColor = AsosColors.Track,
                ),
            )
            Text(
                text = stringResource(R.string.community_reply_anonymous),
                style = AsosTextStyles.Tag.copy(fontWeight = FontWeight.SemiBold),
                color = AsosColors.Text3,
            )
        }
    }
}
