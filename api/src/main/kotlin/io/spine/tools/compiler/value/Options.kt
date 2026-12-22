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

@file:JvmName("Options")

package io.spine.tools.compiler.value

import io.spine.base.FieldPath
import io.spine.base.FieldPathConstants
import io.spine.base.joined
import io.spine.option.MaxOption
import io.spine.option.MinOption
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.name
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.compiler.type.resolve
import io.spine.tools.compiler.value.OptionValue.Companion.DOUBLE
import io.spine.tools.compiler.value.OptionValue.Companion.INTEGER

/**
 * Parses the value of this `(min)` option into an instance of [Value].
 *
 * The value could be an integer, double, or a reference to another field.
 */
public fun MinOption.parse(field: Field, typeSystem: TypeSystem): Value =
    OptionValue("min", value, field, typeSystem).parse()

/**
 * Parses the value of this `(max)` option into an instance of [Value].
 *
 * The value could be an integer, double, or a reference to another field.
 */
public fun MaxOption.parse(field: Field, typeSystem: TypeSystem): Value =
    OptionValue("max", value, field, typeSystem).parse()

/**
 * Parses the value of the option into an instance of [Value].
 *
 * Supported value formats are [INTEGER], [DOUBLE], and [FieldPathConstants.REGEX].
 * Values in other formats will cause [IllegalStateException].
 */
private class OptionValue(
    private val optionName: String,
    private val value: String,
    private val field: Field,
    private val typeSystem: TypeSystem
) {
    private val sourceFieldName: String by lazy {
        field.name.value
    }

    private val messageTypeName: String by lazy {
        field.type.message.qualifiedName
    }

    init {
        // The `lazy` properties above are declared before this `init` block on
        // purpose: `optionPath()` reads them when the check below fails, and
        // Kotlin initializes property delegates in their declaration order.
        // Declaring them after `init` would leave the delegates uninitialized
        // when the check fails for an empty value, throwing `NullPointerException`
        // instead of the intended `IllegalStateException`.
        check(value.isNotEmpty()) {
            "${optionPath()} cannot be empty."
        }
    }

    fun parse(): Value {
        return when {
            value.matches(INTEGER) -> value { intValue = value.toLong() }
            value.matches(DOUBLE) -> value { doubleValue = value.toDouble() }
            value.matches(FieldPathConstants.REGEX) -> value {
                reference = reference {
                    type = field.type
                    target = checkFieldReference(FieldPath(value))
                }
            }
            else -> error("${optionPath()} has the value with unexpected format (`$value`).")
        }
    }

    private fun optionPath() =
        "The `($optionName)` option declared for the field `$sourceFieldName` of" +
                " the type `$messageTypeName`"

    /**
     * Ensures that the field specified in the [path] exists and is of
     * the same type as [field].
     *
     * @throws IllegalStateException if one of the conditions above is not met.
     */
    private fun checkFieldReference(path: FieldPath): FieldPath {
        val typeName = field.declaringType
        val message = typeSystem.findMessage(typeName)!!.first
        val referencedField = typeSystem.resolve(path, message)
        val sourceFieldType = field.type
        val referencedFieldType = referencedField.type
        check(referencedFieldType == sourceFieldType) {
            val referencedFieldPath = path.joined
            "The field `$referencedFieldPath` referenced in the `($optionName).value` option" +
                    " of the field `$sourceFieldName` of the type `$messageTypeName`" +
                    " is of type `${referencedFieldType.name}`" +
                    " but the field `$sourceFieldName` is of type `${sourceFieldType.name}`." +
                    " Please correct the field reference or change the type of `$sourceFieldName`."
        }
        return path
    }

    private companion object {
        private val INTEGER = Regex("^-?\\d+$")
        private val DOUBLE = Regex("^-?\\d+\\.\\d+$")
    }
}
