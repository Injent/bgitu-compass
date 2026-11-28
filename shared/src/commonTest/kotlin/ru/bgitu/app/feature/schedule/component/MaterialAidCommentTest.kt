package ru.bgitu.app.feature.schedule.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import ru.bgitu.app.core.utilui.formatTextWithLinks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class MaterialAidCommentTest {
    @Test
    fun httpsPrefixIsHiddenButClickOpensOriginalUrl() {
        var openedUrl: String? = null
        val text = formatTextWithLinks("Подробности: https://example.ru/aid", Color.Red) { openedUrl = it }
        assertEquals("Подробности: example.ru/aid", text.text)
        val annotation = text.getLinkAnnotations(0, text.length).single()
        val link = assertIs<LinkAnnotation.Url>(annotation.item)
        assertEquals("example.ru/aid", text.text.substring(annotation.start, annotation.end))
        assertEquals("https://example.ru/aid", link.url)
        assertEquals(Color.Red, link.styles?.style?.color)
        requireNotNull(link.linkInteractionListener).onClick(link)
        assertEquals("https://example.ru/aid", openedUrl)
    }

    @Test
    fun detectsMultipleLinksIncludingDomainsWithoutScheme() {
        val text = formatTextWithLinks(
            "https://example.org, http://other.org/info; t.me/profkom\nwww.example.ru/form.",
            Color.Red,
        ) {}
        assertEquals(
            "example.org, http://other.org/info; t.me/profkom\nwww.example.ru/form.",
            text.text
        )
        assertEquals(
            listOf("https://example.org", "http://other.org/info", "https://t.me/profkom", "https://www.example.ru/form"),
            text.getLinkAnnotations(0, text.length).map { (it.item as LinkAnnotation.Url).url }
        )
    }

    @Test
    fun preservesPunctuationAndBalancedParenthesesInUrls() {
        val text = formatTextWithLinks(
            "Откройте (https://example.org/info_(aid)), затем «https://other.ru/form». Спасибо!",
            Color.Red,
        ) {}
        assertEquals(
            "Откройте (example.org/info_(aid)), затем «other.ru/form». Спасибо!",
            text.text
        )
        val links = text.getLinkAnnotations(0, text.length)
        assertEquals(listOf("https://example.org/info_(aid)", "https://other.ru/form"), links.map {
            (it.item as LinkAnnotation.Url).url
        })
        assertEquals("example.org/info_(aid)", text.text.substring(links.first().start, links.first().end))
    }

    @Test
    fun plainTextAndEmailAddressesRemainUnchanged() {
        val comment = "Заявления принимаются лично. Почта: union@sub.example.ru\nПриносите документы."
        val text = formatTextWithLinks(comment, Color.Red) {}
        assertEquals(comment, text.text)
        assertTrue(text.getLinkAnnotations(0, text.length).isEmpty())
    }

    @Test
    fun schemeMatchingIsCaseInsensitiveAndCyrillicDomainsAreSupported() {
        val text = formatTextWithLinks("HTTPS://Example.org/form и пример.рф/анкета", Color.Red) {}
        assertEquals("Example.org/form и пример.рф/анкета", text.text)
        assertEquals(
            listOf("HTTPS://Example.org/form", "https://пример.рф/анкета"),
            text.getLinkAnnotations(0, text.length).map { (it.item as LinkAnnotation.Url).url }
        )
    }
}
