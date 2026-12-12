package io.reader.rebuild.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.reader.core.theme.ReaderDesignMetrics
import com.reader.core.theme.ReaderIconMapping
import com.reader.core.theme.ReaderIconRegistry
import com.reader.core.theme.ReaderTypographyMetric

@Composable
internal fun ReaderSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    prompt: String = "搜索",
    enabled: Boolean = true,
    onSubmit: (() -> Unit)? = null,
) {
    ReaderTextField(
        value = value,
        onValueChange = onValueChange,
        prompt = prompt,
        modifier = modifier,
        leadingIcon = ReaderIconRegistry.search,
        enabled = enabled,
        singleLine = true,
        imeAction = ImeAction.Search,
        onSubmit = onSubmit,
        showsClearButton = true,
        textMetric = ReaderDesignMetrics.searchFieldText,
    )
}

@Composable
internal fun ReaderTextField(
    value: String,
    onValueChange: (String) -> Unit,
    prompt: String,
    modifier: Modifier = Modifier,
    leadingIcon: ReaderIconMapping? = null,
    enabled: Boolean = true,
    secure: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    imeAction: ImeAction = ImeAction.Done,
    onSubmit: (() -> Unit)? = null,
    showsClearButton: Boolean = false,
    textMetric: ReaderTypographyMetric = ReaderDesignMetrics.rowLabel,
    textStyle: TextStyle? = null,
) {
    val colors = LocalReaderColors.current
    val shape = RoundedCornerShape(ReaderDesignMetrics.inputRadius.dp)
    val visualTransformation = remember(secure) {
        if (secure) PasswordVisualTransformation() else VisualTransformation.None
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp)
            .clip(shape)
            .background(colors.field)
            .border(1.dp, colors.outline, shape)
            .padding(horizontal = ReaderDesignMetrics.spaceSmall.dp),
        enabled = enabled,
        textStyle = (textStyle ?: readerTextStyle(textMetric)).copy(color = colors.primaryText),
        singleLine = singleLine,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (secure) KeyboardType.Password else KeyboardType.Text,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onDone = { onSubmit?.invoke() },
            onSearch = { onSubmit?.invoke() },
        ),
        cursorBrush = SolidColor(colors.accent),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = ReaderDesignMetrics.minimumActionTarget.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ReaderDesignMetrics.spaceExtraSmall.dp),
            ) {
                leadingIcon?.let {
                    ReaderIcon(
                        mapping = it,
                        description = null,
                        size = ReaderDesignMetrics.searchFilterIconSize.dp,
                        tint = colors.secondaryText,
                    )
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = prompt,
                            style = readerTextStyle(textMetric),
                            color = colors.secondaryText,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
                if (showsClearButton && value.isNotEmpty() && !secure) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.size(ReaderDesignMetrics.minimumActionTarget.dp),
                    ) {
                        ReaderIcon(
                            mapping = ReaderIconRegistry.close,
                            description = "清空输入",
                            size = 18.dp,
                            tint = colors.secondaryText,
                        )
                    }
                }
            }
        },
    )
}
