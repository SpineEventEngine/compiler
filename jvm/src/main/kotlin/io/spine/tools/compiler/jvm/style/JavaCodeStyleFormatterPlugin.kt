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

import io.spine.tools.compiler.plugin.Plugin

/**
 * A Compiler plugin that formats the Java code in the processing pipeline.
 *
 * The plugin is useful when <em>several</em> Compiler plugins generate
 * the code that is later needed to be brought to the same style.
 * In such a case, it is recommended to put `JavaCodeStyleFormatterPlugin` plugin at
 * the end of the list when passed to the Compiler.
 */
public class JavaCodeStyleFormatterPlugin : Plugin(
    listOf(PalantirJavaFormatter())
)
