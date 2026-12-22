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

import com.google.protobuf.Descriptors.ServiceDescriptor
import io.spine.tools.compiler.ast.Service
import io.spine.tools.compiler.ast.ServiceName
import io.spine.tools.compiler.ast.coordinates
import io.spine.tools.compiler.ast.documentation
import io.spine.tools.compiler.ast.service
import io.spine.tools.compiler.ast.serviceName
import io.spine.tools.compiler.ast.options

/**
 * Obtains the name of this service as a [ServiceName].
 */
public fun ServiceDescriptor.name(): ServiceName = serviceName {
    packageName = file.`package`
    simpleName = name
}

/**
 * Converts this service descriptor into [Service] instance.
 */
public fun ServiceDescriptor.toService(): Service =
    service {
        val self = this@toService
        val serviceName = name()
        name = serviceName
        file = getFile().file()
        option.addAll(options())
        rpc.addAll(methods.map { it.toRpc(serviceName) })
        doc = documentation().forService(self)
        span = coordinates().forService(self)
    }
