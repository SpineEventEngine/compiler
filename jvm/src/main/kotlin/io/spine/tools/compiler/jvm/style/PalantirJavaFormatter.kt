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

import com.palantir.javaformat.java.Formatter
import com.palantir.javaformat.java.JavaFormatterOptions
import com.palantir.javaformat.java.JavaFormatterOptions.Style
import io.spine.tools.code.Java
import io.spine.tools.compiler.jvm.render.JavaRenderer
import io.spine.tools.compiler.render.SourceFile
import io.spine.tools.compiler.render.SourceFileSet
import io.spine.tools.compiler.render.forEachOfLanguage

/**
 * Java style formatter based on Palantir Java Format library.
 *
 * This formatter is currently used instead of [PsiJavaCodeStyleFormatter] which
 * was used before.
 *
 * The reason for migrating to Palantir Java Format is that it is faster.
 * The downside of this switch is that [JavaCodeStyle] options are not applicable.
 * The Palantir formatter, being based on Google Java Code Style formatter, does not
 * allow much of customization apart from the minimal style options passed
 * as an argument to [Formatter.createFormatter] factory function.
 *
 * @see PsiJavaCodeStyleFormatter
 */
internal class PalantirJavaFormatter : JavaRenderer() {

    private val formatter by lazy {
        Formatter.createFormatter(
            JavaFormatterOptions.builder()
                .style(Style.AOSP)
                .build()
        )
    }

    override fun render(sources: SourceFileSet) {
        sources.forEachOfLanguage<Java> {
            reformat(it)
        }
    }

    private fun reformat(file: SourceFile<Java>) {
        val code = file.code()
        val formatted = formatter.formatSource(code)
        file.overwrite(formatted)
    }
}
