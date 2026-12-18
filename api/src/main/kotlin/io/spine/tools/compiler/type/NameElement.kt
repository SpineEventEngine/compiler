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

package io.spine.tools.compiler.type

import io.spine.tools.code.Language

/**
 * A [CodeElement] that represents a name of a language-specific type.
 *
 * In Java, it would be a fully qualified class name.
 * In Kotlin — it could be a class name, an object name, or a function name.
 */
public interface NameElement<L : Language> : CodeElement<L>
