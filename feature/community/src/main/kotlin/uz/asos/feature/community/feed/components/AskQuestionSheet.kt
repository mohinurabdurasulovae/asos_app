/*
 * AskQuestionSheet.kt
 * Module: :feature:community   ·   Work package: WP-12
 *
 * "Savol berish" bottom sheet: community chips, question title, details, optional article number,
 * "Anonim joylash" switch and the Joylash button. Limits follow POST /v1/posts (title 10–255,
 * body 20–8000).
 */
package uz.asos.feature.community.feed.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.component.AsosButton
import uz.asos.core.designsystem.component.AsosChip
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.model.community.Community
import uz.asos.core.model.community.CommunityRules
import uz.asos.feature.community.R
import uz.asos.feature.community.feed.AskQuestionForm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AskQuestionSheet(
    form: AskQuestionForm,
    communities: List<Community>,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onCommunityChange: (String?) -> Unit,
    onArticleChange: (String) -> Unit,
    onAnonymousChange: (Boolean) -> Unit,
    onSubmit: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AsosColors.Surface,
        shape = AsosShapes.R24,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.community_ask_title),
                style = AsosTextStyles.SectionTitle,
                color = AsosColors.Navy,
            )

            if (communities.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FieldLabel(stringResource(R.string.community_ask_community))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        communities.forEach { community ->
                            AsosChip(
                                label = UzbekFormatters.display(community.title),
                                selected = form.communitySlug == community.slug,
                                onClick = {
                                    onCommunityChange(community.slug.takeUnless { form.communitySlug == it })
                                },
                            )
                        }
                    }
                }
            }

            SheetField(
                label = stringResource(R.string.community_ask_question),
                value = form.title,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.community_ask_question_placeholder),
                error = form.titleError,
                counter = stringResource(R.string.community_ask_counter, form.title.length, CommunityRules.TITLE_MAX),
                minHeight = 52.dp,
                singleLine = false,
                maxLines = 3,
            )
            SheetField(
                label = stringResource(R.string.community_ask_details),
                value = form.body,
                onValueChange = onBodyChange,
                placeholder = stringResource(R.string.community_ask_details_placeholder),
                error = form.bodyError,
                counter = stringResource(R.string.community_ask_counter, form.body.length, CommunityRules.BODY_MAX),
                minHeight = 132.dp,
                singleLine = false,
                maxLines = 10,
            )
            SheetField(
                label = stringResource(R.string.community_ask_article),
                value = form.articleText,
                onValueChange = onArticleChange,
                placeholder = stringResource(R.string.community_ask_article_placeholder),
                error = form.articleError,
                counter = null,
                minHeight = 52.dp,
                singleLine = true,
                maxLines = 1,
                keyboardType = KeyboardType.Number,
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(AsosIcons.EyeOff, contentDescription = null, tint = AsosColors.Text3, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.community_ask_anonymous),
                    style = AsosTextStyles.RowTitleRegular,
                    color = AsosColors.Navy,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = form.isAnonymous,
                    onCheckedChange = onAnonymousChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = AsosColors.Brand600,
                        checkedThumbColor = AsosColors.Surface,
                        uncheckedTrackColor = AsosColors.Track,
                        uncheckedThumbColor = AsosColors.Surface,
                        uncheckedBorderColor = AsosColors.Track,
                    ),
                )
            }

            AsosButton(
                text = stringResource(if (form.isSending) R.string.community_ask_sending else R.string.community_ask_submit),
                onClick = onSubmit,
                enabled = form.canSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text = text, style = AsosTextStyles.Subtitle.copy(fontWeight = FontWeight.Bold), color = AsosColors.Navy)
}

@Composable
private fun SheetField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    counter: String?,
    minHeight: Dp,
    singleLine: Boolean,
    maxLines: Int,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { FieldLabel(label) }
            counter?.let { Text(text = it, style = AsosTextStyles.Meta, color = AsosColors.Text2) }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = maxLines,
            textStyle = AsosTextStyles.Body.copy(fontSize = 15.sp, color = AsosColors.Navy),
            cursorBrush = SolidColor(AsosColors.Brand500),
            keyboardOptions = KeyboardOptions(
                capitalization = if (keyboardType == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
                keyboardType = keyboardType,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .background(AsosColors.Background, AsosShapes.R16)
                        .border(1.5.dp, if (error != null) AsosColors.Error else AsosColors.Border, AsosShapes.R16)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, style = AsosTextStyles.Body.copy(fontSize = 15.sp), color = AsosColors.SoftGray)
                    }
                    inner()
                }
            },
        )
        error?.let { Text(text = it, style = AsosTextStyles.Meta, color = AsosColors.ErrorOnLight) }
    }
}
