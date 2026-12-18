/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.tools.compiler.jvm.style

import com.intellij.psi.codeStyle.JavaCodeStyleSettings
import io.spine.tools.compiler.jvm.render.JavaRenderer
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.render.forEachOfLanguage
import io.spine.tools.compiler.settings.defaultConsumerId
import io.spine.tools.compiler.settings.loadSettings
import io.spine.tools.code.Java
import io.spine.tools.psi.codeStyleManager
import io.spine.tools.psi.codeStyleSettings
import io.spine.tools.psi.content
import io.spine.tools.psi.convertLineSeparators
import io.spine.tools.psi.force
import io.spine.tools.psi.get
import io.spine.tools.psi.java.Environment
import io.spine.tools.psi.java.Parser
import io.spine.tools.psi.java.execute

/**
 * Reformats Java source code files using settings passed as a [JavaCodeStyle] instance.
 *
 * If no settings are passed, default Java code style settings used in Spine SDK are applied.
 *
 * @see javaCodeStyleDefaults
 * @see PalantirJavaFormatter
 */
public class PsiJavaCodeStyleFormatter : JavaRenderer() {

    override val consumerId: String = settingsId

    private val project = Environment.project

    private val codeStyle: JavaCodeStyle by lazy {
        if (settingsAvailable()) {
            loadSettings<JavaCodeStyle>()
        } else {
            javaCodeStyleDefaults()
        }
    }

    private var appliedToIntelliJ: Boolean = false

    private fun applyStyleToIntelliJ() {
        if (!appliedToIntelliJ) {
            val ijCodeStyleSettings = project.codeStyleSettings
            val ijJavaCodeStyleSettings = ijCodeStyleSettings.get<JavaCodeStyleSettings>()
            codeStyle.run {
                applyTo(ijCodeStyleSettings)
                applyTo(ijJavaCodeStyleSettings)
            }
            project.force(ijCodeStyleSettings)
            appliedToIntelliJ = true
        }
    }

    private val parser by lazy {
        Parser(project)
    }

    override fun render(sources: SourceFileSet) {
        applyStyleToIntelliJ()
        sources.forEachOfLanguage<Java> {
            reformat(it)
        }
    }

    private fun reformat(file: SourceFile<Java>) {
        val withAdjustedSeparators = file.code().convertLineSeparators()
        val outputFile = file.outputPath.toFile()
        val psiFile = parser.parse(withAdjustedSeparators, outputFile)
        execute {
            project.codeStyleManager.reformat(psiFile)
        }
        val updatedCode = psiFile.content()
        file.overwrite(updatedCode)
    }

    public companion object {

        /**
         * The ID to be used when passing settings to [PsiJavaCodeStyleFormatter].
         */
        public val settingsId: String = JavaCodeStyle::class.java.defaultConsumerId
    }
}
