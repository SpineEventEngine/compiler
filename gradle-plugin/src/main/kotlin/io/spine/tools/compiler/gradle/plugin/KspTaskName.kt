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

package io.spine.tools.compiler.gradle.plugin

import io.spine.tools.code.SourceSetName
import io.spine.tools.gradle.task.TaskWithSourceSetName
import org.gradle.api.tasks.SourceSet

/**
 * The name of the Kotlin Symbol Processing (KSP) task, such as `kspKotlin` or `kspTestKotlin`.
 */
internal class KspTaskName(ssn: SourceSetName) :
    TaskWithSourceSetName("ksp${ssn.toInfix()}Kotlin", ssn) {

    companion object {

        /**
         * Obtains the task name for the given source set.
         */
        fun of(ss: SourceSet) = KspTaskName(SourceSetName(ss.name))
    }
}
