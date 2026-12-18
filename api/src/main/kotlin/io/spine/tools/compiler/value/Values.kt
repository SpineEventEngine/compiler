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

@file:JvmName("Values")

package io.spine.tools.compiler.value

import com.google.protobuf.BoolValue
import com.google.protobuf.ByteString
import com.google.protobuf.Descriptors.EnumValueDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.BOOLEAN
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.BYTE_STRING
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.DOUBLE
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.ENUM
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.FLOAT
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.INT
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.LONG
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.MESSAGE
import com.google.protobuf.Descriptors.FieldDescriptor.JavaType.STRING
import com.google.protobuf.MapEntry
import com.google.protobuf.Message
import com.google.protobuf.StringValue
import io.spine.protobuf.pack
import io.spine.tools.compiler.protobuf.name
import io.spine.tools.compiler.value.MapValueKt.entry
import io.spine.tools.compiler.value.NullValue.NULL_VALUE
import com.google.protobuf.Any as ProtoAny

/**
 * Converts this message to a [Value] instance.
 *
 * If the message is equal to the default instance, it will be represented by
 * a `MessageValue` with no fields. Otherwise, all the present fields are converted
 * into `Value`s.
 */
public fun Message.toValue(): Value = value {
    messageValue = toMessageValue()
}

private fun Message.toMessageValue(): MessageValue = messageValue {
    type = descriptorForType.name()
    allFields.forEach { (k, v) ->
        fields.put(k.name, k.toValue(v))
    }
}

/**
 * Constructs a [Value] instance that corresponds to the raw value of the field.
 */
private fun FieldDescriptor.toValue(raw: Any): Value = when {
    isMapField -> fromMap(raw)
    isRepeated -> fromList(raw)
    else -> singularValue(raw)
}

/**
 * Converts the given [raw] value into an instance of [Value] by taking type
 * information from this [FieldDescriptor].
 *
 * @see com.google.protobuf.Descriptors.FieldDescriptor.JavaType
 */
private fun FieldDescriptor.singularValue(raw: Any) = value {
    when (javaType) {
        INT -> intValue = (raw as Int).toLong()
        LONG -> intValue = raw as Long
        FLOAT -> doubleValue = (raw as Float).toDouble()
        DOUBLE -> doubleValue = raw as Double
        BOOLEAN -> boolValue = raw as Boolean
        STRING -> stringValue = raw as String
        BYTE_STRING -> bytesValue = raw as ByteString
        ENUM -> {
            val enumDescriptor = raw as EnumValueDescriptor
            enumValue = enumValue {
                type = enumType.name()
                constNumber = enumDescriptor.number
            }
        }
        MESSAGE -> messageValue = (raw as Message).toMessageValue()
        // This is a safety net for the unlikely case of extending
        // `com.google.protobuf.Descriptors.FieldDescriptor.JavaType` enum with new entries.
        else -> error("Unable to create `Value` instance for `$raw`.")
    }
}

private fun FieldDescriptor.fromMap(rawValue: Any): Value {
    val syntheticEntry = messageType.fields
    val keyType = syntheticEntry[0]
    val valueType = syntheticEntry[1]
    @Suppress("UNCHECKED_CAST")
    val entries = rawValue as List<MapEntry<*, *>>
    return value {
        mapValue = mapValue {
            value.addAll(entries.toMapValueEntries(keyType, valueType))
        }
    }
}

private fun List<MapEntry<*, *>>.toMapValueEntries(
    keyType: FieldDescriptor,
    valueType: FieldDescriptor
): Iterable<MapValue.Entry> = map {
    entry {
        key = keyType.toValue(it.key)
        value = valueType.toValue(it.value)
    }
}

private fun FieldDescriptor.fromList(raw: Any): Value = value {
    val list = raw as List<*>
    listValue = listValue {
        values.addAll(list.map { entry -> singularValue(entry!!) })
    }
}

/**
 * The value of `null`.
 */
public val NULL: Value by lazy {
    value { nullValue = NULL_VALUE }
}

/**
 * `true` wrapped into `BoolValue` and packed.
 */
public val packedTrue: ProtoAny by lazy {
    BoolValue.of(true).pack()
}

/**
 * `false` wrapped into `BoolValue` and packed.
 */
public val packedFalse: ProtoAny by lazy {
    BoolValue.of(false).pack()
}

/**
 * Wraps this string into `StringValue` and packs.
 */
public fun String.pack(): ProtoAny =
    StringValue.of(this).pack()
