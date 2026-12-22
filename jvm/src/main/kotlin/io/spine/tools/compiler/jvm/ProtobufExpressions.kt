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

// The fact that `PredefinedByteString` is a single class here is a coincidence.
@file:Suppress("MatchingDeclarationName")

package io.spine.tools.compiler.jvm

import com.google.protobuf.ByteString
import com.google.protobuf.Message
import com.google.protobuf.Any as ProtoAny
import io.spine.protobuf.TypeConverter
import io.spine.tools.compiler.ast.Cardinality
import io.spine.tools.compiler.ast.Field
import io.spine.tools.compiler.ast.cardinality

/**
 * An expression that yields the given Protobuf [ByteString]
 * using the [ByteString.copyFrom] method.
 */
public class CopyByteString(bytes: ByteString) : Expression<ByteString>(
    "$ByteStringClass.copyFrom(new byte[]{${bytes.toByteArray().joinToString()}})"
)

private val ByteStringClass = ByteString::class.qualifiedName!!

/**
 * Wraps this [Expression] into Protobuf `Any` using the [TypeConverter.toAny] method.
 */
public fun Expression<*>.packToAny(): Expression<ProtoAny> {
    val type = ClassName(TypeConverter::class)
    return type.call("toAny", arguments = listOf(this))
}

/**
 * Obtains a [FieldAccess] to the [field] of this message.
 */
public fun Expression<Message>.field(field: Field): FieldAccess =
    FieldAccess(this, field.name, field.type.cardinality)

/**
 * Obtains a [FieldAccess] to the field of this message with the given [name].
 */
public fun Expression<Message>.field(name: String, cardinality: Cardinality): FieldAccess =
    FieldAccess(this, name, cardinality)
