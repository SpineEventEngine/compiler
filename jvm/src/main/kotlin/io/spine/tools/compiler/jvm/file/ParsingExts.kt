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

package io.spine.tools.compiler.jvm.file

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiJavaFile
import io.spine.tools.compiler.jvm.ClassName
import io.spine.tools.compiler.render.SourceFile
import io.spine.string.Separator
import io.spine.tools.compiler.render.Text
import io.spine.tools.psi.convertLineSeparators
import io.spine.tools.psi.java.Environment
import io.spine.tools.psi.java.Parser
import io.spine.tools.psi.java.locate

/**
 * Prints the lines of the text into a single string using the system line separator.
 */
@Deprecated(message = "Use plain string values instead.", ReplaceWith("value"))
internal fun Text.printLines(): String =
        lines().joinToString(separator = Separator.system.value)

/**
 * Obtains the instance of [PsiFile] for this text.
 */
public fun Text.psiFile(): PsiJavaFile =
    TextToPsiParser.get(this)

/**
 * Locates a class or an enum with the given [name] in the [Text].
 *
 * @return the instance of [PsiClass] if found, `null` otherwise.
 */
public fun Text.locate(name: ClassName): PsiClass? {
    val psiFile = psiFile()
    val psiClass = psiFile.locate(name.simpleNames)
    return psiClass
}

/**
 * Obtains an instance of [PsiJavaFile] that corresponds to this source file.
 *
 * The content of the source file is parsed.
 * The instance of `PsiJavaFile` is not tied to a file on the disk.
 */
@Deprecated(
    message = "Please use `psi()` instead",
    replaceWith = ReplaceWith("psi() as PsiJavaFile")
)
public fun SourceFile<*>.toPsi(): PsiJavaFile {
    check(isJava) {
        "Unable to convert non-Java file `$relativePath` to ${PsiJavaFile::class.java.simpleName}."
    }
    val psiFile = psi()
    return psiFile as PsiJavaFile
}

/**
 * The cache that allows avoiding repeated parsing of a [Text] instance for
 * obtaining corresponding [PsiJavaFile].
 */
private object TextToPsiParser {

    private const val LIMIT = 300L

    fun get(text: Text): PsiJavaFile {
        return cache.get(text)
    }

    @Deprecated(message = "Please use `SourceFile.psi()` instead.")
    fun get(file: SourceFile<*>): PsiJavaFile {
        @Suppress("DEPRECATION")
        return cache.get(file.text())
    }

    private val parser by lazy {
        Environment.setUp()
        Parser(Environment.project)
    }

    private val cache: LoadingCache<Text, PsiJavaFile> =
        CacheBuilder.newBuilder()
            .maximumSize(LIMIT)
            .build(Loader)

    private object Loader : CacheLoader<Text, PsiJavaFile>() {
        override fun load(key: Text): PsiJavaFile =
            parser.parse(key.value.convertLineSeparators())
    }
}
