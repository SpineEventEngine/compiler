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

package io.spine.tools.compiler.gradle.api

import io.spine.tools.code.SourceSetName
import io.spine.tools.gradle.task.TaskWithSourceSetName
import io.spine.tools.compiler.gradle.api.Names.TASK_PREFIX
import io.spine.tools.compiler.gradle.api.Names.TASK_SUFFIX
import org.gradle.api.tasks.SourceSet

/**
 * Utilities for working with `launchSpineCompiler` tasks in a Gradle project.
 */
public object CompilerTask : TaskLocator() {

    /**
     * Obtains a name of the task for the given source set.
     */
    override fun nameFor(sourceSet: SourceSet): String {
        val ssn = SourceSetName(sourceSet.name)
        return CompilerTaskName(ssn).value()
    }
}

/**
 * The name of the `LaunchSpineCompiler` task for the given source set.
 */
public class CompilerTaskName(ssn: SourceSetName) :
    TaskWithSourceSetName("$TASK_PREFIX${ssn.toInfix()}$TASK_SUFFIX", ssn)
