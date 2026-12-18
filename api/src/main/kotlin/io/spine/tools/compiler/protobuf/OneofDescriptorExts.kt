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

import com.google.protobuf.Descriptors.OneofDescriptor
import io.spine.tools.compiler.ast.OneofGroup
import io.spine.tools.compiler.ast.OneofName
import io.spine.tools.compiler.ast.coordinates
import io.spine.tools.compiler.ast.documentation
import io.spine.tools.compiler.ast.oneofGroup
import io.spine.tools.compiler.ast.oneofName
import io.spine.tools.compiler.ast.options

/**
 * Obtains the name of this `oneof` as a [OneofName].
 */
public fun OneofDescriptor.name(): OneofName = oneofName { value = name }

/**
 * Converts this `oneof` descriptor to [OneofGroup].
 */
public fun OneofDescriptor.toOneOfGroup(): OneofGroup {
    val self = this@toOneOfGroup
    val messageType = containingType
    return oneofGroup {
        name = name()
        declaringType = messageType.name()
        field.addAll(fields.mapped())
        option.addAll(options())
        doc = messageType.documentation().forOneof(self)
        span = messageType.coordinates().forOneof(self)
    }
}
