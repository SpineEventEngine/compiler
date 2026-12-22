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

import io.spine.tools.compiler.ast.MessageType
import io.spine.tools.compiler.ast.ProtoDeclarationName
import io.spine.tools.compiler.ast.ProtoFileHeader
import io.spine.tools.compiler.ast.ServiceName
import io.spine.tools.compiler.ast.TypeName
import io.spine.tools.compiler.type.Convention
import io.spine.tools.compiler.type.Declaration
import io.spine.tools.compiler.type.TypeSystem
import io.spine.tools.code.Java

/**
 * An abstract base for Java [Convention]s.
 *
 * @param P The type of the Protobuf declaration name.
 * @param J The type of the Java declaration name.
 *
 * @property typeSystem the type system that is used to resolve types.
 */
public abstract class BaseJavaConvention<P: ProtoDeclarationName, J: ClassName>(
    protected val typeSystem: TypeSystem
) : Convention<Java, P, J> {

    final override val language: Java = Java
}

/**
 * This convention covers declarations of message or enum types declared in Protobuf.
 *
 * @throws IllegalStateException if the type name is unknown.
 */
public class MessageOrEnumConvention(ts: TypeSystem) :
    BaseJavaConvention<TypeName, ClassName>(ts) {

    override fun declarationFor(name: TypeName): Declaration<Java, ClassName> {
        val found = typeSystem.findMessageOrEnum(name)
        val header = found?.second
        check(header != null) {
            "Unable to locate a header for the proto type `${name.qualifiedName}`."
        }
        val cls = if (found.first is MessageType) {
            name.javaClassName(accordingTo = header)
        } else {
            name.javaEnumName(accordingTo = header)
        }
        return Declaration(cls, cls.javaFile)
    }

    /**
     * Obtains the value of the [typeSystem] property for compatibility needs.
     */
    internal fun typeSystem(): TypeSystem = typeSystem
}

/**
 * This convention governs declarations of interfaces extending
 * [MessageOrBuilder][com.google.protobuf.MessageOrBuilder] that are generated along
 * with corresponding message classes.
 *
 * @throws IllegalStateException if the type name is unknown.
 */
public class MessageOrBuilderConvention(ts: TypeSystem) :
    BaseJavaConvention<TypeName, ClassName>(ts) {

    override fun declarationFor(name: TypeName): Declaration<Java, ClassName> {
        val decl = MessageOrEnumConvention(typeSystem).declarationFor(name)
        val messageOrBuilder = decl.name.withSuffix("OrBuilder")
        return Declaration(messageOrBuilder, messageOrBuilder.javaFile)
    }
}

/**
 * Abstract base for conventions that govern generated code for protobuf services.
 *
 * @see <a href="https://protobuf.dev/reference/java/java-generated/#service">Protobuf Services</a>
 */
public abstract class AbstractServiceConvention(ts: TypeSystem) :
    BaseJavaConvention<ServiceName, ClassName>(ts) {

    override fun declarationFor(name: ServiceName): Declaration<Java, ClassName> {
        val pair = typeSystem.findService(name)
        val header = pair?.second
        check(header != null) { "Unknown service `${name.qualifiedName}`." }
        val service = pair.first
        val cls = javaClassName(service.name, accordingTo = header)
        return Declaration(cls, cls.javaFile)
    }

    /**
     * Calculates a class name for the given service declared in the given file.
     */
    protected abstract fun javaClassName(name: ServiceName, accordingTo: ProtoFileHeader): ClassName
}

/**
 * This convention governs declarations of generated gRPC stubs.
 *
 * In the context of API-level annotations, putting an annotation on a gRPC-generated
 * class effectively puts it on all the nested classes.
 */
public class GrpcServiceConvention(ts: TypeSystem) : AbstractServiceConvention(ts) {

    protected override fun javaClassName(
        name: ServiceName,
        accordingTo: ProtoFileHeader
    ): ClassName {
        val packageName = accordingTo.javaPackage()
        return ClassName(packageName, name.simpleName + "Grpc")
    }
}

/**
 * This convention governs declarations of
 * [generic](https://protobuf.dev/reference/java/java-generated/#service)
 * Protobuf service stubs.
 *
 * @see <a href="https://protobuf.dev/reference/java/java-generated/#service">Protobuf Services</a>
 */
public class GenericServiceConvention(ts: TypeSystem): AbstractServiceConvention(ts) {

    override fun javaClassName(name: ServiceName, accordingTo: ProtoFileHeader): ClassName =
        composeJavaTypeName(accordingTo, {
            add(name.simpleName)
        }, { packageName, list ->
            ClassName(packageName, list)
        })
}
