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

package io.spine.tools.compiler.jvm

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.protobuf.ByteString
import com.google.protobuf.Message
import io.spine.tools.compiler.ast.Cardinality.CARDINALITY_SINGLE
import io.spine.tools.compiler.ast.Type
import io.spine.tools.compiler.ast.Type.KindCase.ENUMERATION
import io.spine.tools.compiler.ast.Type.KindCase.MESSAGE
import io.spine.tools.compiler.ast.Type.KindCase.PRIMITIVE
import io.spine.tools.compiler.ast.cardinality
import io.spine.tools.compiler.jvm.FieldMethods.Companion.getterOf
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.compiler.type.ValueConverter
import io.spine.tools.compiler.value.EnumValue
import io.spine.tools.compiler.value.ListValue
import io.spine.tools.compiler.value.MapValue
import io.spine.tools.compiler.value.MessageValue
import io.spine.tools.compiler.value.Reference
import io.spine.string.shortly
import io.spine.tools.code.Java

/**
 * A [ValueConverter] that converts values into Java expressions.
 */
@Suppress("TooManyFunctions")
public class JavaValueConverter(typeSystem: TypeSystem) : ValueConverter<Java, Expression<*>>() {

    /**
     * The constructor for backward compatibility.
     */
    @Deprecated("Please use constructor accepting `TypeSystem` instead.")
    public constructor(convention: MessageOrEnumConvention) : this(convention.typeSystem())

    private val convention = MessageOrEnumConvention(typeSystem)

    override fun nullToCode(type: Type): Null = Null

    override fun toCode(value: Boolean): Literal<Boolean> = Literal(value)

    override fun toCode(value: Double): Literal<Double> = Literal(value)

    override fun toCode(value: Long): Literal<Long> = Literal(value)

    override fun toCode(value: String): StringLiteral = StringLiteral(value)

    override fun toCode(value: ByteString): CopyByteString = CopyByteString(value)

    override fun toCode(value: MessageValue): MethodCall<Message> {
        val type = value.type
        val className = convention.declarationFor(type).name
        return if (value.fieldsMap.isEmpty()) {
            className.getDefaultInstance()
        } else {
            var builder = className.newBuilder()
            value.fieldsMap.forEach { (k, v) ->
                builder = builder.chainSet(k, valueToCode(v))
            }
            builder.chainBuild()
        }
    }

    override fun toCode(value: EnumValue): MethodCall<Message> {
        val type = value.type
        val enumClassName = convention.declarationFor(type).name as EnumName
        return enumClassName.enumValue(value.constNumber)
    }

    override fun toList(value: ListValue): MethodCall<ImmutableList<*>> {
        val expressions = value.valuesList.map(this::valueToCode)
        return listExpression(expressions)
    }

    override fun toCode(value: MapValue): MethodCall<ImmutableMap<*, *>> {
        val valueList = value.valueList
        val firstEntry = valueList.firstOrNull()
        val firstKey = firstEntry?.key
        val keyClass = firstKey?.type?.toClass()
        val firstValue = firstEntry?.value
        val valueClass = firstValue?.type?.toClass()
        val valuesMap = valueList.associate {
            valueToCode(it.key) to valueToCode(it.value)
        }
        return if (valuesMap.isEmpty()) {
            mapExpression()
        } else {
            mapExpression(keyClass!!, valueClass!!, valuesMap)
        }
    }

    override fun toCode(reference: Reference): MethodCall<Any> {
        val path = reference.target.fieldNameList.toMutableList()

        // If the field reference contains only one element, take the cardinality of the field type.
        // We will have only one getter call.
        val startCardinality = if (path.size == 1) {
            reference.type.cardinality
        } else {
            // Otherwise, only message types fields are expected in the path until the last entry.
            CARDINALITY_SINGLE
        }
        val start = path.removeFirst()

        // Assume we generate the call in the scope of a message method.
        var call = MethodCall<Any>(This<Message>(), getterOf(start, startCardinality))

        // The remaining path (if any) would be chained method calls.
        path.forEachIndexed { index, field ->
            // For all fields but last we can have only message type fields.
            call = if (index == path.size - 1) {
                call.chain(getterOf(field, CARDINALITY_SINGLE))
            } else {
                // The last field in the path has the type (and
                // the cardinality) of the "source" one.
                call.chain(getterOf(field, reference.type.cardinality))
            }
        }
        return call
    }

    private fun Type.toClass(): ClassName = when (kindCase) {
        MESSAGE -> convention.declarationFor(message).name
        ENUMERATION -> convention.declarationFor(enumeration).name
        PRIMITIVE -> primitive.toJavaClass()
        else -> error("Cannot convert the type `${this.shortly()}` to Java class or enum name.")
    }
}
