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

package io.spine.tools.compiler.ast

import com.google.protobuf.DescriptorProtos.FileDescriptorProto
import com.google.protobuf.Descriptors.Descriptor
import com.google.protobuf.Descriptors.EnumDescriptor
import com.google.protobuf.Descriptors.EnumValueDescriptor
import com.google.protobuf.Descriptors.FieldDescriptor
import com.google.protobuf.Descriptors.FileDescriptor
import com.google.protobuf.Descriptors.GenericDescriptor
import com.google.protobuf.Descriptors.MethodDescriptor
import com.google.protobuf.Descriptors.OneofDescriptor
import com.google.protobuf.Descriptors.ServiceDescriptor
import io.spine.tools.compiler.protobuf.withSourceLines
import io.spine.tools.compiler.util.Cache
import io.spine.string.trimWhitespace

/**
 * Documentation contained in a Protobuf file.
 */
public class Documentation private constructor(file: FileDescriptorProto) : Locations(file) {

    /**
     * Obtains documentation for the given message.
     */
    public fun forMessage(d: Descriptor): Doc {
        val path = LocationPath.fromMessage(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given message field.
     */
    public fun forField(d: FieldDescriptor): Doc {
        val path = LocationPath.fromMessage(d.containingType).field(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given `oneof` group.
     */
    public fun forOneof(d: OneofDescriptor): Doc {
        val path = LocationPath.fromMessage(d.containingType).oneof(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given enum type.
     */
    public fun forEnum(d: EnumDescriptor): Doc {
        val path = LocationPath.fromEnum(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given enum constant.
     */
    public fun forEnumConstant(d: EnumValueDescriptor): Doc {
        val path = LocationPath.fromEnum(d.type).constant(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given service.
     */
    public fun forService(d: ServiceDescriptor): Doc {
        val path = LocationPath.fromService(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given RPC method.
     */
    public fun forRpc(d: MethodDescriptor): Doc {
        val path = LocationPath.fromService(d.service).rpc(d)
        return commentsAt(path)
    }

    /**
     * Obtains documentation for the given option.
     *
     * @param option The descriptor of the option.
     * @param context The descriptor of the scope in which the option is declared, such as
     *   a message type, an enumeration, a service, etc.
     */
    public fun forOption(option: FieldDescriptor, context: GenericDescriptor): Doc {
        val path = LocationPath.of(option, context)
        return commentsAt(path)
    }

    private fun commentsAt(path: LocationPath): Doc {
        val location = locationAt(path)
        return doc {
            leadingComment = location.leadingComments.trimWhitespace()
            trailingComment = location.trailingComments.trimWhitespace()
            detachedComment.addAll(location.leadingDetachedCommentsList.trimWhitespace())
        }
    }

    public companion object : Cache<FileDescriptorProto, Documentation>() {

        override fun create(key: FileDescriptorProto, param: Any?): Documentation =
            Documentation(key)

        /**
         * Obtains documentation for the given file.
         */
        @JvmStatic
        public fun of(file: FileDescriptor): Documentation = get(file.toProto())

        /**
         * Obtains documentation for the given file.
         */
        @JvmStatic
        public fun of(file: FileDescriptorProto): Documentation = get(file)
    }
}

private fun Iterable<String>.trimWhitespace(): List<String> =
    map { it.trimWhitespace() }

/**
 * Obtains documentation for the file of this [GenericDescriptor].
 */
internal fun GenericDescriptor.documentation(): Documentation {
    val fromResources = withSourceLines()
    return Documentation.of(fromResources.file)
}
