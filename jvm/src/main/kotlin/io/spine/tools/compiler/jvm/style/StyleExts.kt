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

import com.intellij.psi.codeStyle.CodeStyleSettings
import com.intellij.psi.codeStyle.JavaCodeStyleSettings
import com.intellij.psi.codeStyle.PackageEntry
import com.intellij.psi.codeStyle.PackageEntryTable
import io.spine.tools.compiler.jvm.style.Defaults.CONTINUATION_INDENT
import io.spine.tools.compiler.jvm.style.Defaults.INDENT
import io.spine.tools.compiler.jvm.style.Defaults.ON_DEMAND_IMPORT_THRESHOLD
import io.spine.tools.compiler.style.indentOptions

/**
 * Creates an instance of [ImportOnDemand] with the default values.
 *
 * The returned instance:
 *  - instructs that on-demand imports are not used neither for classes, nor for static imports;
 *  - has the [packages][ImportOnDemand.getPackages] list is empty.
 *
 * @see [com.intellij.psi.codeStyle.JavaCodeStyleSettings]
 */
public fun importOnDemandDefaults(): ImportOnDemand = importOnDemand {
    // Unlike IntelliJ, which sets the `CLASS_COUNT_TO_USE_IMPORT_ON_DEMAND` to `5`, our
    // default value forces NOT using on-demand imports as much as possible.
    classCount = ON_DEMAND_IMPORT_THRESHOLD

    // Similarly to static imports, we want them all rather than star imports.
    nameCount = ON_DEMAND_IMPORT_THRESHOLD
}

/**
 * Obtains an instance of [JavaCodeStyle] with the values used by default
 * in the Java code of Spine SDK.
 */
public fun javaCodeStyleDefaults(): JavaCodeStyle = javaCodeStyle {
    importSettings = importSettings {
        onDemand = importOnDemandDefaults()
    }

    indentOptions = indentOptions {
        indentSize = INDENT
        continuationIndentSize = CONTINUATION_INDENT
    }
}

/**
 * Applies common language settings stored in this [JavaCodeStyle] to
 * the given common style settings of the IntelliJ Platform.
 */
public fun JavaCodeStyle.applyTo(ij: CodeStyleSettings) {
    with(ij.indentOptions) {
        INDENT_SIZE = indentOptions.indentSize
        CONTINUATION_INDENT_SIZE = indentOptions.continuationIndentSize
    }
}

/**
 * Applies values of this [JavaCodeStyle] to corresponding properties of
 * IntelliJ Platform type [JavaCodeStyleSettings].
 */
public fun JavaCodeStyle.applyTo(ij: JavaCodeStyleSettings) {
    with(ij) {
        with(importSettings.innerClasses) {
            isInsertInnerClassImports = insert
            doNotImportInner = excludeList
        }

        with(importSettings.onDemand) {
            classCountToUseImportOnDemand = classCount
            namesCountToUseImportOnDemand = nameCount
            // There's no setter for this property in the version of the IntelliJ Platform
            // dependency we use at the time of writing. So, we use the public field directly.
            PACKAGES_TO_USE_IMPORT_ON_DEMAND = packages.toIntelliJ()
        }

        with(importSettings.importLayout) {
            // There's no setter for this property in the version of the IntelliJ Platform
            // dependency we use at the time of writing. So, we use the public field directly.
            IMPORT_LAYOUT_TABLE = toIntelliJ()
        }
    }
}

private fun PackageTable.toIntelliJ(): PackageEntryTable {
    val result = PackageEntryTable()
    entryList.forEach {
        result.addEntry(it.toIntelliJ())
    }
    return result
}

private fun PackageTable.Entry.toIntelliJ(): PackageEntry =
    PackageEntry(isStatic, packageName, withSubpackages)

