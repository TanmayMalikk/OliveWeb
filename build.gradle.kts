// Contains the build.gradle code for this part of Olive.

import org.jetbrains.dokka.gradle.formats.DokkaFormatPlugin
import org.jetbrains.dokka.gradle.internal.InternalDokkaGradlePluginApi

/**
 * Adds the GitHub-flavoured Markdown format to Dokka so `dokkaGenerateMarkdown` writes `.md` pages.
 *
 * `scripts/build-dev-guide-api.mjs` copies those pages into `website/dev-guide/docs`.
 */
@OptIn(InternalDokkaGradlePluginApi::class)
abstract class DokkaMarkdownPlugin : DokkaFormatPlugin(formatName = "markdown") {
    override fun DokkaFormatPlugin.DokkaFormatPluginContext.configure() {
        project.dependencies {
            dokkaPlugin(dokka("gfm-plugin"))
            formatDependencies.dokkaPublicationPluginClasspathApiOnly.dependencies.addLater(
                dokka("gfm-template-processing-plugin")
            )
        }
    }
}

subprojects {
    plugins.withId("org.jetbrains.dokka") {
        apply<DokkaMarkdownPlugin>()
        extensions.configure<org.jetbrains.dokka.gradle.DokkaExtension> {
            // Keeps the pages about Olive code instead of every inherited Android framework member.
            dokkaPublications.configureEach { suppressInheritedMembers.set(true) }
            dokkaSourceSets.configureEach {
                documentedVisibilities.set(org.jetbrains.dokka.gradle.engine.parameters.VisibilityModifier.values().toSet())
            }
        }
    }
}

plugins {
    id("com.android.application") version "9.5.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21" apply false
    id("com.google.gms.google-services") version "4.6.0" apply false
    id("org.jetbrains.dokka") version "2.3.1" apply false
}

apply(from="gradle/architecture.gradle.kts")
