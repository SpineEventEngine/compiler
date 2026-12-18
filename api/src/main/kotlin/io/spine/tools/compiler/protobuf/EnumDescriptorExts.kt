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

package io.spine.tools.compiler.protobuf

import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.EnumValueDescriptor
import io.spine.tools.compiler.ast.EnumConstant
import io.spine.tools.compiler.ast.EnumType
import io.spine.tools.compiler.ast.Type
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.ast.constantName
import io.spine.tools.compiler.ast.coordinates
import io.spine.tools.compiler.ast.copy
import io.spine.tools.compiler.ast.documentation
import io.spine.tools.compiler.ast.enumConstant
import io.spine.tools.compiler.ast.enumType
import io.spine.tools.compiler.ast.options
import io.spine.tools.compiler.ast.type

/**
 * Obtains the name of this enum type as a [TypeName].
 */
public fun EnumDescriptor.name(): TypeName = buildTypeName(name, file, containingType)

/**
 * Converts this enum descriptor into [EnumType] instance.
 *
 * @see EnumDescriptor.toType
 */
public fun EnumDescriptor.toEnumType(): EnumType =
    enumType {
        val self = this@toEnumType
        val typeName = name()
        name = typeName
        option.addAll(options())
        file = getFile().file()
        constant.addAll(values.map { it.toEnumConstant(typeName) })
        if (containingType != null) {
            declaredIn = containingType.name()
        }
        doc = documentation().forEnum(self)
        span = coordinates().forEnum(self)
    }

/**
 * Converts this enum descriptor into an instance of [Type].
 *
 * @see EnumDescriptor.toEnumType
 */
public fun EnumDescriptor.toType(): Type = type {
    enumeration = name()
}

/**
 * Converts this enum value descriptor into an [EnumConstant] with options.
 *
 * @see buildConstant
 */
public fun EnumValueDescriptor.toEnumConstant(declaringType: TypeName): EnumConstant {
    val self = this
    val constant = buildConstant(self, declaringType)
    return constant.copy {
        option.addAll(options())
    }
}

/**
 * Converts this enum value descriptor into an [EnumConstant].
 *
 * The resulting [EnumConstant] will not reflect the options on the enum constant.
 *
 * @see toEnumConstant
 */
public fun buildConstant(desc: EnumValueDescriptor, declaringType: TypeName): EnumConstant =
    enumConstant {
        name = constantName { value = desc.name }
        declaredIn = declaringType
        number = desc.number
        orderOfDeclaration = desc.index
        val enumType = desc.type
        doc = enumType.documentation().forEnumConstant(desc)
        span = enumType.coordinates().forEnumConstant(desc)
    }
