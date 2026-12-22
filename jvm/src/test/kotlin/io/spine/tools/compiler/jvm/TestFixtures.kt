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

import io.kotest.matchers.shouldBe
import io.spine.io.Resource
import io.spine.tools.compiler.jvm.JavaElement
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.div
import kotlin.io.path.writeText

/**
 * Obtains a Java file path, assuming this string is a fully qualified class name.
 */
internal fun String.toSourcePath(): Path = Path(replace(".", "//") + ".java")

internal fun assertCode(element: JavaElement, code: String) {
    "$element" shouldBe code
}

/**
 * Reads a text file from resources and writes it to the given directory.
 */
internal fun copyResource(fileName: String, outDir: Path) {
    val resource = Resource.file(fileName, object{}.javaClass.classLoader)
    val loaded = resource.read()
    val outFile = outDir / fileName
    outFile.parent.toFile().mkdirs()
    outFile.writeText(loaded)
}
