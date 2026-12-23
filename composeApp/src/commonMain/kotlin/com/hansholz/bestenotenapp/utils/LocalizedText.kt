package com.hansholz.bestenotenapp.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Immutable
sealed interface LocalizedText {
    data class Resource(
        val resource: StringResource,
        val args: List<Any> = emptyList(),
    ) : LocalizedText

    data class Plural(
        val resource: PluralStringResource,
        val quantity: Int,
        val args: List<Any> = listOf(quantity),
    ) : LocalizedText

    data class Joined(
        val texts: List<LocalizedText>,
        val separator: String,
    ) : LocalizedText

    data class Raw(
        val text: String,
    ) : LocalizedText
}

fun localizedText(
    resource: StringResource,
    vararg args: Any,
): LocalizedText = LocalizedText.Resource(resource, args.toList())

fun localizedPlural(
    resource: PluralStringResource,
    quantity: Int,
    vararg args: Any,
): LocalizedText = LocalizedText.Plural(resource, quantity, if (args.isEmpty()) listOf(quantity) else args.toList())

fun List<LocalizedText>.joinToText(separator: String = ", "): LocalizedText = LocalizedText.Joined(this, separator)

@Composable
fun LocalizedText.resolve(): String =
    when (this) {
        is LocalizedText.Resource -> stringResource(resource, *args.map { it.resolveArg() }.toTypedArray())
        is LocalizedText.Plural -> pluralStringResource(resource, quantity, *args.map { it.resolveArg() }.toTypedArray())
        is LocalizedText.Joined -> texts.map { it.resolve() }.joinToString(separator)
        is LocalizedText.Raw -> text
    }

@Composable
private fun Any.resolveArg(): Any =
    when (this) {
        is LocalizedText -> resolve()
        is StringResource -> stringResource(this)
        else -> this
    }

suspend fun LocalizedText.load(): String =
    when (this) {
        is LocalizedText.Resource -> getString(resource, *args.map { it.loadArg() }.toTypedArray())
        is LocalizedText.Plural -> getPluralString(resource, quantity, *args.map { it.loadArg() }.toTypedArray())
        is LocalizedText.Joined -> texts.map { it.load() }.joinToString(separator)
        is LocalizedText.Raw -> text
    }

private suspend fun Any.loadArg(): Any =
    when (this) {
        is LocalizedText -> load()
        is StringResource -> getString(this)
        else -> this
    }
